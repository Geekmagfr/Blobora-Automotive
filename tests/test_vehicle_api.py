"""CORE-01: schema and deterministic semantic checks; no vehicle I/O."""
import copy
import datetime as dt
import json
import math
from pathlib import Path
import unittest

from jsonschema import Draft202012Validator, ValidationError
from referencing import Registry, Resource

ROOT = Path(__file__).resolve().parents[1] / "contracts/vehicle-api/v1"
SCHEMA = json.loads((ROOT / "observation.schema.json").read_text())
EVENT_SCHEMA = json.loads((ROOT / "event.schema.json").read_text())
FIXTURES = json.loads((ROOT / "examples/synthetic-observations.json").read_text())
EVENT_FIXTURES = json.loads((ROOT / "examples/synthetic-events.json").read_text())
EVENT_VALIDATOR = Draft202012Validator(
    EVENT_SCHEMA,
    registry=Registry().with_resource(
        SCHEMA["$id"], Resource.from_contents(SCHEMA)))

def utc_timestamp(value):
    if not value.endswith("Z"):
        raise ValueError("UTC Z required")
    return dt.datetime.fromisoformat(value[:-1] + "+00:00")

def check_observation(observation):
    """JSON Schema plus timestamp parsing; freshness is consumer-time dependent."""
    Draft202012Validator(SCHEMA).validate(observation)
    value = observation["value"]
    if isinstance(value, float) and not math.isfinite(value):
        raise ValueError("Non-finite value")
    utc_timestamp(observation["receivedAt"])
    if observation.get("observedAt") is not None:
        utc_timestamp(observation["observedAt"])

def is_fresh(observation, now):
    check_observation(observation)
    if not observation["valid"]:
        return False
    received = utc_timestamp(observation["receivedAt"])
    observed = utc_timestamp(observation.get("observedAt") or observation["receivedAt"])
    # Fail closed when clocks disagree or the sample is from the future.
    if observed > received or received > now:
        return False
    return now - observed < dt.timedelta(milliseconds=observation["ttlMs"])

class ContractTests(unittest.TestCase):
    def test_metaschema(self):
        Draft202012Validator.check_schema(SCHEMA)
        Draft202012Validator.check_schema(EVENT_SCHEMA)

    def test_synthetic_examples(self):
        self.assertEqual(len(FIXTURES), 6)
        for observation in FIXTURES:
            with self.subTest(signal=observation["signal"], quality=observation["quality"]):
                check_observation(observation)
                self.assertEqual(observation["origin"], "SIMULATED")

    def test_synthetic_event_examples(self):
        self.assertEqual(len(EVENT_FIXTURES), 2)
        for event in EVENT_FIXTURES:
            with self.subTest(eventType=event["eventType"]):
                EVENT_VALIDATOR.validate(event)
                check_observation(event["observation"])
                self.assertEqual(event["observation"]["origin"], "SIMULATED")

    def test_invalid_event_envelopes(self):
        invalid = [
            {"eventSchemaVersion": 2},
            {"eventType": "vehicle.observation.deleted"},
            {"transportId": "not-part-of-semantic-contract"},
            {"observation": {**EVENT_FIXTURES[0]["observation"], "rawFrame": "00"}},
        ]
        for mutation in invalid:
            with self.subTest(mutation=mutation):
                candidate = copy.deepcopy(EVENT_FIXTURES[0])
                candidate.update(mutation)
                with self.assertRaises(ValidationError):
                    EVENT_VALIDATOR.validate(candidate)

    def test_zero_and_false_distinct_from_unavailable(self):
        self.assertEqual(FIXTURES[1]["value"], 0)
        self.assertIs(FIXTURES[3]["value"], False)
        self.assertIsNone(FIXTURES[4]["value"])
        self.assertTrue(FIXTURES[1]["valid"])
        self.assertFalse(FIXTURES[4]["valid"])

    def test_invalid_mutations(self):
        mutations = [
            {"schemaVersion": 2}, {"signal": "vehicle.gear.current"},
            {"value": True}, {"value": float("nan")}, {"value": float("inf")}, {"value": -1}, {"unit": "km/h"},
            {"value": None}, {"valid": False}, {"ttlMs": 0},
            {"ttlMs": True}, {"ttlMs": 2147483648}, {"origin": "STANDARD"}, {"quality": "measured"},
            {"quality": "unavailable", "valid": False},
            {"receivedAt": "2026-02-30T12:00:00Z"},
            {"receivedAt": "2026-12-10T12:00:00+00:00"},
            {"receivedAt": "20261210T120000Z"}, {"observedAt": "not-a-date"}, {"rawFrame": "00"},
            {"vehicleProfile": ""}, {"provider": "UNKNOWN"},
        ]
        for mutation in mutations:
            with self.subTest(mutation=mutation):
                candidate = copy.deepcopy(FIXTURES[0])
                candidate.update(mutation)
                with self.assertRaises((ValueError, ValidationError)):
                    check_observation(candidate)

    def test_required_fields(self):
        for field in SCHEMA["required"]:
            with self.subTest(field=field):
                candidate = dict(FIXTURES[0])
                del candidate[field]
                with self.assertRaises(ValidationError):
                    check_observation(candidate)

    def test_boolean_and_percentage(self):
        for signal, unit, value in [("vehicle.tailgate", None, 1),
                                    ("vehicle.fuel.level", "%", 101)]:
            with self.subTest(signal=signal):
                with self.assertRaises(ValidationError):
                    check_observation(dict(FIXTURES[0], signal=signal, unit=unit, value=value))

    def test_freshness_boundary_and_clocks(self):
        observation = FIXTURES[0]
        received = utc_timestamp(observation["receivedAt"])
        self.assertTrue(is_fresh(observation, received))
        self.assertTrue(is_fresh(observation, received + dt.timedelta(milliseconds=999)))
        self.assertFalse(is_fresh(observation, received + dt.timedelta(seconds=1)))
        self.assertFalse(is_fresh(observation, received - dt.timedelta(seconds=1)))
        self.assertFalse(is_fresh(FIXTURES[4], received))
        self.assertFalse(is_fresh(FIXTURES[5], received))
        self.assertFalse(is_fresh(dict(observation, observedAt="2026-12-10T11:59:58Z"), received))
        self.assertFalse(is_fresh(dict(observation, observedAt="2026-12-10T12:00:01Z"), received))

if __name__ == "__main__":
    unittest.main()
