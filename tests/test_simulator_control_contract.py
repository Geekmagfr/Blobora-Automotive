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
DRIVE_COMMAND = json.loads((ROOT / "examples/synthetic-drive-command.json").read_text())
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
    elif command["type"] == "setDrive":
        state.pop("driveStatus", None)
        state.update(command["value"])
    elif command["type"] == "reset":
        for key in ("gear", "gearMode", "driveStatus"):
            state.pop(key, None)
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
        COMMAND_VALIDATOR.validate(DRIVE_COMMAND)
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
            {"state": {**SNAPSHOT["state"], "speedKph": 401}},
            {"state": {**SNAPSHOT["state"], "rpm": 12001}},
            {"state": {**SNAPSHOT["state"], "gear": 9}},
            {"state": {**SNAPSHOT["state"], "gear": "3"}},
            {"state": {**SNAPSHOT["state"], "gearMode": "sport"}},
            {"state": {**SNAPSHOT["state"], "driveStatus": "drift"}},
            {"debug": "secret"},
        ):
            with self.subTest(mutation=mutation):
                candidate = {**SNAPSHOT, **mutation}
                with self.assertRaises(ValidationError):
                    SNAPSHOT_VALIDATOR.validate(candidate)

    def test_linked_drive_state_reaches_dashboard_with_optional_fields(self):
        current = initial_snapshot()
        snapshot = synthetic_simulator(DRIVE_COMMAND, current, {})
        displayed_state = synthetic_dashboard(snapshot)
        self.assertEqual(displayed_state["gear"], "R")
        self.assertEqual(displayed_state["gearMode"], "manual")
        self.assertEqual(displayed_state["driveStatus"], "coupled")
        self.assertEqual(displayed_state["rpm"], 1745)
        self.assertEqual(displayed_state["origin"], "SIMULATED")

    def test_unknown_rpm_is_null_never_zero(self):
        unknown = {**DRIVE_COMMAND, "value": {"speedKph": 12, "rpm": None, "gear": "R", "gearMode": "manual"}}
        COMMAND_VALIDATOR.validate(unknown)
        snapshot = synthetic_simulator(unknown, initial_snapshot(), {})
        self.assertIsNone(synthetic_dashboard(snapshot)["rpm"])
        self.assertNotIn("driveStatus", snapshot["state"])

    def test_snapshots_without_drive_fields_stay_valid(self):
        # Compatibilité : les champs de conduite sont facultatifs, un snapshot v1 antérieur reste valide.
        SNAPSHOT_VALIDATOR.validate(SNAPSHOT)
        for key in ("gear", "gearMode", "driveStatus"):
            self.assertNotIn(key, SNAPSHOT["state"])

    def test_reset_clears_drive_fields(self):
        driven = synthetic_simulator(DRIVE_COMMAND, initial_snapshot(), {})
        reset = {**COMMAND, "commandId": "0b6f9c1e-2d1a-4b7e-8f5c-1a2b3c4d5e6f", "baseRevision": driven["revision"], "type": "reset"}
        del reset["value"]
        state = synthetic_dashboard(synthetic_simulator(reset, driven, {}))
        self.assertNotIn("gear", state)
        self.assertEqual(state["speedKph"], 0)

    def test_drive_command_is_strict(self):
        for value in (
            {"speedKph": 401, "rpm": 900, "gear": 1, "gearMode": "auto"},
            {"speedKph": 10, "rpm": 12001, "gear": 1, "gearMode": "auto"},
            {"speedKph": 10, "rpm": 900, "gear": 9, "gearMode": "auto"},
            {"speedKph": 10, "rpm": 900, "gear": "3", "gearMode": "auto"},
            {"speedKph": 10, "rpm": 900, "gear": 1, "gearMode": "sport"},
            {"speedKph": 10, "rpm": 900, "gear": 1, "gearMode": "auto", "driveStatus": "drift"},
            {"speedKph": 10, "rpm": 900, "gear": 1, "gearMode": "auto", "throttle": 100},
            {"speedKph": 10, "gear": 1, "gearMode": "auto"},
            42,
        ):
            with self.subTest(value=value):
                with self.assertRaises(ValidationError):
                    COMMAND_VALIDATOR.validate({**DRIVE_COMMAND, "value": value})
        for mutation in ({"type": "setSpeed", "value": {"speedKph": 10}}, {"type": "setRpm", "value": None}):
            with self.subTest(mutation=mutation):
                with self.assertRaises(ValidationError):
                    COMMAND_VALIDATOR.validate({**COMMAND, **mutation})


if __name__ == "__main__":
    unittest.main()
