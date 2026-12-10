"""CORE-07 host reference for extension metadata and authorization lifecycle.

This module does not load or execute extension code. `ENABLED` means the host
has accepted the manifest, capability evidence, and permission approval state.
"""

from dataclasses import dataclass
from enum import Enum
import re

from apps.core.capabilities.manager import (
    CapabilityManager,
    CapabilityRequirements,
    Compatibility,
)
from apps.core.security.permissions import (
    PERMISSIONS,
    AccessDenied,
    PermissionConfigurationError,
    PermissionManager,
)


_EXTENSION_ID = re.compile(r"^[a-z0-9][a-z0-9-]{0,127}$")
_VERSION = re.compile(r"^(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)$")
_LICENSE = re.compile(r"^[A-Za-z0-9][A-Za-z0-9.+-]{0,63}$")
_DISABLED_WRITES = frozenset({"vehicle.write", "obd.write", "can.write"})


class ExtensionConfigurationError(ValueError):
    """Invalid extension metadata or host approval, without payload details."""


class LifecycleError(RuntimeError):
    """Rejected lifecycle transition with a stable, non-sensitive code."""


class ExtensionState(str, Enum):
    INSTALLED = "installed"
    ENABLED = "enabled"
    DISABLED = "disabled"
    REMOVED = "removed"


@dataclass(frozen=True, init=False)
class ExtensionManifest:
    extension_id: str
    name: str
    version: str
    api_version: int
    license: str
    prerequisites: CapabilityRequirements
    requested_permissions: frozenset[str]

    def __init__(self, *, extension_id, name, version, api_version, license,
                 prerequisites, requested_permissions=()):
        if not isinstance(extension_id, str) or not _EXTENSION_ID.fullmatch(extension_id):
            raise ExtensionConfigurationError("INVALID_MANIFEST")
        if (not isinstance(name, str) or not name or name != name.strip() or
                len(name) > 80 or any(ord(char) < 32 for char in name)):
            raise ExtensionConfigurationError("INVALID_MANIFEST")
        if not isinstance(version, str) or not _VERSION.fullmatch(version):
            raise ExtensionConfigurationError("INVALID_MANIFEST")
        if type(api_version) is not int or api_version < 1:
            raise ExtensionConfigurationError("INVALID_MANIFEST")
        if not isinstance(license, str) or not _LICENSE.fullmatch(license):
            raise ExtensionConfigurationError("INVALID_MANIFEST")
        if not isinstance(prerequisites, CapabilityRequirements):
            raise ExtensionConfigurationError("INVALID_MANIFEST")
        if isinstance(requested_permissions, (str, bytes)):
            raise ExtensionConfigurationError("INVALID_MANIFEST")
        try:
            permissions = tuple(requested_permissions)
        except TypeError:
            raise ExtensionConfigurationError("INVALID_MANIFEST") from None
        if (any(not isinstance(item, str) or item not in PERMISSIONS for item in permissions) or
                len(set(permissions)) != len(permissions)):
            raise ExtensionConfigurationError("INVALID_MANIFEST")
        object.__setattr__(self, "extension_id", extension_id)
        object.__setattr__(self, "name", name)
        object.__setattr__(self, "version", version)
        object.__setattr__(self, "api_version", api_version)
        object.__setattr__(self, "license", license)
        object.__setattr__(self, "prerequisites", prerequisites)
        object.__setattr__(self, "requested_permissions", frozenset(permissions))


@dataclass(frozen=True)
class ExtensionRecord:
    manifest: ExtensionManifest
    approved_permissions: frozenset[str]
    state: ExtensionState


class ExtensionManager:
    """Manage in-memory extension records and their host authorization state."""

    def __init__(self, *, supported_api_version, capability_manager=None,
                 permission_manager=None):
        if type(supported_api_version) is not int or supported_api_version < 1:
            raise ExtensionConfigurationError("INVALID_API_VERSION")
        self.supported_api_version = supported_api_version
        self.capabilities = capability_manager or CapabilityManager()
        self.permissions = permission_manager or PermissionManager()
        if not isinstance(self.capabilities, CapabilityManager):
            raise ExtensionConfigurationError("INVALID_CAPABILITY_MANAGER")
        if not isinstance(self.permissions, PermissionManager):
            raise ExtensionConfigurationError("INVALID_PERMISSION_MANAGER")
        self._records = {}

    def register(self, manifest, *, approved_permissions=()):
        """Register a validated manifest and trusted host approval subset."""
        if not isinstance(manifest, ExtensionManifest):
            raise ExtensionConfigurationError("INVALID_MANIFEST")
        if manifest.extension_id in self._records:
            raise LifecycleError("ALREADY_REGISTERED")
        if isinstance(approved_permissions, (str, bytes)):
            raise ExtensionConfigurationError("INVALID_APPROVAL")
        try:
            approved = tuple(approved_permissions)
        except TypeError:
            raise ExtensionConfigurationError("INVALID_APPROVAL") from None
        if (any(not isinstance(item, str) or item not in PERMISSIONS for item in approved) or
                len(set(approved)) != len(approved) or
                not set(approved) <= manifest.requested_permissions or
                set(approved) & _DISABLED_WRITES):
            raise ExtensionConfigurationError("INVALID_APPROVAL")
        # A reused host permission store must not carry grants into a new record.
        self.permissions.revoke(manifest.extension_id)
        self._records[manifest.extension_id] = ExtensionRecord(
            manifest, frozenset(approved), ExtensionState.INSTALLED
        )
        return self._records[manifest.extension_id]

    def get(self, extension_id):
        """Return one immutable record, including removed tombstones."""
        if not isinstance(extension_id, str) or extension_id not in self._records:
            raise LifecycleError("NOT_REGISTERED")
        return self._records[extension_id]

    def list(self):
        """Return records in deterministic extension-id order."""
        return tuple(self._records[key] for key in sorted(self._records))

    def enable(self, extension_id, *, observed, declared=()):
        record = self.get(extension_id)
        if record.state is ExtensionState.REMOVED:
            raise LifecycleError("REMOVED")
        if record.state is ExtensionState.ENABLED:
            raise LifecycleError("ALREADY_ENABLED")
        manifest = record.manifest
        if manifest.api_version != self.supported_api_version:
            raise LifecycleError("API_VERSION_UNSUPPORTED")
        result = self.capabilities.evaluate(
            manifest.prerequisites, observed=observed, declared=declared
        )
        if result.compatibility is Compatibility.INCOMPATIBLE:
            raise LifecycleError("PREREQUISITES_UNSATISFIED")
        try:
            self.permissions.configure(
                extension_id,
                manifest.requested_permissions,
                record.approved_permissions,
            )
        except PermissionConfigurationError:
            raise LifecycleError("PERMISSION_APPROVAL_INVALID") from None
        enabled = ExtensionRecord(manifest, record.approved_permissions, ExtensionState.ENABLED)
        self._records[extension_id] = enabled
        return enabled, result

    def disable(self, extension_id):
        record = self.get(extension_id)
        if record.state is ExtensionState.REMOVED:
            raise LifecycleError("REMOVED")
        self.permissions.revoke(extension_id)
        if record.state is not ExtensionState.DISABLED:
            record = ExtensionRecord(record.manifest, record.approved_permissions, ExtensionState.DISABLED)
            self._records[extension_id] = record
        return record

    def remove(self, extension_id):
        record = self.get(extension_id)
        if record.state is ExtensionState.REMOVED:
            raise LifecycleError("REMOVED")
        self.permissions.revoke(extension_id)
        removed = ExtensionRecord(record.manifest, frozenset(), ExtensionState.REMOVED)
        self._records[extension_id] = removed
        return removed
