"""CORE-08 in-memory reference for update verification and recovery decisions.

No package is downloaded, written to disk, installed, or applied to a device.
The host must inject a trusted signature verifier and a separate deployment
backend would require its own security review.
"""

from dataclasses import dataclass
from enum import Enum
import hashlib
import hmac
import json
import re


MAX_PACKAGE_BYTES = 64 * 1024 * 1024
_VERSION = re.compile(r"^(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)$")
_IDENTIFIER = re.compile(r"^[a-z0-9][a-z0-9._-]{0,63}$")
_SHA256 = re.compile(r"^[a-f0-9]{64}$")


class UpdateConfigurationError(ValueError):
    """Invalid release metadata or package, without payload details."""


class UpdateError(RuntimeError):
    """Rejected update or transaction transition with a stable error code."""


class UpdateState(str, Enum):
    STAGED = "staged"
    ACTIVATED = "activated"
    COMMITTED = "committed"
    ROLLED_BACK = "rolled_back"


def _parse_version(value):
    if not isinstance(value, str) or not _VERSION.fullmatch(value):
        raise UpdateConfigurationError("INVALID_VERSION")
    return tuple(int(part) for part in value.split("."))


@dataclass(frozen=True)
class ReleaseManifest:
    version: str
    target: str
    minimum_host_api: int
    maximum_host_api: int
    package_sha256: str
    signer_id: str
    signature: bytes

    def __post_init__(self):
        _parse_version(self.version)
        if not isinstance(self.target, str) or not _IDENTIFIER.fullmatch(self.target):
            raise UpdateConfigurationError("INVALID_MANIFEST")
        if (type(self.minimum_host_api) is not int or self.minimum_host_api < 1 or
                type(self.maximum_host_api) is not int or
                self.maximum_host_api < self.minimum_host_api):
            raise UpdateConfigurationError("INVALID_MANIFEST")
        if not isinstance(self.package_sha256, str) or not _SHA256.fullmatch(self.package_sha256):
            raise UpdateConfigurationError("INVALID_MANIFEST")
        if not isinstance(self.signer_id, str) or not _IDENTIFIER.fullmatch(self.signer_id):
            raise UpdateConfigurationError("INVALID_MANIFEST")
        if not isinstance(self.signature, bytes) or not 1 <= len(self.signature) <= 8192:
            raise UpdateConfigurationError("INVALID_MANIFEST")

    def signed_content(self):
        """Return the canonical bytes covered by the host's signature verifier."""
        value = {
            "maximumHostApi": self.maximum_host_api,
            "minimumHostApi": self.minimum_host_api,
            "packageSha256": self.package_sha256,
            "signerId": self.signer_id,
            "target": self.target,
            "version": self.version,
        }
        return json.dumps(value, sort_keys=True, separators=(",", ":")).encode("utf-8")


@dataclass(frozen=True)
class UpdateTransaction:
    previous_version: str
    target_version: str
    target: str
    state: UpdateState


class UpdateManager:
    """Verify update inputs and model a single in-memory update transaction."""

    def __init__(self, *, active_version, target, host_api_version):
        self._active_tuple = _parse_version(active_version)
        if not isinstance(target, str) or not _IDENTIFIER.fullmatch(target):
            raise UpdateConfigurationError("INVALID_TARGET")
        if type(host_api_version) is not int or host_api_version < 1:
            raise UpdateConfigurationError("INVALID_HOST_API")
        self._active_version = active_version
        self.target = target
        self.host_api_version = host_api_version
        self._transaction = None

    @property
    def active_version(self):
        return self._active_version

    @property
    def transaction(self):
        return self._transaction

    def prepare(self, manifest, package, *, signature_verifier, allow_rollback=False):
        """Verify package identity, compatibility, checksum and signed metadata."""
        if not isinstance(manifest, ReleaseManifest):
            raise UpdateConfigurationError("INVALID_MANIFEST")
        if not isinstance(package, bytes) or not 0 < len(package) <= MAX_PACKAGE_BYTES:
            raise UpdateConfigurationError("INVALID_PACKAGE_SIZE")
        if not callable(signature_verifier) or type(allow_rollback) is not bool:
            raise UpdateConfigurationError("INVALID_VERIFIER")
        if self._transaction and self._transaction.state in (UpdateState.STAGED, UpdateState.ACTIVATED):
            raise UpdateError("TRANSACTION_IN_PROGRESS")
        if manifest.target != self.target:
            raise UpdateError("TARGET_MISMATCH")
        if not manifest.minimum_host_api <= self.host_api_version <= manifest.maximum_host_api:
            raise UpdateError("HOST_API_UNSUPPORTED")

        actual_hash = hashlib.sha256(package).hexdigest()
        if not hmac.compare_digest(actual_hash, manifest.package_sha256):
            raise UpdateError("CHECKSUM_MISMATCH")
        try:
            verified = signature_verifier(manifest.signer_id, manifest.signed_content(), manifest.signature)
        except Exception:
            raise UpdateError("SIGNATURE_CHECK_FAILED") from None
        if verified is not True:
            raise UpdateError("SIGNATURE_INVALID")

        target_tuple = _parse_version(manifest.version)
        if target_tuple == self._active_tuple:
            raise UpdateError("VERSION_UNCHANGED")
        if target_tuple < self._active_tuple and not allow_rollback:
            raise UpdateError("ROLLBACK_NOT_AUTHORIZED")

        self._transaction = UpdateTransaction(
            self._active_version, manifest.version, manifest.target, UpdateState.STAGED
        )
        return self._transaction

    def activate(self):
        """Model switching to a staged version without performing device I/O."""
        transaction = self._require_state(UpdateState.STAGED)
        self._active_version = transaction.target_version
        self._active_tuple = _parse_version(self._active_version)
        self._transaction = UpdateTransaction(
            transaction.previous_version, transaction.target_version,
            transaction.target, UpdateState.ACTIVATED,
        )
        return self._transaction

    def complete(self, *, health_check_passed):
        """Commit a healthy activation or restore the previous version."""
        if type(health_check_passed) is not bool:
            raise UpdateConfigurationError("INVALID_HEALTH_RESULT")
        transaction = self._require_state(UpdateState.ACTIVATED)
        if health_check_passed:
            state = UpdateState.COMMITTED
        else:
            self._active_version = transaction.previous_version
            self._active_tuple = _parse_version(self._active_version)
            state = UpdateState.ROLLED_BACK
        self._transaction = UpdateTransaction(
            transaction.previous_version, transaction.target_version,
            transaction.target, state,
        )
        return self._transaction

    def abort(self):
        """Abort staging or restore the prior active version after activation."""
        if self._transaction is None or self._transaction.state not in (
                UpdateState.STAGED, UpdateState.ACTIVATED):
            raise UpdateError("NO_ABORTABLE_TRANSACTION")
        transaction = self._transaction
        if transaction.state is UpdateState.ACTIVATED:
            self._active_version = transaction.previous_version
            self._active_tuple = _parse_version(self._active_version)
        self._transaction = UpdateTransaction(
            transaction.previous_version, transaction.target_version,
            transaction.target, UpdateState.ROLLED_BACK,
        )
        return self._transaction

    def _require_state(self, expected):
        if self._transaction is None or self._transaction.state is not expected:
            raise UpdateError("INVALID_TRANSACTION_STATE")
        return self._transaction
