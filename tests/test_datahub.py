"""CORE-03 Vehicle Data Hub reference tests."""
from copy import deepcopy
from datetime import datetime, timezone
import json
from pathlib import Path
import sys
import unittest

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "apps/core/datahub"))
from hub import DataHub, DataHubError

FIXTURES = json.loads((ROOT / "contracts/vehicle-api/v1/examples/synthetic-observations.json").read_text())
NOW = datetime(2026, 12, 10, 12, 0, 0, tzinfo=timezone.utc)


def observation(provider, value, received_at="2026-12-10T12:00:00Z", *,
                quality="measured", signal="vehicle.speed", observed_at=None,
                ttl_ms=1000):
    origin = "SIMULATED" if provider == "SIMULATOR" else "STANDARD"
    if quality == "simulated":
        origin = "SIMULATED"
    elif quality == "calculated":
        origin = "CALCULATED"
    return {
        "schemaVersion": 1,
        "signal": signal,
        "value": value,
        "unit": "km/h" if signal == "vehicle.speed" else "rpm",
        "valid": True,
        "quality": quality,
        "provider": provider,
        "origin": origin,
        "vehicleProfile": "generic-demo",
        "observedAt": observed_at,
        "receivedAt": received_at,
        "ttlMs": ttl_ms,
    }


class DataHubTests(unittest.TestCase):
    def test_batch_is_atomic_and_bounded(self):
        hub = DataHub()
        original = observation("OBD2", 12)
        hub.ingest([original])
        invalid = dict(observation("PSA_VAN", 30), rawFrame="00")
        with self.assertRaisesRegex(DataHubError, "^INVALID_BATCH$"):
            hub.ingest([observation("PSA_VAN", 20), invalid])
        self.assertEqual(len(hub.candidates("generic-demo", "vehicle.speed", NOW)), 1)
        with self.assertRaisesRegex(DataHubError, "^INVALID_BATCH$"):
            hub.ingest(iter([original] * 65))
        with self.assertRaisesRegex(DataHubError, "^INVALID_BATCH$"):
            hub.ingest([observation("PSA_VAN", float("nan"))])

    def test_sources_are_retained_independently_and_old_replay_is_ignored(self):
        hub = DataHub()
        newer = observation("OBD2", 45, "2026-12-10T11:59:59Z")
        older = observation("OBD2", 10, "2026-12-10T11:59:58Z")
        other = observation("PSA_VAN", 44, "2026-12-10T11:59:59Z")
        hub.ingest([newer, older, other])
        candidates = hub.candidates("generic-demo", "vehicle.speed", NOW)
        self.assertEqual([c.observation["provider"] for c in candidates], ["OBD2", "PSA_VAN"])
        self.assertEqual(candidates[0].observation["value"], 45)
        candidates[0].observation["value"] = -1
        retained = hub.candidates("generic-demo", "vehicle.speed", NOW)
        self.assertEqual(retained[0].observation["value"], 45)

    def test_ttl_boundary_and_observed_at_are_recalculated_at_read_time(self):
        hub = DataHub()
        hub.ingest([observation("OBD2", 42, "2026-12-10T11:59:58.500000Z", observed_at="2026-12-10T11:59:58.000001Z")])
        at_boundary = datetime(2026, 12, 10, 11, 59, 59, 1, tzinfo=timezone.utc)
        self.assertEqual(hub.resolve("generic-demo", "vehicle.speed", at_boundary)["state"], "stale")
        just_before = datetime(2026, 12, 10, 11, 59, 59, 0, tzinfo=timezone.utc)
        self.assertEqual(hub.resolve("generic-demo", "vehicle.speed", just_before)["state"], "current")

    def test_future_receipt_is_unknown_and_invalid_values_are_unavailable(self):
        hub = DataHub()
        future = observation("OBD2", 20, "2026-12-10T12:00:01Z")
        unavailable = deepcopy(FIXTURES[4])
        hub.ingest([future, unavailable])
        self.assertEqual(hub.resolve("generic-demo", "vehicle.speed", NOW)["state"], "unknown")
        self.assertEqual(hub.resolve("generic-demo", "vehicle.rpm", NOW)["state"], "unavailable")

    def test_configured_provider_priority_selects_and_retains_conflict(self):
        hub = DataHub({"generic-demo": {"vehicle.speed": ["PSA_VAN", "OBD2"]}})
        hub.ingest([
            observation("OBD2", 20, quality="measured"),
            observation("PSA_VAN", 10, quality="calculated"),
        ])
        result = hub.resolve("generic-demo", "vehicle.speed", NOW)
        self.assertEqual(result["value"], 10)
        self.assertEqual(result["selected"]["observation"]["provider"], "PSA_VAN")
        self.assertTrue(result["conflict"])

    def test_unresolved_tied_conflict_has_no_selected_value(self):
        hub = DataHub()
        hub.ingest([
            observation("OBD2", 20, "2026-12-10T11:59:59Z", ttl_ms=2000),
            observation("PSA_VAN", 10, "2026-12-10T11:59:59Z", ttl_ms=2000),
        ])
        result = hub.resolve("generic-demo", "vehicle.speed", NOW)
        self.assertEqual(result["state"], "conflict")
        self.assertIsNone(result["value"])
        self.assertTrue(result["conflict"])

    def test_policy_validation_and_timezone_required(self):
        for policy in ([], {"generic-demo": {"vehicle.speed": ["OBD2", "OBD2"]}},
                       {"generic-demo": {"vehicle.speed": [None]}}):
            with self.subTest(policy=policy):
                with self.assertRaisesRegex(DataHubError, "^INVALID_POLICY$"):
                    DataHub(policy)
        with self.assertRaisesRegex(DataHubError, "^INVALID_CLOCK$"):
            DataHub().resolve("generic-demo", "vehicle.speed", datetime(2026, 12, 10))


if __name__ == "__main__":
    unittest.main()
