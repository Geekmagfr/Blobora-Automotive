# CORE-08 — Update and recovery reference

This Python reference verifies update metadata and models a single in-memory transaction. It checks target and host API compatibility, computes SHA-256 over package bytes, and requires a host-supplied signature verifier for canonical manifest bytes. No permissive verifier, signing key, network client, filesystem writer, installer, or deployment backend is included.

The update must move to a different version. A downgrade requires the explicit `allow_rollback=True` decision and still must pass checksum, compatibility, and signature verification. Activation is modeled in memory only. A failed health result or explicit abort restores the prior active version; a passed health result commits the version.

This reference does not prove that a supplied verifier is trustworthy, manage signing keys, persist recovery state across process or device failure, download artifacts, replace system files, or update an Android device. Production key custody, durable atomic switching, boot recovery, and deployment integration need a separate security review and device qualification.

## Validation

From the repository root:

```sh
python -m unittest discover -s tests -p test_updates.py -v
```
