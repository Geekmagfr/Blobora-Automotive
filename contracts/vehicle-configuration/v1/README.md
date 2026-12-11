# Signed Launcher configuration package v1

J2-04 decision for the first configuration transfer: use one JSON payload signed as a JWS Compact Serialization with RS256. The same `.bconfig` package is downloaded over authenticated HTTPS or imported from local storage/USB. No ZIP container is used: the current configuration is small, and a single bounded document avoids archive extraction and path traversal.

The v1 payload contains only the currently implemented Launcher setting, shortcut order. It does not claim delivery for future widgets, custom icons, vehicle selection, firmware or scripts. New setting families require a coordinated package schema revision.

## Format and trust

- The file is ASCII JWS Compact: `BASE64URL(protected-header).BASE64URL(payload).BASE64URL(signature)`.
- The protected header requires `alg=RS256`, `typ=application/vnd.blobora.vehicle-configuration+jws`, `cty=application/json` and `kid`.
- The payload must satisfy [payload.schema.json](payload.schema.json). JWS signs the exact UTF-8 payload bytes, so no JSON reserialization or canonicalization step is applied by the verifier.
- Maximum package size is 64 KiB. No decompression, scripts, URLs, credentials, VIN, private account identifiers, telemetry or vehicle commands are accepted.
- The Portal signing private key stays outside the repository. The Launcher verifies only public RSA keys pinned in its trusted release keyset. The keyset changes only through a signed Launcher app update; unknown `kid` is refused.
- The signature proves package origin and integrity, not confidentiality. Keep the payload free of private data.

## Online and offline transfer

- **Online:** Launcher requests the latest package over HTTPS with its Portal device grant and the separate `launcher.config.read` scope. The server verifies the device grant, vehicle association, current account role and package target for every request. Reusing `vehicle.read` alone does not grant configuration access.
- **Offline:** user imports the same `.bconfig` file from local storage/USB and confirms the displayed setting change. The APK verifies the bounded JWS against its pinned keyset before parsing/applying the payload.
- Both paths reject malformed, tampered, unsupported, oversized or untrusted-key packages before changing settings. Applying a package stages the new order, validates it against the build's closed shortcut catalogue, then writes it atomically.
- `configRevision` is monotonic for a device's selected configuration. The same already-applied package ID is an idempotent no-op; an older revision is rejected by default. Local rollback requires an explicit user confirmation and is recorded as a local override.
- Packages have no time expiry, so an offline user can import a previously downloaded package. User approval, monotonic revisions and signature validation prevent silent stale replay.

## Device and Cloud authorization

The device grant created under [Device Pairing v1](../../device-pairing/v1/README.md) must separately authorize `launcher.config.read`. That scope does not enable `vehicle.write`, `obd.write`, `can.write`, GPX export or member administration. A Portal user needs an explicit Cloud role that permits configuration publishing before a package is created.

Offline package authenticity does not prove that the local Launcher belongs to a particular real vehicle. Until J7.1 proves vehicle association, the package can change only local presentation preferences and must not unlock real vehicle data or controls.

## Synthetic validation

[payload.schema.json](payload.schema.json) and [synthetic-payload.json](examples/synthetic-payload.json) are synthetic. CI generates a temporary RSA keypair, signs the exact JWS signing input, verifies it, and confirms that a payload mutation fails signature verification. No private signing key is committed or retained.

## References

- [Portal configuration and API](https://github.com/Geekmagfr/Blobora-Portal/blob/main/API.md), authenticated APIs are not yet available.
- [CORE-08 update/recovery](../../../docs/core/ROADMAP.md), trusted signature verification is a required boundary; the reference implementation supplies no release key.
- [RFC 7515 — JSON Web Signature](https://www.rfc-editor.org/rfc/rfc7515.html), compact serialization and signing input.
- [RFC 7518 — JSON Web Algorithms](https://www.rfc-editor.org/rfc/rfc7518.html), RS256.
- [RFC 9700 — OAuth 2.0 Security BCP](https://www.rfc-editor.org/rfc/rfc9700.html), scoped public-client tokens and refresh-token rotation.

This contract does not implement a Portal endpoint, signing service, key distribution or Android import.
