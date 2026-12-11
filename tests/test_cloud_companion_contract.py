"""J2-01 same-origin Cloud–Companion response contract."""
import json
from pathlib import Path
import unittest

from jsonschema import Draft202012Validator, ValidationError

ROOT = Path(__file__).resolve().parents[1] / "contracts/cloud-companion/v1"
SCHEMA = json.loads((ROOT / "response.schema.json").read_text())
EXAMPLE = json.loads((ROOT / "examples/synthetic-response.json").read_text())
VALIDATOR = Draft202012Validator(SCHEMA)


def synthetic_producer():
    """Represent a Cloud endpoint emitting a simulated response."""
    return EXAMPLE


def synthetic_consumer(response):
    """Represent the Companion validating the shared response envelope."""
    VALIDATOR.validate(response)
    return response["data"]


class CloudCompanionContractTests(unittest.TestCase):
    def test_schema_and_synthetic_example(self):
        Draft202012Validator.check_schema(SCHEMA)
        Draft202012Validator(SCHEMA).validate(EXAMPLE)

    def test_synthetic_producer_to_consumer_exchange(self):
        received = synthetic_consumer(synthetic_producer())
        self.assertEqual(received["origin"], "SIMULATED")

    def test_unknown_version_and_extra_envelope_fields_are_rejected(self):
        validator = VALIDATOR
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
