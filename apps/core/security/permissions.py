"""CORE-04: host-side permission gate for semantic extension access.

This reference is an API boundary, not an operating-system sandbox. It exposes
no transport, raw-frame, Android API, or vehicle-write operation.
"""
from dataclasses import dataclass
import re


PERMISSIONS = frozenset({
    "vehicle.read", "vehicle.write",
    "obd.read", "obd.write",
    "can.read", "can.write",
    "media.control", "radio.control",
    "location.read", "network", "storage",
})

_DISABLED_WRITES = frozenset({"vehicle.write", "obd.write", "can.write"})
_EXTENSION_ID = re.compile(r"^[a-z0-9][a-z0-9-]{0,127}$")


class PermissionConfigurationError(ValueError):
    """Invalid permission configuration, reported without sensitive details."""


class AccessDenied(PermissionError):
    """Requested capability is not granted to this extension."""


@dataclass(frozen=True)
class Grant:
    extension_id: str
    requested: frozenset[str]
    granted: frozenset[str]


class PermissionManager:
    """Stores explicit grants; every permission is denied until configured.

    The trusted host supplies ``granted`` after its own policy or user approval.
    An extension can receive only permissions present in ``requested``. The
    initial prototype never grants vehicle, OBD, or CAN writes.
    """

    def __init__(self):
        self._grants = {}

    def configure(self, extension_id, requested, granted=()):
        """Atomically replace one extension's requested and approved sets."""
        if not isinstance(extension_id, str) or not _EXTENSION_ID.fullmatch(extension_id):
            raise PermissionConfigurationError("INVALID_EXTENSION_ID")
        requested_set = self._normalize(requested)
        granted_set = self._normalize(granted)
        if not requested_set <= PERMISSIONS or not granted_set <= PERMISSIONS:
            raise PermissionConfigurationError("UNKNOWN_PERMISSION")
        if not granted_set <= requested_set:
            raise PermissionConfigurationError("GRANT_NOT_REQUESTED")
        if granted_set & _DISABLED_WRITES:
            raise PermissionConfigurationError("WRITE_DISABLED")

        grant = Grant(extension_id, requested_set, granted_set)
        self._grants[extension_id] = grant
        return grant

    def is_granted(self, extension_id, permission):
        """Return false for unregistered extensions and unknown permissions."""
        if (not isinstance(permission, str) or permission not in PERMISSIONS or
                not isinstance(extension_id, str)):
            return False
        grant = self._grants.get(extension_id)
        return grant is not None and permission in grant.granted

    def require(self, extension_id, permission):
        """Raise a stable denial when the extension lacks a capability."""
        if not self.is_granted(extension_id, permission):
            raise AccessDenied("PERMISSION_DENIED")

    def revoke(self, extension_id):
        """Remove all permissions for an extension; safe to repeat."""
        if isinstance(extension_id, str):
            self._grants.pop(extension_id, None)

    @staticmethod
    def _normalize(permissions):
        if isinstance(permissions, str) or not isinstance(
                permissions, (list, tuple, set, frozenset)):
            raise PermissionConfigurationError("INVALID_PERMISSION_SET")
        try:
            return frozenset(permissions)
        except TypeError:
            raise PermissionConfigurationError("INVALID_PERMISSION_SET") from None


class AuthorizedVehicleReader:
    """Trusted host factory for per-extension semantic read clients."""

    def __init__(self, data_hub, permissions):
        if not callable(getattr(data_hub, "resolve", None)) or not callable(
                getattr(data_hub, "snapshot", None)):
            raise TypeError("invalid data hub")
        if not isinstance(permissions, PermissionManager):
            raise TypeError("invalid permission manager")
        self.__data_hub = data_hub
        self.__permissions = permissions

    def for_extension(self, extension_id):
        """Create a client bound to one host-authenticated extension identity."""
        if not isinstance(extension_id, str) or not _EXTENSION_ID.fullmatch(extension_id):
            raise PermissionConfigurationError("INVALID_EXTENSION_ID")
        return _VehicleReadClient(self.__data_hub, self.__permissions, extension_id)


class _VehicleReadClient:
    """Restricted semantic reader bound by the trusted host to one extension."""

    def __init__(self, data_hub, permissions, extension_id):
        self.__data_hub = data_hub
        self.__permissions = permissions
        self.__extension_id = extension_id

    def resolve(self, profile, signal, now):
        self.__permissions.require(self.__extension_id, "vehicle.read")
        return self.__data_hub.resolve(profile, signal, now)

    def snapshot(self, profile, now):
        self.__permissions.require(self.__extension_id, "vehicle.read")
        return self.__data_hub.snapshot(profile, now)
