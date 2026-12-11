import json
from pathlib import Path
import threading
import time
import unittest
from urllib.request import Request, urlopen
from urllib.error import HTTPError

from jsonschema import Draft202012Validator
from referencing import Registry, Resource
from simulator.server import make_server

CONTRACTS = Path(__file__).parents[1] / "contracts/vehicle-api/v1"
SCHEMA = json.loads((CONTRACTS / "observation.schema.json").read_text())
EVENT_SCHEMA = json.loads((CONTRACTS / "event.schema.json").read_text())
ANDROID_DIAGNOSTIC_SCHEMA = json.loads(
    (Path(__file__).parents[1] / "contracts/android-diagnostic/v1/report.schema.json").read_text())
EVENT_VALIDATOR = Draft202012Validator(
    EVENT_SCHEMA,
    registry=Registry().with_resource(
        SCHEMA["$id"], Resource.from_contents(SCHEMA)))

class SimulatorTests(unittest.TestCase):
    def setUp(self):
        self.server = make_server(0)
        self.thread = threading.Thread(target=self.server.serve_forever, daemon=True)
        self.thread.start()
        self.base = f"http://127.0.0.1:{self.server.server_port}"

    def tearDown(self):
        self.server.shutdown()
        self.server.server_close()
        self.thread.join()

    def call(self, path, data=None, headers=None):
        request = Request(self.base + path, data=None if data is None else json.dumps(data).encode(),
                          headers={"Content-Type": "application/json", **(headers or {})})
        with urlopen(request, timeout=5) as response:
            return json.load(response)

    def verify(self, state):
        for item in state["observations"]:
            Draft202012Validator(SCHEMA).validate(item)
            self.assertEqual(item["origin"], "SIMULATED")
            self.assertEqual(item["provider"], "SIMULATOR")
        for item in state["events"]:
            Draft202012Validator(SCHEMA).validate(item)
            self.assertEqual(item["origin"], "SIMULATED")
            self.assertEqual(item["provider"], "SIMULATOR")
        for event in state["semanticEvents"]:
            EVENT_VALIDATOR.validate(event)
            item = event["observation"]
            Draft202012Validator(SCHEMA).validate(item)
            self.assertEqual(item["origin"], "SIMULATED")
            self.assertEqual(item["provider"], "SIMULATOR")

    def test_startup_and_static(self):
        with urlopen(self.base, timeout=5) as response:
            self.assertIn(b"SIMULATION", response.read())
        self.verify(self.call("/api/v1/state"))
        with urlopen(self.base + "/app.js", timeout=5) as response:
            self.assertIn(b"gauge", response.read())

    def test_door_hazard_roundtrip(self):
        steps = [{"signal": signal, "value": value} for signal, value in [
            ("vehicle.doors.driver", True), ("vehicle.lights.hazard", True),
            ("vehicle.doors.driver", False), ("vehicle.lights.hazard", False)]]
        for step in steps:
            self.verify(self.call("/api/v1/change", step))
        scenario = self.call("/api/v1/scenario")
        fixture = json.loads((Path(__file__).parents[1] / "simulator/examples/door-hazard.json").read_text())
        self.assertEqual(scenario, fixture)
        self.assertEqual(scenario["steps"], steps)
        self.call("/api/v1/reset", {})
        state = self.call("/api/v1/scenario", scenario)
        self.verify(state)
        self.assertEqual([(o["signal"], o["value"]) for o in state["events"]],
                         [(s["signal"], s["value"]) for s in steps])

    def test_zero_and_signal_loss(self):
        for value in (0, None):
            state = self.call("/api/v1/change", {"signal": "vehicle.rpm", "value": value})
            item = next(o for o in state["observations"] if o["signal"] == "vehicle.rpm")
            self.assertEqual(item["value"], value)
            self.assertEqual(item["valid"], value is not None)
            self.verify(state)

    def test_invalid_import_is_atomic(self):
        before = self.call("/api/v1/scenario")
        with self.assertRaises(HTTPError) as err:
            self.call("/api/v1/scenario", {"scenarioVersion": 1, "origin": "SIMULATED",
                      "steps": [{"signal": "vehicle.rpm", "value": 20}, {"signal": "raw", "value": 1}]})
        self.assertEqual(err.exception.code, 400)
        self.assertEqual(self.call("/api/v1/scenario"), before)

    def test_reject_cross_origin_and_host(self):
        for headers in ({"Origin": "https://example.com"}, {"Host": "example.com"}):
            with self.assertRaises(HTTPError) as err:
                self.call("/api/v1/change", {"signal": "vehicle.rpm", "value": 10}, headers)
            self.assertEqual(err.exception.code, 403)

    def test_invalid_values(self):
        for data in ({"signal": "vehicle.rpm", "value": True}, {"signal": "vehicle.rpm", "value": 6001},
                     {"signal": "vehicle.fuel.level", "value": -1},
                     {"signal": [], "value": 0}):
            with self.assertRaises(HTTPError) as err:
                self.call("/api/v1/change", data)
            self.assertEqual(err.exception.code, 400)

    def timed_scenario(self, delay=500):
        return {"scenarioVersion": 2, "origin": "SIMULATED", "name": "timed test",
                "steps": [{"afterMs": 0, "signal": "vehicle.rpm", "value": 900},
                          {"afterMs": delay, "signal": "vehicle.rpm", "value": None},
                          {"afterMs": delay, "signal": "vehicle.lights.hazard", "value": True}]}

    def await_status(self, expected, timeout=3):
        deadline = time.monotonic() + timeout
        while time.monotonic() < deadline:
            state = self.call("/api/v1/state")
            if state["playback"]["status"] == expected:
                return state
            time.sleep(.025)
        self.fail("Playback did not reach " + expected)

    def test_timed_playback_and_export(self):
        scenario = self.timed_scenario()
        state = self.call("/api/v1/scenario", scenario)
        self.assertEqual(state["playback"]["status"], "running")
        self.assertEqual(state["playback"]["applied"], 1)
        self.assertEqual(self.call("/api/v1/scenario"), scenario)
        with self.assertRaises(HTTPError):
            self.call("/api/v1/change", {"signal": "vehicle.rpm", "value": 1000})
        state = self.await_status("completed")
        self.verify(state)
        self.assertEqual([o["value"] for o in state["events"]], [900, None, True])
        self.assertEqual(state["playback"]["applied"], 3)
        self.assertEqual(self.call("/api/v1/scenario"), scenario)

    def test_stop_and_reset_cancel_worker(self):
        self.call("/api/v1/scenario", self.timed_scenario(500))
        state = self.call("/api/v1/stop", {})
        self.assertEqual(state["playback"]["status"], "cancelled")
        time.sleep(.6)
        self.assertEqual(len(self.call("/api/v1/state")["events"]), 1)
        self.call("/api/v1/scenario", self.timed_scenario(500))
        self.call("/api/v1/reset", {})
        time.sleep(.6)
        state = self.call("/api/v1/state")
        self.assertEqual(state["playback"]["status"], "manual")
        self.assertEqual(state["events"], [])
        self.call("/api/v1/change", {"signal": "vehicle.rpm", "value": 1000})

    def test_invalid_timed_import_preserves_state(self):
        valid = self.timed_scenario(1500)
        self.call("/api/v1/scenario", valid)
        for offsets in ([0, 100, 50], [0, -1, 0], [0, 600001, 600001], [0, True, 2]):
            bad = self.timed_scenario()
            for step, offset in zip(bad["steps"], offsets):
                step["afterMs"] = offset
            with self.assertRaises(HTTPError):
                self.call("/api/v1/scenario", bad)
            self.assertEqual(self.call("/api/v1/scenario"), valid)
        self.call("/api/v1/stop", {})

    def test_logical_profile_catalog_and_observations(self):
        profiles = self.call("/api/v1/profiles")
        self.assertEqual(len(profiles), 3)
        signals = {o["signal"] for o in self.call("/api/v1/state")["observations"]}
        for p in profiles:
            self.assertEqual(p["origin"], "SIMULATED")
            self.assertEqual(set(p["sources"]), signals)
            self.assertTrue(set(p["sources"].values()) <= set(p["channels"]) | {"UNASSIGNED"})
            state = self.call("/api/v1/profile", {"id": p["id"]})
            self.assertEqual(state["profile"], p)
            self.verify(state)
            state = self.call("/api/v1/change", {"signal": "vehicle.rpm", "value": 0})
            self.verify(state)
            self.assertTrue(all(o["vehicleProfile"] == p["id"]
                                for o in state["observations"] + state["events"]))
            self.assertTrue(all(event["observation"]["vehicleProfile"] == p["id"]
                                for event in state["semanticEvents"]))
        psa = profiles[1]
        self.assertEqual(psa["sources"]["vehicle.rpm"], "OBD")
        self.assertEqual(psa["sources"]["vehicle.doors.driver"], "VAN")
        self.assertEqual(psa["sources"]["vehicle.fuel.level"], "UNASSIGNED")

    def test_android_profile_catalog_and_selection_are_synthetic_and_independent(self):
        profiles = self.call("/api/v1/android-profiles")
        self.assertEqual({p["id"] for p in profiles}, {
            "autoradio-api28-anonymized-demo", "android-coherent-demo", "android-unknown-demo"
        })
        profile = next(p for p in profiles if p["id"] == "autoradio-api28-anonymized-demo")
        diagnostic = profile["diagnostic"]
        Draft202012Validator(ANDROID_DIAGNOSTIC_SCHEMA).validate(diagnostic)
        self.assertEqual(profile["origin"], "SIMULATED")
        self.assertEqual(diagnostic["origin"], "SIMULATED")
        self.assertEqual(diagnostic["declaredRelease"], "15")
        self.assertEqual(diagnostic["capabilities"]["sdk"]["value"], 28)
        self.assertEqual(diagnostic["capabilities"]["release"]["value"], "12")
        self.assertEqual(diagnostic["releaseConsistency"], "inconsistent")
        self.assertEqual(profile["sdkExpectedRelease"], "9")
        self.assertEqual(profile["displayedSdkConsistency"], "inconsistent")
        self.assertEqual(profile["apiSdkConflicts"], [])
        self.assertEqual(profile["apiProbes"][-1]["status"], "missing")
        self.assertIsNone(diagnostic["capabilities"]["manufacturer"]["value"])
        self.assertIsNone(diagnostic["capabilities"]["model"]["value"])
        self.assertEqual(diagnostic["capabilities"]["ramBytes"]["value"], 4294967296)
        self.assertEqual(diagnostic["capabilities"]["storageBytes"]["value"], 68719476736)

        before = self.call("/api/v1/change", {"signal": "vehicle.rpm", "value": 1100})
        selected = self.call("/api/v1/android-profile", {"id": profile["id"]})
        self.assertEqual(selected["androidProfile"], profile)
        self.assertEqual(selected["profile"], before["profile"])
        self.assertEqual(selected["events"], before["events"])
        self.verify(selected)

        with self.assertRaises(HTTPError) as err:
            self.call("/api/v1/android-profile", {"id": "../unknown"})
        self.assertEqual(err.exception.code, 400)
        self.assertEqual(self.call("/api/v1/state")["androidProfile"], profile)

        for candidate in profiles:
            self.assertEqual(candidate["origin"], "SIMULATED")
            self.assertIn(candidate["diagnostic"]["releaseConsistency"], {"consistent", "inconsistent", "unknown"})

    def test_profile_switch_cancels_playback_and_preserves_selection(self):
        scenario = self.timed_scenario(500)
        self.call("/api/v1/scenario", scenario)
        with self.assertRaises(HTTPError):
            self.call("/api/v1/profile", {"id": "../unknown"})
        self.assertEqual(self.call("/api/v1/scenario"), scenario)
        state = self.call("/api/v1/profile", {"id": "generic-can-demo"})
        self.assertEqual(state["playback"]["status"], "manual")
        time.sleep(.6)
        state = self.call("/api/v1/state")
        self.assertEqual(state["events"], [])
        self.assertEqual(state["profile"]["id"], "generic-can-demo")
        self.call("/api/v1/reset", {})
        state = self.call("/api/v1/scenario", scenario)
        self.assertEqual(state["profile"]["id"], "generic-can-demo")
        self.assertEqual(state["events"][0]["vehicleProfile"], "generic-can-demo")
        self.assertEqual(self.call("/api/v1/scenario"), scenario)
        self.call("/api/v1/stop", {})

    def test_dynamic_mode_contract_and_reset(self):
        profiles = self.call("/api/v1/mechanical-profiles")
        self.assertEqual(len(profiles), 2)
        state = self.call("/api/v1/drive-mode", {"id": profiles[1]["id"]})
        self.assertEqual(state["playback"]["status"], "dynamic")
        self.assertEqual(state["profile"]["id"], "generic-demo")
        self.verify(state)
        cmd = {"gear": 1, "engagement": 50, "throttle": 100, "brake": 0, "ms": 1000}
        state = self.call("/api/v1/drive", cmd)
        self.verify(state)
        self.assertGreater(state["observations"][0]["value"], 0)
        self.assertEqual(state["powertrain"]["status"], "slipping")
        with self.assertRaises(HTTPError):
            self.call("/api/v1/change", {"signal": "vehicle.rpm", "value": 20})
        with self.assertRaises(HTTPError) as err:
            self.call("/api/v1/scenario")
        self.assertEqual(err.exception.code, 409)
        before = self.call("/api/v1/state")["powertrain"]
        with self.assertRaises(HTTPError):
            self.call("/api/v1/drive", {**cmd, "gear": 9})
        self.assertEqual(self.call("/api/v1/state")["powertrain"], before)
        state = self.call("/api/v1/reset", {})
        self.assertIsNone(state["powertrain"])
        self.assertEqual(state["playback"]["status"], "manual")

    def test_drive_scenario_replay_and_invalid_import(self):
        step = {"gear": 1, "engagement": 50, "throttle": 100, "brake": 0, "ms": 100}
        scenario = {"driveScenarioVersion": 1, "origin": "SIMULATED", "name": "test",
                    "profile": "generic-diesel", "steps": [step, step]}
        snapshots = []
        for _ in range(2):
            self.call("/api/v1/drive-scenario", scenario)
            deadline = time.monotonic() + 3
            while time.monotonic() < deadline:
                state = self.call("/api/v1/state")
                if state["driveScenario"]["status"] == "completed":
                    break
                time.sleep(.025)
            self.assertEqual(state["driveScenario"]["applied"], 2)
            self.verify(state)
            snapshots.append((state["powertrain"], [o["value"] for o in state["observations"]]))
            self.assertEqual(self.call("/api/v1/scenario"), scenario)
        self.assertEqual(*snapshots)
        with self.assertRaises(HTTPError):
            self.call("/api/v1/drive-scenario", {**scenario, "steps": [step, {**step, "gear": 9}]})
        self.assertEqual(self.call("/api/v1/scenario"), scenario)
        with self.assertRaises(HTTPError):
            self.call("/api/v1/drive", step)

    def test_drive_scenario_stop_and_reset(self):
        step = {"gear": 1, "engagement": 50, "throttle": 100, "brake": 0, "ms": 500}
        scenario = {"driveScenarioVersion": 1, "origin": "SIMULATED", "name": "test",
                    "profile": "generic-diesel", "steps": [step, step]}
        self.call("/api/v1/drive-scenario", scenario)
        state = self.call("/api/v1/stop", {})
        self.assertEqual(state["driveScenario"]["status"], "cancelled")
        time.sleep(.6)
        self.assertEqual(self.call("/api/v1/state")["driveScenario"]["applied"], 0)
        self.call("/api/v1/drive-scenario", scenario)
        self.call("/api/v1/reset", {})
        time.sleep(.6)
        state = self.call("/api/v1/state")
        self.assertIsNone(state["driveScenario"])
        self.assertIsNone(state["powertrain"])

    def test_preset_is_synthetic_and_valid(self):
        scenario = self.call("/examples/sapin-noel.json")
        self.assertEqual(scenario["origin"], "SIMULATED")
        state = self.call("/api/v1/scenario", scenario)
        self.assertEqual(state["playback"]["status"], "running")
        self.assertEqual(state["playback"]["total"], 11)
        self.call("/api/v1/stop", {})


    def test_recording_roundtrip_and_controlled_replay(self):
        self.call("/api/v1/recording/start", {})
        started = self.call("/api/v1/state")["recording"]
        self.assertEqual(started["status"], "recording")
        self.call("/api/v1/change", {"signal": "vehicle.rpm", "value": 1200})
        time.sleep(.08)
        self.call("/api/v1/change", {"signal": "vehicle.lights.hazard", "value": True})
        stopped = self.call("/api/v1/recording/stop", {})
        self.assertEqual(stopped["recording"]["status"], "stopped")
        log = self.call("/api/v1/recording")
        with self.assertRaises(HTTPError) as err:
            self.call("/api/v1/scenario")
        self.assertEqual(err.exception.code, 409)
        self.assertEqual(log["recordingVersion"], 1)
        self.assertEqual(log["origin"], "SIMULATED")
        self.assertEqual(log["profileId"], "generic-demo")
        self.assertEqual([r["signal"] for r in log["records"]],
                         ["vehicle.rpm", "vehicle.lights.hazard"])
        self.assertGreaterEqual(log["records"][0]["atMs"], 0)
        self.assertLess(log["records"][0]["atMs"], 80)
        self.assertGreaterEqual(log["records"][1]["atMs"], 40)
        self.call("/api/v1/reset", {})
        imported = self.call("/api/v1/recording", log)
        self.assertEqual(imported["recording"]["status"], "loaded")
        replay = self.call("/api/v1/replay", {"recording": log, "speed": 2})
        self.assertEqual(replay["playback"]["status"], "running")
        self.assertEqual(replay["playback"]["speed"], 2)
        completed = self.await_status("completed")
        self.verify(completed)
        self.assertEqual([o["signal"] for o in completed["events"]],
                         ["vehicle.rpm", "vehicle.lights.hazard"])
        self.assertEqual([o["value"] for o in completed["events"]], [1200, True])
        self.assertEqual(completed["playback"]["applied"], 2)
        self.assertEqual(self.call("/api/v1/recording"), log)

    def test_invalid_recording_and_speed_are_atomic(self):
        valid = {"recordingVersion": 1, "origin": "SIMULATED", "profileId": "generic-demo",
                 "records": [{"atMs": 0, "signal": "vehicle.rpm", "value": 900},
                             {"atMs": 1000, "signal": "vehicle.rpm", "value": None}]}
        self.call("/api/v1/recording", valid)
        for bad in (
            {**valid, "records": [valid["records"][1], valid["records"][0]]},
            {**valid, "records": [{**valid["records"][0], "signal": "raw"}]},
            {**valid, "records": [{**valid["records"][0], "extra": 1}]},
            {**valid, "profileId": []},
        ):
            with self.assertRaises(HTTPError) as err:
                self.call("/api/v1/recording", bad)
            self.assertEqual(err.exception.code, 400)
            self.assertEqual(self.call("/api/v1/recording"), valid)
        for speed in (0, 0.1, 3, 5, True, "2"):
            with self.assertRaises(HTTPError) as err:
                self.call("/api/v1/replay", {"recording": valid, "speed": speed})
            self.assertEqual(err.exception.code, 400)
            self.assertEqual(self.call("/api/v1/recording"), valid)
        self.assertEqual(self.call("/api/v1/state")["recording"]["status"], "loaded")

    def test_recording_replay_stop_and_reset_remove_pending_events(self):
        log = {"recordingVersion": 1, "origin": "SIMULATED", "profileId": "generic-demo",
               "records": [{"atMs": 0, "signal": "vehicle.rpm", "value": 1000},
                           {"atMs": 700, "signal": "vehicle.rpm", "value": 2000}]}
        state = self.call("/api/v1/replay", {"recording": log, "speed": 1})
        self.assertEqual(state["playback"]["status"], "running")
        self.call("/api/v1/stop", {})
        time.sleep(.8)
        state = self.call("/api/v1/state")
        self.assertEqual(state["playback"]["status"], "cancelled")
        self.assertEqual([o["value"] for o in state["events"]], [1000])
        self.call("/api/v1/replay", {"recording": log, "speed": 1})
        self.call("/api/v1/reset", {})
        time.sleep(.8)
        state = self.call("/api/v1/state")
        self.assertEqual(state["playback"]["status"], "manual")
        self.assertEqual(state["recording"]["status"], "idle")
        self.assertEqual(state["events"], [])

    def test_recording_import_does_not_replace_running_scenario(self):
        scenario = self.timed_scenario(800)
        self.call("/api/v1/scenario", scenario)
        log = {"recordingVersion": 1, "origin": "SIMULATED", "profileId": "generic-demo",
               "records": [{"atMs": 0, "signal": "vehicle.rpm", "value": 1500}]}
        with self.assertRaises(HTTPError) as err:
            self.call("/api/v1/recording", log)
        self.assertEqual(err.exception.code, 400)
        self.assertEqual(self.call("/api/v1/scenario"), scenario)
        self.call("/api/v1/stop", {})

if __name__ == "__main__":
    unittest.main()
