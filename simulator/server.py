"""Local synthetic-only vehicle bench; no hardware or external network access."""
from datetime import datetime, timezone
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import argparse
import json
from pathlib import Path
from threading import Event, RLock, Thread
from time import monotonic

from simulator.profiles import catalog
from simulator.android_profiles import (
    catalog as android_profile_catalog,
    get_profile as get_android_profile,
)
from simulator.powertrain import Powertrain, PROFILES as MECHANICAL, catalog as mechanical_catalog
from simulator.drive_scenarios import validate as validate_drive

STATIC = Path(__file__).with_name("static")
SIGNALS = {
    "vehicle.speed": ("km/h", 0, 220, 0),
    "vehicle.rpm": ("rpm", 0, 6000, 850),
    "vehicle.engine.temperature": ("degC", -40, 150, 20),
    "vehicle.fuel.level": ("%", 0, 100, 65),
    "vehicle.engine.running": (None, None, None, True),
    **{key: (None, None, None, False) for key in (
        "vehicle.doors.driver", "vehicle.doors.passenger", "vehicle.doors.rearLeft",
        "vehicle.doors.rearRight", "vehicle.tailgate", "vehicle.hood",
        "vehicle.lights.hazard", "vehicle.lights.leftIndicator",
        "vehicle.lights.rightIndicator", "vehicle.lights.lowBeam",
        "vehicle.lights.highBeam", "vehicle.lights.brake", "vehicle.lights.reverse",
        "vehicle.gear.reverse")},
}
PROFILES = catalog(SIGNALS)
ANDROID_PROFILES = {profile["id"]: profile for profile in android_profile_catalog()}
MAX_BODY = 128 * 1024
MAX_STEPS = 200
MAX_DURATION_MS = 600_000
MAX_RECORDING_MS = 600_000
RECORDING_SPEEDS = {0.5, 1, 2, 4}

def timestamp():
    return datetime.now(timezone.utc).isoformat(timespec="milliseconds").replace("+00:00", "Z")

def validate_change(change):
    if not isinstance(change, dict) or set(change) != {"signal", "value"}:
        raise ValueError("Changement invalide")
    signal, value = change["signal"], change["value"]
    if not isinstance(signal, str) or signal not in SIGNALS:
        raise ValueError("Signal inconnu")
    unit, low, high, _ = SIGNALS[signal]
    if value is not None:
        if unit is None:
            if type(value) is not bool:
                raise ValueError("Booléen attendu")
        elif type(value) not in (int, float) or not low <= value <= high:
            raise ValueError("Valeur hors limites de simulation")
    return signal, value

def observation(signal, value, profile="generic-demo"):
    now = timestamp()
    return dict(schemaVersion=1, signal=signal, value=value, unit=SIGNALS[signal][0],
                valid=value is not None, quality="simulated" if value is not None else "unavailable",
                provider="SIMULATOR", origin="SIMULATED", vehicleProfile=profile,
                observedAt=now, receivedAt=now, ttlMs=3000)

def observation_event(item):
    return {"eventSchemaVersion": 1, "eventType": "vehicle.observation.updated",
            "observation": item}

def validate_scenario(scenario):
    if not isinstance(scenario, dict) or type(scenario.get("scenarioVersion")) is not int:
        raise ValueError("Scénario incompatible")
    version = scenario["scenarioVersion"]
    keys = {"scenarioVersion", "origin", "steps"}
    if version == 2:
        keys.add("name")
        name = scenario.get("name")
        if not isinstance(name, str) or not 1 <= len(name.strip()) <= 100:
            raise ValueError("Nom invalide")
    if (version not in (1, 2) or set(scenario) != keys or scenario["origin"] != "SIMULATED"
            or not isinstance(scenario["steps"], list) or len(scenario["steps"]) > MAX_STEPS
            or (version == 2 and not scenario["steps"])):
        raise ValueError("Scénario incompatible")
    steps = []
    previous = 0
    for step in scenario["steps"]:
        if version == 2:
            if not isinstance(step, dict) or set(step) != {"afterMs", "signal", "value"}:
                raise ValueError("Étape temporisée invalide")
            offset = step["afterMs"]
            if type(offset) is not int or not previous <= offset <= MAX_DURATION_MS:
                raise ValueError("Temporisation invalide")
            previous = offset
            signal, value = validate_change({k: step[k] for k in ("signal", "value")})
            steps.append({"afterMs": offset, "signal": signal, "value": value})
        else:
            signal, value = validate_change(step)
            steps.append({"signal": signal, "value": value})
    result = {"scenarioVersion": version, "origin": "SIMULATED", "steps": steps}
    if version == 2:
        result["name"] = name.strip()
    return result



def validate_recording(recording):
    keys = {"recordingVersion", "origin", "profileId", "records"}
    if (not isinstance(recording, dict) or set(recording) != keys
            or type(recording["recordingVersion"]) is not int
            or recording["recordingVersion"] != 1
            or recording["origin"] != "SIMULATED"
            or not isinstance(recording["profileId"], str)
            or recording["profileId"] not in PROFILES
            or not isinstance(recording["records"], list)
            or len(recording["records"]) > MAX_STEPS):
        raise ValueError("Journal incompatible")
    records, previous = [], 0
    for record in recording["records"]:
        if not isinstance(record, dict) or set(record) != {"atMs", "signal", "value"}:
            raise ValueError("Entrée de journal invalide")
        at_ms = record["atMs"]
        if type(at_ms) is not int or at_ms < previous or at_ms > MAX_RECORDING_MS:
            raise ValueError("Horodatage de journal invalide")
        previous = at_ms
        signal, value = validate_change({"signal": record["signal"], "value": record["value"]})
        records.append({"atMs": at_ms, "signal": signal, "value": value})
    return {"recordingVersion": 1, "origin": "SIMULATED",
            "profileId": recording["profileId"], "records": records}


class Bench:
    def __init__(self):
        self.lock = RLock()
        self.cancel = Event()
        self.profile = "generic-demo"
        self.android_profile = "autoradio-api28-anonymized-demo"
        self.reset()

    def reset(self):
        with self.lock:
            self.cancel.set()
            self.cancel = Event()
            self.values = {s: p[3] for s, p in SIGNALS.items()}
            self.steps = []
            self.events = []
            self.semantic_events = []
            self.scenario = None
            self.playback = "manual"
            self.powertrain = None
            self.drive_scenario = None
            self.drive_index = 0
            self.drive_status = None
            self.recording_status = "idle"
            self.recording_started = None
            self.recording_records = []
            self.loaded_recording = None
            self.recording_speed = None

    def select_profile(self, data):
        if (not isinstance(data, dict) or set(data) != {"id"}
                or not isinstance(data["id"], str) or data["id"] not in PROFILES):
            raise ValueError("Profil inconnu")
        with self.lock:
            if self.recording_status == "recording":
                raise ValueError("Arrêter l'enregistrement avant de changer de profil")
            self.profile = data["id"]
            self.reset()

    def select_android_profile(self, data):
        if (not isinstance(data, dict) or set(data) != {"id"}
                or not isinstance(data["id"], str) or data["id"] not in ANDROID_PROFILES):
            raise ValueError("Profil Android inconnu")
        with self.lock:
            self.android_profile = data["id"]

    def select_drive(self, data):
        if (not isinstance(data, dict) or set(data) != {"id"}
                or not isinstance(data["id"], str) or data["id"] not in MECHANICAL):
            raise ValueError("Profil mécanique inconnu")
        with self.lock:
            if self.recording_status == "recording":
                raise ValueError("Arrêter l'enregistrement avant le mode dynamique")
            self.reset()
            self.powertrain = Powertrain(MECHANICAL[data["id"]])
            self.playback = "dynamic"
            self._sync_drive()

    def _sync_drive(self):
        model = self.powertrain
        self.values["vehicle.speed"] = round(model.speed, 1)
        self.values["vehicle.rpm"] = None if model.rpm is None else round(model.rpm)
        self.values["vehicle.engine.running"] = model.running
        self.values["vehicle.lights.brake"] = model.brake > 0

    def drive(self, data):
        with self.lock:
            if self.powertrain is None or self.drive_scenario is not None:
                raise ValueError("Mode dynamique manuel requis")
            self.powertrain.step(data)
            self._sync_drive()

    def restart_drive(self, data):
        with self.lock:
            if data != {} or self.powertrain is None or self.drive_scenario is not None:
                raise ValueError("Mode dynamique requis")
            self.powertrain.restart()
            self._sync_drive()

    def load_drive(self, data):
        scenario = validate_drive(data)
        with self.lock:
            self.select_drive({"id": scenario["profile"]})
            self.drive_scenario = scenario
            self.drive_status = "running"
            Thread(target=self._play_drive, args=(scenario, self.cancel),
                   daemon=True, name="blobora-drive-scenario").start()

    def _play_drive(self, scenario, cancel):
        for step in scenario["steps"]:
            if cancel.wait(step["ms"] / 1000):
                return
            with self.lock:
                if cancel is not self.cancel or cancel.is_set():
                    return
                self.powertrain.step(step)
                self._sync_drive()
                self.drive_index += 1
                if self.drive_index == len(scenario["steps"]):
                    self.drive_status = "completed"

    def _apply(self, signal, value):
        self.values[signal] = value
        item = observation(signal, value, self.profile)
        self.events.append(item)
        self.semantic_events.append(observation_event(item))
        return item

    def change(self, change):
        signal, value = validate_change(change)
        with self.lock:
            if self.playback != "manual":
                raise ValueError("Réinitialiser avant une modification manuelle")
            if len(self.steps) >= MAX_STEPS:
                raise ValueError("Journal plein : exporter puis réinitialiser")
            if self.recording_status == "recording":
                elapsed = int((monotonic() - self.recording_started) * 1000)
                if elapsed > MAX_RECORDING_MS or len(self.recording_records) >= MAX_STEPS:
                    raise ValueError("Enregistrement plein ou trop long")
                self.recording_records.append({"atMs": elapsed, "signal": signal, "value": value})
            self.steps.append({"signal": signal, "value": value})
            return self._apply(signal, value)

    def snapshot(self):
        with self.lock:
            return {"profile": PROFILES[self.profile],
                    "androidProfile": get_android_profile(self.android_profile),
                    "powertrain": self.powertrain.snapshot() if self.powertrain else None,
                    "driveScenario": ({"name": self.drive_scenario["name"], "status": self.drive_status,
                                       "applied": self.drive_index, "total": len(self.drive_scenario["steps"])}
                                      if self.drive_scenario else None),
                    "observations": [observation(s, v, self.profile) for s, v in self.values.items()],
                    "events": list(self.events),
                    "semanticEvents": list(self.semantic_events),
                    "recording": {"status": self.recording_status,
                                  "count": len(self.recording_records),
                                  "elapsedMs": (int((monotonic() - self.recording_started) * 1000)
                                                if self.recording_status == "recording" else None)},
                    "playback": {"status": self.playback,
                                 "name": self.scenario["name"] if self.scenario else
                                         ("Replay du journal" if self.recording_speed else None),
                                 "applied": len(self.events),
                                 "total": (len(self.scenario["steps"]) if self.scenario else
                                           len(self.loaded_recording["records"]) if self.recording_speed
                                           and self.loaded_recording else None),
                                 "speed": self.recording_speed}}


    def export_recording(self):
        with self.lock:
            recording = self.loaded_recording
            if recording is None:
                recording = {"recordingVersion": 1, "origin": "SIMULATED",
                             "profileId": self.profile, "records": self.recording_records}
            return validate_recording({**recording, "records": [dict(r) for r in recording["records"]]})

    def start_recording(self, data):
        if data != {}:
            raise ValueError("Démarrage invalide")
        with self.lock:
            if self.playback != "manual" or self.powertrain is not None:
                raise ValueError("Mode manuel requis")
            self.recording_records = []
            self.loaded_recording = None
            self.steps = []
            self.events = []
            self.semantic_events = []
            self.recording_started = monotonic()
            self.recording_status = "recording"
            return self.snapshot()

    def stop_recording(self, data):
        if data != {}:
            raise ValueError("Arrêt invalide")
        with self.lock:
            if self.recording_status != "recording":
                raise ValueError("Aucun enregistrement actif")
            self.recording_status = "stopped"
            self.recording_started = None
            return self.snapshot()

    def import_recording(self, recording):
        normalized = validate_recording(recording)
        with self.lock:
            if (self.recording_status == "recording" or self.playback == "running"
                    or self.powertrain is not None):
                raise ValueError("Arrêter la lecture ou l'enregistrement avant l'import")
            self.reset()
            self.profile = normalized["profileId"]
            self.loaded_recording = normalized
            self.recording_records = [dict(record) for record in normalized["records"]]
            self.recording_status = "loaded"
            self.profile = normalized["profileId"]
            return self.snapshot()

    def replay_recording(self, data):
        if not isinstance(data, dict) or set(data) != {"recording", "speed"}:
            raise ValueError("Commande de replay invalide")
        recording = validate_recording(data["recording"])
        speed = data["speed"]
        if type(speed) not in (int, float) or speed not in RECORDING_SPEEDS:
            raise ValueError("Vitesse de replay invalide")
        with self.lock:
            if self.recording_status == "recording":
                raise ValueError("Arrêter l'enregistrement avant le replay")
            self.reset()
            self.profile = recording["profileId"]
            self.loaded_recording = recording
            self.recording_records = [dict(record) for record in recording["records"]]
            self.recording_status = "loaded"
            self.recording_speed = speed
            self.playback = "running"
            start = monotonic()
            records = recording["records"]
            index = 0
            for record in records:
                if record["atMs"] != 0:
                    break
                self._apply(record["signal"], record["value"])
                index += 1
            if index == len(records):
                self.playback = "completed"
            else:
                Thread(target=self._play_recording, args=(recording, speed, self.cancel, start, index),
                       daemon=True, name="blobora-recording-replay").start()
            return self.snapshot()

    def _play_recording(self, recording, speed, cancel, start, index):
        for record in recording["records"][index:]:
            target = start + record["atMs"] / 1000 / speed
            if cancel.wait(max(0, target - monotonic())):
                return
            with self.lock:
                if cancel is not self.cancel or cancel.is_set():
                    return
                self._apply(record["signal"], record["value"])
        with self.lock:
            if cancel is self.cancel and not cancel.is_set():
                self.playback = "completed"

    def export(self):
        with self.lock:
            if self.recording_status != "idle":
                raise ValueError("Exporter le journal temporel séparément")
            if self.drive_scenario is not None:
                return {**self.drive_scenario, "steps": [dict(s) for s in self.drive_scenario["steps"]]}
            if self.powertrain is not None:
                raise ValueError("Enregistrement dynamique libre non disponible")
            if self.scenario is not None:
                return {**self.scenario, "steps": [dict(s) for s in self.scenario["steps"]]}
            return {"scenarioVersion": 1, "origin": "SIMULATED", "steps": list(self.steps)}

    def stop(self):
        with self.lock:
            if self.drive_status == "running":
                self.cancel.set()
                self.drive_status = "cancelled"
                self.powertrain.advisor.clear()
            if self.playback == "running":
                self.cancel.set()
                self.playback = "cancelled"

    def _play(self, scenario, cancel, start, index):
        for step in scenario["steps"][index:]:
            if cancel.wait(max(0, start + step["afterMs"] / 1000 - monotonic())):
                return
            with self.lock:
                if cancel is not self.cancel or cancel.is_set():
                    return
                self._apply(step["signal"], step["value"])
        with self.lock:
            if cancel is self.cancel and not cancel.is_set():
                self.playback = "completed"

    def load(self, scenario):
        # Validate before cancelling a running scenario or touching its state.
        scenario = validate_scenario(scenario)
        with self.lock:
            if self.recording_status == "recording":
                raise ValueError("Arrêter l'enregistrement avant de charger un scénario")
            self.reset()
            if scenario["scenarioVersion"] == 1:
                for step in scenario["steps"]:
                    self.change(step)
                return
            self.scenario = scenario
            self.playback = "running"
            start = monotonic()
            index = 0
            for step in scenario["steps"]:
                if step["afterMs"] != 0:
                    break
                self._apply(step["signal"], step["value"])
                index += 1
            if index == len(scenario["steps"]):
                self.playback = "completed"
            else:
                Thread(target=self._play, args=(scenario, self.cancel, start, index),
                       daemon=True, name="blobora-scenario").start()

class Handler(BaseHTTPRequestHandler):
    def send_data(self, status, data, mime="application/json; charset=utf-8"):
        payload = json.dumps(data, ensure_ascii=False, allow_nan=False).encode() if mime.startswith("application/json") else data
        self.send_response(status)
        self.send_header("Content-Type", mime)
        self.send_header("Content-Length", str(len(payload)))
        self.send_header("Cache-Control", "no-store")
        self.send_header("X-Content-Type-Options", "nosniff")
        self.send_header("Content-Security-Policy", "default-src 'self'; object-src 'none'; base-uri 'none'; frame-ancestors 'none'")
        self.end_headers()
        self.wfile.write(payload)

    def authorized(self):
        port = self.server.server_port
        allowed = {f"127.0.0.1:{port}", f"localhost:{port}"}
        host = self.headers.get("Host")
        origin = self.headers.get("Origin")
        if host not in allowed or (origin is not None and origin != f"http://{host}"):
            self.send_data(403, {"error": "Accès local uniquement"})
            return False
        return True

    def do_GET(self):
        if not self.authorized():
            return
        if self.path == "/api/v1/state":
            self.send_data(200, self.server.bench.snapshot())
        elif self.path == "/api/v1/profiles":
            self.send_data(200, list(PROFILES.values()))
        elif self.path == "/api/v1/android-profiles":
            self.send_data(200, android_profile_catalog())
        elif self.path == "/api/v1/mechanical-profiles":
            self.send_data(200, mechanical_catalog())
        elif self.path == "/api/v1/scenario":
            try:
                self.send_data(200, self.server.bench.export())
            except ValueError:
                self.send_data(409, {"error": "Export du scénario indisponible"})
        elif self.path == "/api/v1/recording":
            self.send_data(200, self.server.bench.export_recording())
        elif self.path in {"/examples/sapin-noel.json", "/examples/drive-demo.json"}:
            self.send_data(200, json.loads((STATIC.parent / self.path.lstrip("/")).read_text()))
        elif self.path in {"/", "/app.js", "/style.css"}:
            name, mime = {"/": ("index.html", "text/html"), "/app.js": ("app.js", "text/javascript"),
                          "/style.css": ("style.css", "text/css")}[self.path]
            self.send_data(200, (STATIC / name).read_bytes(), mime + "; charset=utf-8")
        else:
            self.send_data(404, {"error": "Introuvable"})

    def do_POST(self):
        if not self.authorized():
            return
        if self.path not in {"/api/v1/change", "/api/v1/scenario", "/api/v1/recording", "/api/v1/recording/start", "/api/v1/recording/stop", "/api/v1/replay", "/api/v1/reset", "/api/v1/stop", "/api/v1/profile", "/api/v1/android-profile", "/api/v1/drive-mode", "/api/v1/drive", "/api/v1/drive-restart", "/api/v1/drive-scenario"}:
            self.send_data(404, {"error": "Introuvable"})
            return
        try:
            if self.headers.get_content_type() != "application/json":
                raise ValueError("JSON requis")
            length = int(self.headers.get("Content-Length", "0"))
            if not 0 < length <= MAX_BODY:
                raise ValueError("Taille invalide")
            data = json.loads(self.rfile.read(length))
            if self.path == "/api/v1/change":
                self.server.bench.change(data)
            elif self.path == "/api/v1/scenario":
                self.server.bench.load(data)
            elif self.path == "/api/v1/recording/start":
                self.server.bench.start_recording(data)
            elif self.path == "/api/v1/recording/stop":
                self.server.bench.stop_recording(data)
            elif self.path == "/api/v1/recording":
                self.server.bench.import_recording(data)
            elif self.path == "/api/v1/replay":
                self.server.bench.replay_recording(data)
            elif self.path == "/api/v1/profile":
                self.server.bench.select_profile(data)
            elif self.path == "/api/v1/android-profile":
                self.server.bench.select_android_profile(data)
            elif self.path == "/api/v1/drive-mode":
                self.server.bench.select_drive(data)
            elif self.path == "/api/v1/drive":
                self.server.bench.drive(data)
            elif self.path == "/api/v1/drive-scenario":
                self.server.bench.load_drive(data)
            elif self.path == "/api/v1/drive-restart":
                self.server.bench.restart_drive(data)
            elif self.path == "/api/v1/stop" and data == {}:
                self.server.bench.stop()
            elif self.path == "/api/v1/reset" and data == {}:
                self.server.bench.reset()
            else:
                raise ValueError("Réinitialisation invalide")
            self.send_data(200, self.server.bench.snapshot())
        except (ValueError, TypeError, RecursionError, UnicodeError):
            self.send_data(400, {"error": "Requête ou scénario invalide"})

def make_server(port=8765):
    server = ThreadingHTTPServer(("127.0.0.1", port), Handler)
    server.bench = Bench()
    return server

if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--port", type=int, default=8765)
    args = parser.parse_args()
    with make_server(args.port) as server:
        print(f"Blobora Simulator : http://127.0.0.1:{server.server_port}", flush=True)
        try:
            server.serve_forever()
        except KeyboardInterrupt:
            pass
