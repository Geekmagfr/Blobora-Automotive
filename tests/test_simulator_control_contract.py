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


def synthetic_simulator(command, current_snapshot, seen_commands):
    COMMAND_VALIDATOR.validate(command)
    if command["commandId"] in seen_commands:
        return seen_commands[command["commandId"]]
    if command["baseRevision"] != current_snapshot["revision"]:
        raise ValueError("CONFLICT")

    snapshot = {**current_snapshot, "revision": current_snapshot["revision"] + 1}
    state = dict(current_snapshot["state"])
    if command["type"] == "setSpeed":
        state["speedKph"] = command["value"]
    elif command["type"] == "setRpm":
        state["rpm"] = command["value"]
    elif command["type"] == "reset":
        state.update({"speedKph": 0, "rpm": 800, "fuelPercent": 100})
    snapshot["state"] = state
    seen_commands[command["commandId"]] = snapshot
    return snapshot


def synthetic_dashboard(snapshot):
    SNAPSHOT_VALIDATOR.validate(snapshot)
    return snapshot["state"]


def initial_snapshot():
    snapshot = {**SNAPSHOT, "revision": 0}
    snapshot["state"] = {**SNAPSHOT["state"], "speedKph": 0, "rpm": 800, "fuelPercent": 100}
    return snapshot


class SimulatorControlContractTests(unittest.TestCase):
    def test_schemas_and_synthetic_fixtures(self):
        Draft202012Validator.check_schema(COMMAND_SCHEMA)
        Draft202012Validator.check_schema(SNAPSHOT_SCHEMA)
        COMMAND_VALIDATOR.validate(COMMAND)
        SNAPSHOT_VALIDATOR.validate(SNAPSHOT)

    def test_companion_command_reaches_simulated_dashboard_state(self):
        current = initial_snapshot()
        seen = {}
        command = synthetic_companion()
        snapshot = synthetic_simulator(command, current, seen)
        displayed_state = synthetic_dashboard(snapshot)
        self.assertEqual(displayed_state["speedKph"], 42)
        self.assertEqual(displayed_state["origin"], "SIMULATED")

    def test_duplicate_command_is_deduplicated_and_stale_revision_conflicts(self):
        current = initial_snapshot()
        seen = {}
        command = synthetic_companion()
        first = synthetic_simulator(command, current, seen)
        replay = synthetic_simulator(command, current, seen)
        self.assertEqual(first, replay)
        stale = {**COMMAND, "commandId": "2abc87bb-85dc-426d-a4a6-921301d7a262"}
        with self.assertRaisesRegex(ValueError, "CONFLICT"):
            synthetic_simulator(stale, first, seen)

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
