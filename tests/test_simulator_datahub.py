"""J1-01 simulated producer-to-consumer handoff without a transport."""
from datetime import datetime
from pathlib import Path
import sys
import unittest

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "apps/core/datahub"))
from hub import DataHub
from simulator.server import Bench


class SimulatorDataHubTests(unittest.TestCase):
    def test_simulator_observations_are_consumed_by_datahub_in_memory(self):
        producer = Bench()
        producer.change({"signal": "vehicle.speed", "value": 42})
        state = producer.snapshot()
        observations = state["observations"]

        consumer = DataHub()
        self.assertEqual(consumer.ingest(observations), len(observations))
        now = max(datetime.fromisoformat(item["receivedAt"].replace("Z", "+00:00"))
                  for item in observations)
        result = consumer.resolve("generic-demo", "vehicle.speed", now)

        self.assertEqual(result["state"], "current")
        self.assertEqual(result["value"], 42)
        self.assertEqual(result["selected"]["observation"]["origin"], "SIMULATED")
        self.assertEqual(result["selected"]["observation"]["provider"], "SIMULATOR")

        speed_events = [event for event in state["semanticEvents"]
                        if event["observation"]["signal"] == "vehicle.speed"]
        self.assertEqual(len(speed_events), 1)
        self.assertEqual(speed_events[0]["observation"]["value"], result["value"])


if __name__ == "__main__":
    unittest.main()
