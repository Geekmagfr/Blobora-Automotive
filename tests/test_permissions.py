"""CORE-04 permission and semantic-reader reference tests."""
import sys
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "apps/core/security"))
from permissions import (AccessDenied, AuthorizedVehicleReader,
                         PermissionConfigurationError, PermissionManager)


class FakeHub:
    def resolve(self, profile, signal, now):
        return {"profile": profile, "signal": signal, "state": "current"}

    def snapshot(self, profile, now):
        return {"profile": profile, "state": "current"}


class PermissionTests(unittest.TestCase):
    def setUp(self):
        self.permissions = PermissionManager()
        self.reader_factory = AuthorizedVehicleReader(FakeHub(), self.permissions)

    def test_default_deny_and_unknown_permission_fail_closed(self):
        self.assertFalse(self.permissions.is_granted("trip-viewer", "vehicle.read"))
        self.assertFalse(self.permissions.is_granted("trip-viewer", "raw.can"))
        self.assertFalse(self.permissions.is_granted([], "vehicle.read"))
        with self.assertRaisesRegex(AccessDenied, "^PERMISSION_DENIED$"):
            self.reader_factory.for_extension("trip-viewer").resolve(
                "generic-demo", "vehicle.speed", None)

    def test_only_requested_and_approved_permissions_are_granted(self):
        grant = self.permissions.configure(
            "trip-viewer",
            requested=["vehicle.read", "location.read"],
            granted=["vehicle.read"],
        )
        self.assertEqual(grant.granted, frozenset({"vehicle.read"}))
        self.assertTrue(self.permissions.is_granted("trip-viewer", "vehicle.read"))
        self.assertFalse(self.permissions.is_granted("trip-viewer", "location.read"))
        client = self.reader_factory.for_extension("trip-viewer")
        self.assertEqual(client.resolve("generic-demo", "vehicle.speed", None), {
            "profile": "generic-demo", "signal": "vehicle.speed", "state": "current",
        })
        self.assertEqual(client.snapshot("generic-demo", None), {
            "profile": "generic-demo", "state": "current",
        })

    def test_grants_cannot_be_spoofed_or_extended_by_reader_client(self):
        self.permissions.configure("allowed-reader", ["vehicle.read"], ["vehicle.read"])
        bound_client = self.reader_factory.for_extension("unprivileged-reader")
        with self.assertRaisesRegex(AccessDenied, "^PERMISSION_DENIED$"):
            bound_client.resolve("generic-demo", "vehicle.speed", None)
        with self.assertRaises(TypeError):
            bound_client.resolve("allowed-reader", "generic-demo", "vehicle.speed", None)
        self.assertFalse(hasattr(bound_client, "write"))
        self.assertFalse(hasattr(bound_client, "raw_frame"))

    def test_grant_must_be_requested_and_failed_update_is_atomic(self):
        self.permissions.configure("trip-viewer", ["vehicle.read"], ["vehicle.read"])
        with self.assertRaisesRegex(PermissionConfigurationError, "^GRANT_NOT_REQUESTED$"):
            self.permissions.configure("trip-viewer", ["media.control"], ["vehicle.read"])
        self.assertTrue(self.permissions.is_granted("trip-viewer", "vehicle.read"))

    def test_all_vehicle_write_permissions_are_hard_disabled(self):
        for permission in ("vehicle.write", "obd.write", "can.write"):
            with self.subTest(permission=permission):
                with self.assertRaisesRegex(PermissionConfigurationError, "^WRITE_DISABLED$"):
                    self.permissions.configure("writer", [permission], [permission])
                self.assertFalse(self.permissions.is_granted("writer", permission))

    def test_unknown_permissions_and_invalid_identities_are_rejected(self):
        with self.assertRaisesRegex(PermissionConfigurationError, "^UNKNOWN_PERMISSION$"):
            self.permissions.configure("trip-viewer", ["raw.can"], [])
        with self.assertRaisesRegex(PermissionConfigurationError, "^INVALID_PERMISSION_SET$"):
            self.permissions.configure("trip-viewer", "vehicle.read", [])
        for extension_id in ("", "UpperCase", "VIN-123", "bad id"):
            with self.subTest(extension_id=extension_id):
                with self.assertRaisesRegex(PermissionConfigurationError, "^INVALID_EXTENSION_ID$"):
                    self.permissions.configure(extension_id, [], [])

    def test_revoke_removes_access_and_is_idempotent(self):
        self.permissions.configure("trip-viewer", ["vehicle.read"], ["vehicle.read"])
        self.permissions.revoke("trip-viewer")
        self.permissions.revoke("trip-viewer")
        self.permissions.revoke([])
        self.assertFalse(self.permissions.is_granted("trip-viewer", "vehicle.read"))


if __name__ == "__main__":
    unittest.main()
