"""J1-02 shared, transport-neutral error vocabulary contract."""
import json
from pathlib import Path
import unittest

from jsonschema import Draft202012Validator, ValidationError

ROOT = Path(__file__).resolve().parents[1] / "contracts/errors/v1"
SCHEMA = json.loads((ROOT / "error.schema.json").read_text())
FIXTURES = json.loads((ROOT / "examples/synthetic-errors.json").read_text())
VALIDATOR = Draft202012Validator(SCHEMA)


class ErrorContractTests(unittest.TestCase):
    def test_schema_and_synthetic_examples(self):
        Draft202012Validator.check_schema(SCHEMA)
        self.assertEqual(len(FIXTURES), 8)
        for error in FIXTURES:
            with self.subTest(code=error["code"]):
                VALIDATOR.validate(error)

    def test_unknown_version_code_and_details_are_rejected(self):
        for mutation in (
            {"errorSchemaVersion": 2},
            {"code": "SECRET_INTERNAL_DETAIL"},
            {"message": "vehicle vin or user data"},
            {"requestId": "transport-specific"},
        ):
            with self.subTest(mutation=mutation):
                candidate = {"errorSchemaVersion": 1, "code": "INTERNAL", **mutation}
                with self.assertRaises(ValidationError):
                    VALIDATOR.validate(candidate)


if __name__ == "__main__":
    unittest.main()
