import json
from pathlib import Path
import threading
import unittest
from urllib.request import Request, urlopen
from urllib.error import HTTPError

from jsonschema import Draft202012Validator
from simulator.server import make_server

SCHEMA = json.loads((Path(__file__).parents[1] / "contracts/vehicle-api/v1/observation.schema.json").read_text())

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
        for item in state["observations"] + state["events"]:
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

if __name__ == "__main__":
    unittest.main()
