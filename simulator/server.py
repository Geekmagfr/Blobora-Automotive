"""Local synthetic-only vehicle bench; no hardware or external network access."""
from datetime import datetime, timezone
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import argparse
import json
from pathlib import Path
from threading import RLock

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
MAX_BODY = 128 * 1024
MAX_STEPS = 200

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

def observation(signal, value):
    now = timestamp()
    return dict(schemaVersion=1, signal=signal, value=value, unit=SIGNALS[signal][0],
                valid=value is not None, quality="simulated" if value is not None else "unavailable",
                provider="SIMULATOR", origin="SIMULATED", vehicleProfile="generic-demo",
                observedAt=now, receivedAt=now, ttlMs=3000)

class Bench:
    def __init__(self):
        self.lock = RLock()
        self.reset()

    def reset(self):
        with self.lock:
            self.values = {s: p[3] for s, p in SIGNALS.items()}
            self.steps = []
            self.events = []

    def change(self, change):
        signal, value = validate_change(change)
        with self.lock:
            if len(self.steps) >= MAX_STEPS:
                raise ValueError("Journal plein : exporter puis réinitialiser")
            self.values[signal] = value
            self.steps.append({"signal": signal, "value": value})
            item = observation(signal, value)
            self.events.append(item)
            return item

    def snapshot(self):
        with self.lock:
            return {"observations": [observation(s, v) for s, v in self.values.items()],
                    "events": list(self.events)}

    def export(self):
        with self.lock:
            return {"scenarioVersion": 1, "origin": "SIMULATED", "steps": list(self.steps)}

    def load(self, scenario):
        if (not isinstance(scenario, dict) or set(scenario) != {"scenarioVersion", "origin", "steps"}
                or type(scenario["scenarioVersion"]) is not int or scenario["scenarioVersion"] != 1
                or scenario["origin"] != "SIMULATED" or not isinstance(scenario["steps"], list)
                or len(scenario["steps"]) > MAX_STEPS):
            raise ValueError("Scénario incompatible")
        # Validate entire sequence before changing the bench; no partial import.
        changes = [dict(zip(("signal", "value"), validate_change(s))) for s in scenario["steps"]]
        with self.lock:
            self.reset()
            for change in changes:
                self.change(change)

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
        elif self.path == "/api/v1/scenario":
            self.send_data(200, self.server.bench.export())
        elif self.path in {"/", "/app.js", "/style.css"}:
            name, mime = {"/": ("index.html", "text/html"), "/app.js": ("app.js", "text/javascript"),
                          "/style.css": ("style.css", "text/css")}[self.path]
            self.send_data(200, (STATIC / name).read_bytes(), mime + "; charset=utf-8")
        else:
            self.send_data(404, {"error": "Introuvable"})

    def do_POST(self):
        if not self.authorized():
            return
        if self.path not in {"/api/v1/change", "/api/v1/scenario", "/api/v1/reset"}:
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
            elif data == {}:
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
