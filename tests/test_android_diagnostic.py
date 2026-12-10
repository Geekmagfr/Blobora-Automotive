import copy
import json
from pathlib import Path
import unittest
from jsonschema import Draft202012Validator

ROOT = Path(__file__).parents[1] / "contracts/android-diagnostic/v1"
SCHEMA = json.loads((ROOT / "report.schema.json").read_text())
VALIDATOR = Draft202012Validator(SCHEMA)

def fixture(name):
    return json.loads((ROOT / "examples" / (name + ".json")).read_text())

class AndroidDiagnosticContractTests(unittest.TestCase):
    def test_schema(self):
        Draft202012Validator.check_schema(SCHEMA)

    def test_profiles(self):
        for name, state in (("coherent", "consistent"), ("inconsistent", "inconsistent"), ("unavailable", "unknown")):
            with self.subTest(name=name):
                report = fixture(name)
                VALIDATOR.validate(report)
                self.assertEqual(report["origin"], "SIMULATED")
                self.assertEqual(report["releaseConsistency"], state)
                if state != "unknown":
                    self.assertEqual(report["declaredRelease"] == report["capabilities"]["release"]["value"], state == "consistent")

    def test_unknown_not_zero(self):
        report = fixture("unavailable")
        for value in (0, "fake"):
            invalid = copy.deepcopy(report)
            invalid["capabilities"]["webViewVersion"]["value"] = value
            self.assertFalse(VALIDATOR.is_valid(invalid))

    def test_invalid_claims(self):
        report = fixture("coherent")
        for key, value in (("ramBytes", -1), ("sdk", "28"), ("abis", [])):
            invalid = copy.deepcopy(report)
            invalid["capabilities"][key]["value"] = value
            self.assertFalse(VALIDATOR.is_valid(invalid))
        report["declaredRelease"] = None
        self.assertFalse(VALIDATOR.is_valid(report))

    def test_no_extra_identifiers(self):
        report = fixture("coherent")
        report["serialNumber"] = "synthetic"
        self.assertFalse(VALIDATOR.is_valid(report))
