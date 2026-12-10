"""Validate actual emulator output; do not print device report contents."""
import base64
import json
import re
import sys
from pathlib import Path
from jsonschema import Draft202012Validator

output = Path(sys.argv[1]).read_text()
assert re.search(r"^INSTRUMENTATION_CODE: -1\s*$", output, re.M), "Instrumentation failed"
match = re.search(r"^INSTRUMENTATION_RESULT: reports=([A-Za-z0-9+/=]+)\s*$", output, re.M)
assert match, "Missing reports"
reports = json.loads(base64.b64decode(match.group(1), validate=True))
schema = json.loads(Path("contracts/android-diagnostic/v1/report.schema.json").read_text())
assert len(reports) == 3
for report, expected in zip(reports, ["consistent", "inconsistent", "unknown"]):
    Draft202012Validator(schema).validate(report)
    assert report["origin"] == "ANDROID"
    assert report["releaseConsistency"] == expected
    assert report["capabilities"]["sdk"]["value"] == int(sys.argv[2])
    for key in ("release", "manufacturer", "model", "abis", "ramBytes", "storageBytes", "widthPx", "heightPx", "densityDpi"):
        assert report["capabilities"][key]["value"] is not None, key
    if int(sys.argv[2]) < 26:
        assert report["capabilities"]["webViewVersion"]["status"] == "unknown"
assert re.search(r"^INSTRUMENTATION_RESULT: personalConfig=passed\s*$", output, re.M), "Personal config tests missing"
print("PASS: native personal configuration parser: valid, malformed, invalid email, injection, version and size.")
print("PASS: three native Android reports conform to v1; declared/reported/unknown states verified.")
