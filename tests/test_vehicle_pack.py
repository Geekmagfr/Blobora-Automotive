import hashlib
import json
import stat
import tempfile
import unittest
import warnings
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED

from tools.inspect_vehicle_pack import inspect_pack, ROLES, SCHEMA
from jsonschema import Draft202012Validator

class PackTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.path = Path(self.temp.name) / "pack.zip"
        self.manifest = json.loads((Path(__file__).parents[1] / "contracts/vehicle-profile-pack/v1/examples/minimal.manifest.json").read_text())

    def archive(self, extra=(), manifest=None):
        with ZipFile(self.path, "w", ZIP_DEFLATED) as z:
            z.writestr("manifest.json", json.dumps(self.manifest if manifest is None else manifest))
            for name, payload in extra:
                z.writestr(name, payload)

    def test_partial_and_complete(self):
        Draft202012Validator.check_schema(SCHEMA)
        self.archive()
        result = inspect_pack(self.path)
        self.assertEqual(result["sectionsMissing"], sorted(ROLES))
        self.assertEqual(result["activation"], "NOT_QUALIFIED")
        extra = []
        for role, name in ROLES.items():
            payload = b'{}' if role != "model3d" else b'opaque test asset'
            self.manifest["sections"][role] = dict(path=name, bytes=len(payload),
                sha256=hashlib.sha256(payload).hexdigest(), license="CC0-1.0", provenance="simulated")
            extra.append((name,payload))
        self.archive(extra)
        result = inspect_pack(self.path)
        self.assertEqual(result["sectionsMissing"], [])
        self.assertEqual(result["activation"], "NOT_QUALIFIED")

    def test_private_explicit_and_never_reported(self):
        self.archive([("info-perso.json", '{"schemaVersion":1,"contact":{"email":"test@example.com"}}')])
        with self.assertRaises(ValueError):
            inspect_pack(self.path)
        result = inspect_pack(self.path, allow_private=True)
        self.assertTrue(result["privatePresent"])
        self.assertNotIn("test@example.com", json.dumps(result))

    def test_reject_undeclared_paths_duplicates_and_symlinks(self):
        for name in ("../manifest.json", "/vehicle.json", "assets/../vehicle.json",
                     "vehicle.json", "script.js", "MANIFEST.JSON", "assets\\vehicle.glb"):
            self.archive([(name,b"{}")])
            with self.assertRaises(ValueError):
                inspect_pack(self.path)
        with warnings.catch_warnings():
            warnings.simplefilter("ignore")
            self.archive([("manifest.json",b"{}")])
        with self.assertRaises(ValueError):
            inspect_pack(self.path)
        link = ZipInfo("info-perso.json")
        link.create_system = 3
        link.external_attr = (stat.S_IFLNK | 0o777) << 16
        self.archive([(link,b"manifest.json")])
        with self.assertRaises(ValueError):
            inspect_pack(self.path, allow_private=True)

    def test_hash_missing_and_schema(self):
        payload=b'{}'
        self.manifest["sections"]["technical"] = dict(path="vehicle.json",bytes=2,
            sha256=hashlib.sha256(payload).hexdigest(),license="CC0-1.0",provenance="simulated")
        self.archive()
        with self.assertRaises(ValueError):
            inspect_pack(self.path)
        self.archive([("vehicle.json",b"[]")])
        with self.assertRaises(ValueError):
            inspect_pack(self.path)
        self.manifest["packVersion"] = 2
        self.archive([("vehicle.json",payload)])
        with self.assertRaises(ValueError):
            inspect_pack(self.path)

    def test_limits_and_duplicate_json_keys(self):
        self.archive([("info-perso.json",b" "*16385)])
        with self.assertRaises(ValueError):
            inspect_pack(self.path, allow_private=True)
        self.archive([("info-perso.json",b'{"schemaVersion":1,"schemaVersion":1}')])
        with self.assertRaises(ValueError):
            inspect_pack(self.path, allow_private=True)

    def test_hash_valid_but_invalid_section(self):
        for payload in (b'[]', b'{"value":NaN}', b'{"value":1e999}', b'{"a":1,"a":2}'):
            self.manifest["sections"]["technical"] = dict(path="vehicle.json",bytes=len(payload),
                sha256=hashlib.sha256(payload).hexdigest(),license="CC0-1.0",provenance="simulated")
            self.archive([("vehicle.json",payload)])
            with self.assertRaises(ValueError):
                inspect_pack(self.path)
