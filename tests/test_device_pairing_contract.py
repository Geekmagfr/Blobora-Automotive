"""J2-03 synthetic native Launcher device-pairing contract."""
import json
from pathlib import Path
import unittest

from jsonschema import Draft202012Validator, FormatChecker, ValidationError

ROOT = Path(__file__).resolve().parents[1] / "contracts/device-pairing/v1"
SCHEMA = json.loads((ROOT / "device-authorization-response.schema.json").read_text())
EXAMPLE = json.loads((ROOT / "examples/synthetic-authorization-response.json").read_text())
VALIDATOR = Draft202012Validator(SCHEMA, format_checker=FormatChecker())


class DevicePairingContractTests(unittest.TestCase):
    def test_schema_and_synthetic_response(self):
        Draft202012Validator.check_schema(SCHEMA)
        VALIDATOR.validate(EXAMPLE)

    def test_expiry_codes_and_unknown_fields_are_rejected(self):
        for mutation in (
            {"protocolVersion": 2},
            {"expires_in": 3600},
            {"user_code": "1234-5678"},
            {"verification_uri": "http://portal.example.test/device"},
            {"access_token": "must-not-appear-in-this-response"},
        ):
            with self.subTest(mutation=mutation):
                candidate = {**EXAMPLE, **mutation}
                with self.assertRaises(ValidationError):
                    VALIDATOR.validate(candidate)


if __name__ == "__main__":
    unittest.main()
