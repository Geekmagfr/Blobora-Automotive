"""J2-02 two-client online simulator control contract."""
import json
from pathlib import Path
import unittest

from jsonschema import Draft202012Validator, FormatChecker, ValidationError

ROOT = Path(__file__).resolve().parents[1] / "contracts/simulator-control/v1"
COMMAND_SCHEMA = json.loads((ROOT / "command.schema.json").read_text())
SNAPSHOT_SCHEMA = json.loads((ROOT / "snapshot.schema.json").read_text())
COMMAND = json.loads((ROOT / "examples/synthetic-command.json").read_text())
SNAPSHOT = json.loads((ROOT / "examples/synthetic-snapshot.json").read_text())
COMMAND_VALIDATOR = Draft202012Validator(COMMAND_SCHEMA, format_checker=FormatChecker())
SNAPSHOT_VALIDATOR = Draft202012Validator(SNAPSHOT_SCHEMA, format_checker=FormatChecker())


def synthetic_companion():
    return COMMAND


def synthetic_simulator(command):
    COMMAND_VALIDATOR.validate(command)
    snapshot = {**SNAPSHOT, "revision": command["baseRevision"] + 1}
    if command["type"] == "setSpeed":
        snapshot["state"] = {**snapshot["state"], "speedKph": command["value"]}
    return snapshot


def synthetic_dashboard(snapshot):
    SNAPSHOT_VALIDATOR.validate(snapshot)
    return snapshot["state"]


class SimulatorControlContractTests(unittest.TestCase):
    def test_schemas_and_synthetic_fixtures(self):
        Draft202012Validator.check_schema(COMMAND_SCHEMA)
        Draft202012Validator.check_schema(SNAPSHOT_SCHEMA)
        COMMAND_VALIDATOR.validate(COMMAND)
        SNAPSHOT_VALIDATOR.validate(SNAPSHOT)

    def test_companion_command_reaches_simulated_dashboard_state(self):
        command = synthetic_companion()
        snapshot = synthetic_simulator(command)
        displayed_state = synthetic_dashboard(snapshot)
        self.assertEqual(displayed_state["speedKph"], 42)
        self.assertEqual(displayed_state["origin"], "SIMULATED")

    def test_command_bounds_version_and_extra_fields_are_rejected(self):
        for mutation in (
            {"protocolVersion": 2},
            {"type": "vehicleCommand"},
            {"value": 251},
            {"rawCanFrame": "00 11"},
        ):
            with self.subTest(mutation=mutation):
                candidate = {**COMMAND, **mutation}
                with self.assertRaises(ValidationError):
                    COMMAND_VALIDATOR.validate(candidate)

    def test_snapshot_rejects_non_simulated_or_unbounded_values(self):
        for mutation in (
            {"protocolVersion": 2},
            {"state": {**SNAPSHOT["state"], "origin": "VEHICLE"}},
            {"state": {**SNAPSHOT["state"], "speedKph": 251}},
            {"debug": "secret"},
        ):
            with self.subTest(mutation=mutation):
                candidate = {**SNAPSHOT, **mutation}
                with self.assertRaises(ValidationError):
                    SNAPSHOT_VALIDATOR.validate(candidate)


if __name__ == "__main__":
    unittest.main()
