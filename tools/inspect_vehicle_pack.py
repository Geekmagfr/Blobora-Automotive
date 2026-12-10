"""Offline inspection only: never extract, install, render or execute archive content."""
import argparse
import hashlib
import json
import stat
import math
import zlib
from pathlib import Path
from zipfile import ZipFile, BadZipFile, ZIP_STORED, ZIP_DEFLATED

from jsonschema import Draft202012Validator

ROOT = Path(__file__).resolve().parents[1]
SCHEMA = json.loads((ROOT / "contracts/vehicle-profile-pack/v1/manifest.schema.json").read_text())
ROLES = {"technical": "vehicle.json", "networks": "networks.json",
         "powertrain": "powertrain.json", "learning": "learning.json", "model3d": "assets/vehicle.glb"}
LIMITS = {"manifest.json": 65536, "info-perso.json": 16384,
          **{p: 20971520 if role == "model3d" else 262144 for role, p in ROLES.items()}}
MAX_ARCHIVE = 24 * 1024 * 1024
MAX_TOTAL = 22 * 1024 * 1024

def strict_object(pairs):
    result = {}
    for key, value in pairs:
        if key in result:
            raise ValueError("Duplicate JSON key")
        result[key] = value
    return result

def reject_constant(value):
    raise ValueError("Non-finite JSON number")

def finite_float(value):
    number = float(value)
    if not math.isfinite(number):
        raise ValueError("Non-finite JSON number")
    return number

def read_json(archive, entry):
    try:
        data = json.loads(archive.read(entry).decode("utf-8"), object_pairs_hook=strict_object,
                          parse_constant=reject_constant, parse_float=finite_float)
        if not isinstance(data, dict):
            raise ValueError("JSON root must be object")
        return data
    except (UnicodeError, ValueError, RecursionError):
        raise ValueError("Invalid JSON object") from None

def inspect_pack(path, *, allow_private=False):
    """Return redacted structural status; no personal contents are returned."""
    path = Path(path)
    if not path.is_file() or path.stat().st_size > MAX_ARCHIVE:
        raise ValueError("Invalid archive size")
    with ZipFile(path) as archive:
        entries = archive.infolist()
        if not 1 <= len(entries) <= len(LIMITS):
            raise ValueError("Invalid entry count")
        names = {}
        total = 0
        for e in entries:
            name = e.filename
            # Exact allowlist rejects traversal, alternate separators, case variants, scripts and arbitrary assets.
            if name != e.orig_filename or name not in LIMITS or name in names:
                raise ValueError("Unexpected or duplicate entry")
            mode = (e.external_attr >> 16) & 0xFFFF
            if (e.is_dir() or stat.S_IFMT(mode) not in (0, stat.S_IFREG)
                    or e.flag_bits & 1 or e.compress_type not in (ZIP_STORED, ZIP_DEFLATED)):
                raise ValueError("Unsupported ZIP entry")
            if e.file_size > LIMITS[name] or e.file_size < 1:
                raise ValueError("Entry size out of bounds")
            total += e.file_size
            names[name] = e
        if total > MAX_TOTAL or "manifest.json" not in names:
            raise ValueError("Archive size or manifest invalid")
        private = "info-perso.json" in names
        if private and not allow_private:
            raise ValueError("Private file rejected in shareable mode")
        manifest = read_json(archive, names["manifest.json"])
        if type(manifest.get("packVersion")) is not int or type(manifest.get("vehicleApi")) is not int:
            raise ValueError("Invalid manifest version")
        if not Draft202012Validator(SCHEMA).is_valid(manifest):
            raise ValueError("Manifest schema invalid")
        declared = {entry["path"] for entry in manifest["sections"].values()}
        expected = {"manifest.json"} | declared | ({"info-perso.json"} if private else set())
        if set(names) != expected:
            raise ValueError("Missing or undeclared entry")
        for role, entry in manifest["sections"].items():
            e = names[entry["path"]]
            if e.file_size != entry["bytes"]:
                raise ValueError("Declared size mismatch")
            digest = hashlib.sha256()
            with archive.open(e) as stream:
                while chunk := stream.read(65536):
                    digest.update(chunk)
            if digest.hexdigest() != entry["sha256"]:
                raise ValueError("Digest mismatch")
            if role != "model3d":
                read_json(archive, e)
        if private:
            personal = read_json(archive, names["info-perso.json"])
            if type(personal.get("schemaVersion")) is not int or personal["schemaVersion"] != 1:
                raise ValueError("Unsupported private config version")
        return {"packVersion": 1, "vehicleApi": 1,
                "sectionsPresent": sorted(manifest["sections"]),
                "sectionsMissing": sorted(set(ROLES) - set(manifest["sections"])),
                "privatePresent": private, "activation": "NOT_QUALIFIED",
                "integrity": "checked", "signature": "not-verified"}

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("archive")
    parser.add_argument("--private", action="store_true", help="Allow presence of personal config; never print it")
    args = parser.parse_args()
    try:
        print(json.dumps(inspect_pack(args.archive, allow_private=args.private), indent=2))
    except (OSError, ValueError, BadZipFile, RuntimeError, NotImplementedError, RecursionError, zlib.error):
        parser.exit(1, "Pack rejected; no content extracted or activated.\n")

if __name__ == "__main__":
    main()
