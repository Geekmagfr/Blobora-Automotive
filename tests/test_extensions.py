import unittest

from apps.core.capabilities.manager import CapabilityRequirements, Compatibility
from apps.core.extensions.manager import (
    ExtensionConfigurationError,
    ExtensionManager,
    ExtensionManifest,
    ExtensionState,
    LifecycleError,
)
from apps.core.security.permissions import PermissionManager


def manifest(*, api_version=1, required=(), optional=(), permissions=("vehicle.read",)):
    return ExtensionManifest(
        extension_id="trip-viewer",
        name="Trip Viewer",
        version="1.2.3",
        api_version=api_version,
        license="MIT",
        prerequisites=CapabilityRequirements(required=required, optional=optional),
        requested_permissions=permissions,
    )


class ExtensionManagerTests(unittest.TestCase):
    def setUp(self):
        self.permissions = PermissionManager()
        self.manager = ExtensionManager(supported_api_version=1, permission_manager=self.permissions)

    def test_manifest_validation_rejects_bad_identifiers_versions_and_permissions(self):
        base = dict(name="Trip Viewer", version="1.2.3", api_version=1, license="MIT",
                    prerequisites=CapabilityRequirements())
        for extra in (
            {"extension_id": "Bad ID"},
            {"version": "1.2"},
            {"api_version": True},
            {"license": "unknown license"},
            {"requested_permissions": ["raw.can.frame"]},
        ):
            values = {"extension_id": "trip-viewer", "requested_permissions": (), **base, **extra}
            with self.subTest(extra=extra):
                with self.assertRaisesRegex(ExtensionConfigurationError, "^INVALID_MANIFEST$"):
                    ExtensionManifest(**values)

    def test_registration_is_default_deny_and_enables_only_after_host_approval(self):
        record = self.manager.register(manifest(), approved_permissions=["vehicle.read"])
        self.assertEqual(record.state, ExtensionState.INSTALLED)
        self.assertFalse(self.permissions.is_granted("trip-viewer", "vehicle.read"))
        enabled, evaluation = self.manager.enable("trip-viewer", observed={})
        self.assertEqual(enabled.state, ExtensionState.ENABLED)
        self.assertEqual(evaluation.compatibility, Compatibility.COMPATIBLE)
        self.assertTrue(self.permissions.is_granted("trip-viewer", "vehicle.read"))

    def test_incompatible_or_wrong_api_never_grants_permissions(self):
        self.manager.register(manifest(required=["hardware.can_adapter"]), approved_permissions=["vehicle.read"])
        with self.assertRaisesRegex(LifecycleError, "^PREREQUISITES_UNSATISFIED$"):
            self.manager.enable("trip-viewer", observed={})
        self.assertFalse(self.permissions.is_granted("trip-viewer", "vehicle.read"))

        other = ExtensionManager(supported_api_version=2, permission_manager=PermissionManager())
        other.register(manifest(), approved_permissions=["vehicle.read"])
        with self.assertRaisesRegex(LifecycleError, "^API_VERSION_UNSUPPORTED$"):
            other.enable("trip-viewer", observed={})
        self.assertFalse(other.permissions.is_granted("trip-viewer", "vehicle.read"))

    def test_optional_gaps_allow_degraded_enablement(self):
        self.manager.register(
            manifest(optional=["hardware.bluetooth_le"]), approved_permissions=["vehicle.read"]
        )
        _, evaluation = self.manager.enable("trip-viewer", observed={})
        self.assertEqual(evaluation.compatibility, Compatibility.DEGRADED)

    def test_invalid_approval_is_rejected_without_registration(self):
        for approval in (["location.read"], ["can.write"], ["vehicle.read", "vehicle.read"]):
            with self.subTest(approval=approval):
                manager = ExtensionManager(supported_api_version=1)
                with self.assertRaisesRegex(ExtensionConfigurationError, "^INVALID_APPROVAL$"):
                    manager.register(manifest(), approved_permissions=approval)
                self.assertEqual(manager.list(), ())

    def test_registration_clears_stale_grants_for_reused_identity(self):
        self.permissions.configure("trip-viewer", ["vehicle.read"], ["vehicle.read"])
        self.assertTrue(self.permissions.is_granted("trip-viewer", "vehicle.read"))
        self.manager.register(manifest(), approved_permissions=[])
        self.assertFalse(self.permissions.is_granted("trip-viewer", "vehicle.read"))

    def test_disable_revokes_and_is_idempotent(self):
        self.manager.register(manifest(), approved_permissions=["vehicle.read"])
        self.manager.enable("trip-viewer", observed={})
        disabled = self.manager.disable("trip-viewer")
        self.assertEqual(disabled.state, ExtensionState.DISABLED)
        self.assertFalse(self.permissions.is_granted("trip-viewer", "vehicle.read"))
        self.assertEqual(self.manager.disable("trip-viewer").state, ExtensionState.DISABLED)

    def test_remove_revokes_and_cannot_be_reenabled(self):
        self.manager.register(manifest(), approved_permissions=["vehicle.read"])
        self.manager.enable("trip-viewer", observed={})
        removed = self.manager.remove("trip-viewer")
        self.assertEqual(removed.state, ExtensionState.REMOVED)
        self.assertFalse(self.permissions.is_granted("trip-viewer", "vehicle.read"))
        with self.assertRaisesRegex(LifecycleError, "^REMOVED$"):
            self.manager.enable("trip-viewer", observed={})

    def test_lifecycle_rejects_duplicates_and_invalid_transitions(self):
        self.manager.register(manifest())
        with self.assertRaisesRegex(LifecycleError, "^ALREADY_REGISTERED$"):
            self.manager.register(manifest())
        self.manager.enable("trip-viewer", observed={})
        with self.assertRaisesRegex(LifecycleError, "^ALREADY_ENABLED$"):
            self.manager.enable("trip-viewer", observed={})
        self.manager.remove("trip-viewer")
        with self.assertRaisesRegex(LifecycleError, "^REMOVED$"):
            self.manager.disable("trip-viewer")

    def test_records_are_immutable_and_list_order_is_stable(self):
        self.manager.register(manifest())
        self.manager.register(ExtensionManifest(
            extension_id="audio-tools", name="Audio Tools", version="1.0.0", api_version=1,
            license="Apache-2.0", prerequisites=CapabilityRequirements(), requested_permissions=(),
        ))
        self.assertEqual([x.manifest.extension_id for x in self.manager.list()], ["audio-tools", "trip-viewer"])
        with self.assertRaises(AttributeError):
            self.manager.get("trip-viewer").state = ExtensionState.ENABLED

    def test_manager_has_no_extension_code_loading_surface(self):
        for method in ("load", "execute", "start_process", "load_apk"):
            self.assertFalse(hasattr(self.manager, method))


if __name__ == "__main__":
    unittest.main()
