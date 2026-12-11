"""J2-04 signed Launcher configuration package contract."""
import base64
import json
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest

from jsonschema import Draft202012Validator, FormatChecker, ValidationError

ROOT = Path(__file__).resolve().parents[1] / "contracts/vehicle-configuration/v1"
SCHEMA = json.loads((ROOT / "payload.schema.json").read_text())
PAYLOAD = json.loads((ROOT / "examples/synthetic-payload.json").read_text())
VALIDATOR = Draft202012Validator(SCHEMA, format_checker=FormatChecker())
OPENSSL = shutil.which("openssl")


def b64url(data):
    return base64.urlsafe_b64encode(data).rstrip(b"=")


def compact_jws(payload_bytes, private_key):
    protected = b64url(json.dumps({
        "alg": "RS256",
        "typ": "application/vnd.blobora.vehicle-configuration+jws",
        "cty": "application/json",
        "kid": "synthetic-key-1",
    }, separators=(",", ":"), sort_keys=True).encode())
    encoded_payload = b64url(payload_bytes)
    signing_input = protected + b"." + encoded_payload
    with tempfile.NamedTemporaryFile() as input_file, tempfile.NamedTemporaryFile() as signature_file:
        input_file.write(signing_input)
        input_file.flush()
        subprocess.run(
            [OPENSSL, "dgst", "-sha256", "-sign", str(private_key), "-out", signature_file.name, input_file.name],
            check=True,
            capture_output=True,
        )
        signature_file.seek(0)
        signature = b64url(signature_file.read())
    return signing_input + b"." + signature


def verify_compact_jws(jws, public_key, directory):
    protected, payload, signature = jws.split(b".")
    signing_input = protected + b"." + payload
    signature_bytes = base64.urlsafe_b64decode(signature + b"=" * (-len(signature) % 4))
    input_path = Path(directory) / "signing-input.bin"
    signature_path = Path(directory) / "signature.bin"
    input_path.write_bytes(signing_input)
    signature_path.write_bytes(signature_bytes)
    return subprocess.run(
        [OPENSSL, "dgst", "-sha256", "-verify", str(public_key), "-signature", str(signature_path), str(input_path)],
        capture_output=True,
    ).returncode == 0


@unittest.skipUnless(OPENSSL, "OpenSSL CLI is required for JWS RS256 interoperability tests")
class VehicleConfigurationPackageTests(unittest.TestCase):
    def test_schema_and_synthetic_payload(self):
        Draft202012Validator.check_schema(SCHEMA)
        VALIDATOR.validate(PAYLOAD)

    def test_temporary_rs256_package_verifies_and_tampering_fails(self):
        with tempfile.TemporaryDirectory() as directory:
            private_key = Path(directory) / "temporary-private.pem"
            public_key = Path(directory) / "temporary-public.pem"
            subprocess.run(
                ["openssl", "genpkey", "-algorithm", "RSA", "-pkeyopt", "rsa_keygen_bits:2048", "-out", str(private_key)],
                check=True,
                capture_output=True,
            )
            subprocess.run(
                ["openssl", "pkey", "-in", str(private_key), "-pubout", "-out", str(public_key)],
                check=True,
                capture_output=True,
            )
            payload_bytes = json.dumps(PAYLOAD, separators=(",", ":"), sort_keys=True).encode()
            jws = compact_jws(payload_bytes, private_key)
            self.assertTrue(verify_compact_jws(jws, public_key, directory))
            protected, encoded_payload, signature = jws.split(b".")
            decoded_payload = base64.urlsafe_b64decode(encoded_payload + b"=" * (-len(encoded_payload) % 4))
            tampered_payload = decoded_payload.replace(b"launcher-settings", b"android-settings", 1)
            self.assertNotEqual(decoded_payload, tampered_payload)
            tampered = b".".join((protected, b64url(tampered_payload), signature))
            self.assertFalse(verify_compact_jws(tampered, public_key, directory))

    def test_vehicle_commands_private_fields_and_unknown_versions_are_rejected(self):
        for mutation in (
            {"packageVersion": 2},
            {"vehicleCommand": "start-engine"},
            {"vin": "not-allowed"},
            {"configuration": {"shortcutOrder": ["diagnostic"], "script": "run"}},
        ):
            with self.subTest(mutation=mutation):
                candidate = {**PAYLOAD, **mutation}
                with self.assertRaises(ValidationError):
                    VALIDATOR.validate(candidate)


if __name__ == "__main__":
    unittest.main()
