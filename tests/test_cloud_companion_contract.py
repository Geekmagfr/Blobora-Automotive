"""J2-01 same-origin Cloud–Companion response contract."""
import json
from pathlib import Path
import unittest

from jsonschema import Draft202012Validator, ValidationError

ROOT = Path(__file__).resolve().parents[1] / "contracts/cloud-companion/v1"
SCHEMA = json.loads((ROOT / "response.schema.json").read_text())
EXAMPLE = json.loads((ROOT / "examples/synthetic-response.json").read_text())


class CloudCompanionContractTests(unittest.TestCase):
    def test_schema_and_synthetic_example(self):
        Draft202012Validator.check_schema(SCHEMA)
        Draft202012Validator(SCHEMA).validate(EXAMPLE)

    def test_unknown_version_and_extra_envelope_fields_are_rejected(self):
        validator = Draft202012Validator(SCHEMA)
        for mutation in (
            {"apiVersion": 2},
            {"message": "free-form"},
            {"requestId": "transport-specific"},
        ):
            with self.subTest(mutation=mutation):
                candidate = {**EXAMPLE, **mutation}
                with self.assertRaises(ValidationError):
                    validator.validate(candidate)


if __name__ == "__main__":
    unittest.main()
