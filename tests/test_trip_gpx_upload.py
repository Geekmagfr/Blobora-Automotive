"""Synthetic Launcher-to-Cloud GPX upload contract checks."""
import base64
import json
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET

from jsonschema import Draft202012Validator, FormatChecker, ValidationError

ROOT = Path(__file__).resolve().parents[1] / "contracts/trip-gpx-upload/v1"
SCHEMA = json.loads((ROOT / "upload-result.schema.json").read_text())
RESULT = json.loads((ROOT / "examples/synthetic-upload-result.json").read_text())
GPX = (ROOT / "examples/synthetic-trip.gpx").read_bytes()
VALIDATOR = Draft202012Validator(SCHEMA, format_checker=FormatChecker())
NS = "{http://www.topografix.com/GPX/1/1}"


def content_digest(body):
    import hashlib
    return "sha-256=:" + base64.b64encode(hashlib.sha256(body).digest()).decode("ascii") + ":"


def validate_gpx_subset(body):
    if len(body) > 5 * 1024 * 1024:
        raise ValueError("body too large")
    upper = body.upper()
    if b"<!DOCTYPE" in upper or b"<!ENTITY" in upper or b"XINCLUDE" in upper:
        raise ValueError("external XML features are forbidden")
    root = ET.fromstring(body)
    if root.tag != NS + "gpx" or root.get("version") != "1.1":
        raise ValueError("GPX 1.1 root required")
    if any(child.tag not in {NS + "metadata", NS + "trk"} for child in root):
        raise ValueError("unsupported GPX root child")
    tracks = root.findall(NS + "trk")
    if len(tracks) != 1:
        raise ValueError("one track required")
    count = 0
    for track in tracks:
        if any(child.tag not in {NS + "name", NS + "trkseg"} for child in track):
            raise ValueError("unsupported track child")
        segments = track.findall(NS + "trkseg")
        if not segments:
            raise ValueError("track segment required")
        for segment in segments:
            if any(point.tag != NS + "trkpt" for point in segment):
                raise ValueError("unsupported segment child")
            for point in segment.findall(NS + "trkpt"):
                count += 1
                if count > 100_000:
                    raise ValueError("too many track points")
                if set(point.attrib) != {"lat", "lon"}:
                    raise ValueError("latitude and longitude required")
                if any(child.tag not in {NS + "ele", NS + "time"} for child in point):
                    raise ValueError("unsupported track point field")
    if count == 0:
        raise ValueError("at least one track point required")
    return count


class TripGpxUploadContractTests(unittest.TestCase):
    def test_result_fixture_matches_strict_schema(self):
        Draft202012Validator.check_schema(SCHEMA)
        VALIDATOR.validate(RESULT)

    def test_synthetic_gpx_and_content_digest_are_deterministic(self):
        self.assertEqual(validate_gpx_subset(GPX), 2)
        digest = content_digest(GPX)
        self.assertRegex(digest, r"^sha-256=:[A-Za-z0-9+/]{43}=:$")
        self.assertEqual(digest, content_digest(GPX))

    def test_xml_features_and_unsupported_gpx_versions_are_rejected(self):
        for body in (
            b'<!DOCTYPE gpx [<!ENTITY x "x">]><gpx/>',
            GPX.replace(b'version="1.1"', b'version="1.0"'),
            GPX.replace(b"<trk>", b"<rte><trk>", 1),
        ):
            with self.subTest(body=body[:80]):
                with self.assertRaises((ValueError, ET.ParseError)):
                    validate_gpx_subset(body)

    def test_result_rejects_unknown_status_and_private_fields(self):
        for candidate in (
            {**RESULT, "status": "queued"},
            {**RESULT, "vehicleId": "synthetic-vehicle"},
        ):
            with self.subTest(candidate=candidate):
                with self.assertRaises(ValidationError):
                    VALIDATOR.validate(candidate)

    def test_idempotency_key_must_bind_exact_content(self):
        def apply(ledger, upload_id, digest):
            if upload_id not in ledger:
                ledger[upload_id] = digest
                return "accepted"
            if ledger[upload_id] == digest:
                return "duplicate"
            return "conflict"

        ledger = {}
        digest = content_digest(GPX)
        self.assertEqual(apply(ledger, RESULT["uploadId"], digest), "accepted")
        self.assertEqual(apply(ledger, RESULT["uploadId"], digest), "duplicate")
        self.assertEqual(apply(ledger, RESULT["uploadId"], content_digest(GPX + b" ")), "conflict")


if __name__ == "__main__":
    unittest.main()
