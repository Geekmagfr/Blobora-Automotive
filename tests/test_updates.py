import hashlib
import unittest

from apps.core.updates.manager import (
    MAX_PACKAGE_BYTES,
    ReleaseManifest,
    UpdateConfigurationError,
    UpdateError,
    UpdateManager,
    UpdateState,
)


PACKAGE = b"synthetic-core-package-v2"


def release(*, version="2.0.0", target="core.generic", minimum_host_api=1,
            maximum_host_api=3, package=PACKAGE, signature=b"signed"):
    return ReleaseManifest(
        version=version,
        target=target,
        minimum_host_api=minimum_host_api,
        maximum_host_api=maximum_host_api,
        package_sha256=hashlib.sha256(package).hexdigest(),
        signer_id="release-key-1",
        signature=signature,
    )


class UpdateManagerTests(unittest.TestCase):
    def setUp(self):
        self.manager = UpdateManager(
            active_version="1.0.0", target="core.generic", host_api_version=2
        )
        self.verify = lambda signer, content, signature: (
            signer == "release-key-1" and bool(content) and signature == b"signed"
        )

    def test_prepare_checks_digest_signature_and_compatibility_before_staging(self):
        transaction = self.manager.prepare(release(), PACKAGE, signature_verifier=self.verify)
        self.assertEqual(transaction.state, UpdateState.STAGED)
        self.assertEqual(self.manager.active_version, "1.0.0")

    def test_checksum_mismatch_preserves_active_version_and_transaction(self):
        with self.assertRaisesRegex(UpdateError, "^CHECKSUM_MISMATCH$"):
            self.manager.prepare(release(), b"different bytes", signature_verifier=self.verify)
        self.assertEqual(self.manager.active_version, "1.0.0")
        self.assertIsNone(self.manager.transaction)

    def test_bad_signature_or_verifier_failure_is_closed(self):
        with self.assertRaisesRegex(UpdateError, "^SIGNATURE_INVALID$"):
            self.manager.prepare(release(signature=b"bad"), PACKAGE, signature_verifier=self.verify)

        def broken_verifier(*_):
            raise RuntimeError("private verifier detail")

        with self.assertRaisesRegex(UpdateError, "^SIGNATURE_CHECK_FAILED$"):
            self.manager.prepare(release(), PACKAGE, signature_verifier=broken_verifier)
        self.assertEqual(self.manager.active_version, "1.0.0")
        self.assertIsNone(self.manager.transaction)

    def test_wrong_target_or_host_api_is_rejected(self):
        with self.assertRaisesRegex(UpdateError, "^TARGET_MISMATCH$"):
            self.manager.prepare(release(target="core.other"), PACKAGE, signature_verifier=self.verify)
        with self.assertRaisesRegex(UpdateError, "^HOST_API_UNSUPPORTED$"):
            self.manager.prepare(
                release(minimum_host_api=3), PACKAGE, signature_verifier=self.verify
            )
        self.assertEqual(self.manager.active_version, "1.0.0")

    def test_unchanged_or_unauthorized_downgrade_is_rejected(self):
        with self.assertRaisesRegex(UpdateError, "^VERSION_UNCHANGED$"):
            self.manager.prepare(
                release(version="1.0.0"), PACKAGE, signature_verifier=self.verify
            )
        with self.assertRaisesRegex(UpdateError, "^ROLLBACK_NOT_AUTHORIZED$"):
            self.manager.prepare(
                release(version="0.9.0"), PACKAGE, signature_verifier=self.verify
            )

    def test_explicit_rollback_still_requires_signature_and_compatibility(self):
        self.manager = UpdateManager(
            active_version="2.0.0", target="core.generic", host_api_version=2
        )
        tx = self.manager.prepare(
            release(version="1.9.0"), PACKAGE, signature_verifier=self.verify,
            allow_rollback=True,
        )
        self.assertEqual(tx.state, UpdateState.STAGED)

    def test_activation_and_health_success_commit(self):
        self.manager.prepare(release(), PACKAGE, signature_verifier=self.verify)
        active = self.manager.activate()
        self.assertEqual(active.state, UpdateState.ACTIVATED)
        self.assertEqual(self.manager.active_version, "2.0.0")
        complete = self.manager.complete(health_check_passed=True)
        self.assertEqual(complete.state, UpdateState.COMMITTED)
        self.assertEqual(self.manager.active_version, "2.0.0")

    def test_failed_health_check_rolls_back_to_previous_version(self):
        self.manager.prepare(release(), PACKAGE, signature_verifier=self.verify)
        self.manager.activate()
        rolled_back = self.manager.complete(health_check_passed=False)
        self.assertEqual(rolled_back.state, UpdateState.ROLLED_BACK)
        self.assertEqual(self.manager.active_version, "1.0.0")

    def test_abort_before_or_after_activation_preserves_previous_version(self):
        self.manager.prepare(release(), PACKAGE, signature_verifier=self.verify)
        self.manager.abort()
        self.assertEqual(self.manager.active_version, "1.0.0")
        self.manager.prepare(release(), PACKAGE, signature_verifier=self.verify)
        self.manager.activate()
        self.manager.abort()
        self.assertEqual(self.manager.active_version, "1.0.0")
        self.assertEqual(self.manager.transaction.state, UpdateState.ROLLED_BACK)

    def test_only_one_transaction_can_be_in_progress(self):
        self.manager.prepare(release(), PACKAGE, signature_verifier=self.verify)
        with self.assertRaisesRegex(UpdateError, "^TRANSACTION_IN_PROGRESS$"):
            self.manager.prepare(release(version="3.0.0"), PACKAGE, signature_verifier=self.verify)

    def test_invalid_transitions_and_package_sizes_are_rejected(self):
        with self.assertRaisesRegex(UpdateError, "^INVALID_TRANSACTION_STATE$"):
            self.manager.activate()
        with self.assertRaisesRegex(UpdateConfigurationError, "^INVALID_PACKAGE_SIZE$"):
            self.manager.prepare(release(), b"", signature_verifier=self.verify)
        with self.assertRaisesRegex(UpdateConfigurationError, "^INVALID_VERIFIER$"):
            self.manager.prepare(release(), PACKAGE, signature_verifier=None)
        with self.assertRaisesRegex(UpdateConfigurationError, "^INVALID_HEALTH_RESULT$"):
            self.manager.prepare(release(), PACKAGE, signature_verifier=self.verify)
            self.manager.activate()
            self.manager.complete(health_check_passed=1)

    def test_invalid_release_manifest_is_rejected(self):
        valid = release()
        for field, value in (("version", "v2"), ("target", "../core"),
                             ("minimum_host_api", True), ("package_sha256", "0"),
                             ("signature", b"")):
            args = dict(valid.__dict__)
            args[field] = value
            with self.subTest(field=field):
                with self.assertRaises(UpdateConfigurationError):
                    ReleaseManifest(**args)

    def test_package_limit_is_explicit(self):
        self.assertEqual(MAX_PACKAGE_BYTES, 64 * 1024 * 1024)


if __name__ == "__main__":
    unittest.main()
