# Launcher → Cloud GPX upload v1

J2-05 defines an explicit transfer of one completed trip's GPX file from the native Launcher to Auto Cloud. It is an upload of a user-selected trip file, not live vehicle telemetry, continuous location tracking or a vehicle command.

The Portal's authenticated resource API and device authorization endpoints do not exist yet. This contract defines the intended route and checks; it does not claim that Portal accepts the requests today.

## Request

- Method and route: `POST /cloud/api/v1/device/trips/gpx` at the trusted Portal origin.
- TLS is required. The Launcher uses the device-grant access token in `Authorization: Bearer …`; tokens never appear in URLs, files, GPX content or logs.
- The grant is separately and explicitly approved for `trip.gpx.upload`, one account, one enrolled device and one vehicle. It grants no `vehicle.read`, vehicle write, export, member-management or configuration permission. The server checks grant status and the current `cloud.trajet.importer` role on every upload.
- The target vehicle comes from the grant, never a request path/body field. The upload route never trusts a client-supplied vehicle identifier.
- The request body is raw `application/gpx+xml`, GPX 1.1, UTF-8. No multipart wrapper, ZIP, compression, external fetch or filename is needed.
- `Blobora-Upload-Id` is a client-generated UUID retained across retries. `Content-Digest` uses RFC 9530's `sha-256=:BASE64:` syntax and covers the exact body bytes. The server recomputes it before parsing; the digest detects content mismatch but does not authenticate the sender.
- Maximum body: 5 MiB. Maximum: one track and 100,000 track points per file. The accepted subset contains GPX 1.1 root, optional metadata, exactly one track, one or more track segments, and track points with latitude/longitude plus optional elevation/time. Waypoints, routes, extensions, DTDs, entities, external references, and unknown namespaces/elements are rejected. Validate against a locally available trusted GPX 1.1 schema; never fetch a schema or resource named by the file.
- A successful response uses [upload-result.schema.json](upload-result.schema.json). It returns only the upload ID, result and server receive time. It does not echo coordinates, filename, vehicle ID, user ID or the source file.

## Authorization and privacy

The Launcher asks the user to approve the distinct `trip.gpx.upload` scope in Portal. It is not inferred from J2-03's `vehicle.read` grant and cannot be escalated from it. Portal checks the user's current vehicle role on every request. Revoking the grant, device or vehicle role immediately blocks subsequent uploads.

Uploads are opt-in. The Launcher offers a per-trip upload action; any future automatic-upload setting must be an explicit, revocable user choice. Until the user opts in, no GPX leaves the device. GPX tracks are sensitive location data: store pending copies only in app-private storage, exclude them and their coordinates from telemetry/logs, and keep the original local trip file after upload.

## Offline queue, retry and deduplication

- If the user has opted in and the network is unavailable, enqueue the exact file bytes with its upload UUID and digest. Queue at most 10 files / 50 MiB, for up to 30 days. On capacity or expiry, stop automatic retries and notify the user; never evict a trip silently. The source trip remains local.
- Retry only transient network failures and HTTP 429/503, with exponential delay starting at 1 second and capped at 60 seconds; honor a valid `Retry-After` when longer. Retry with the same upload UUID and exact body bytes. Do not retry authorization, validation, version or conflict failures automatically.
- The server keeps an idempotency record for 90 days. Same upload UUID and same digest returns the original accepted result as `duplicate`; same UUID with a different digest returns `409 CONFLICT`. A new UUID is required for an intentional new upload.
- Server acceptance does not delete the local trip. The user can clear the queued copy after confirmation; retention/deletion of the Cloud copy follows CLD-12 policy.

## HTTP results

| HTTP | Meaning |
|---:|---|
| 201 | New file accepted; response status `accepted`. |
| 200 | Exact upload retry; original result returned as `duplicate`. |
| 400 / 413 / 415 / 422 | `INVALID_INPUT` for malformed, oversized, unsupported or invalid GPX. |
| 401 | `UNAUTHENTICATED` for absent, expired, revoked or invalid grant. |
| 403 / 404 | `ACCESS_DENIED`; do not reveal whether the private vehicle exists. |
| 409 | `CONFLICT` when an upload ID is reused with different body bytes. |
| 429 / 503 | `UNAVAILABLE`, optionally with `Retry-After`. |

Errors use the closed [Shared error envelope v1](../../errors/v1/README.md). Responses containing private data use `Cache-Control: private, no-store`. No error or log contains coordinates, raw GPX, token, filename, VIN or account identifier.

## Semantics and boundaries

The upload represents one completed trip. The server may derive a trace and timestamps from valid GPX points; it must not infer engine-on time, fuel consumed, odometer, costs or vehicle identity from GPX. Those values remain unknown unless separately sourced and labeled. Vehicle API observations and live telemetry batches are outside this v1.

Contracts, fixture, and tests are synthetic. They do not implement a Portal endpoint, OAuth grant, Android queue, GPX parser, Cloud storage or real trip upload.

## References

- [GPX 1.1 schema documentation](https://www.topografix.com/GPX/1/1/), track/segment/point structure and WGS84 coordinate semantics.
- [RFC 9530 — Digest Fields](https://www.rfc-editor.org/rfc/rfc9530.html), `Content-Digest` over exact HTTP content bytes.
- [RFC 9110 — HTTP Semantics](https://www.rfc-editor.org/rfc/rfc9110.html), method and retry semantics.
- [J2-03 device-pairing v1](../../device-pairing/v1/README.md), public Launcher client and separately consented scoped grants.
- [Portal access-control policy](../../../docs/components/cloud/ACCESS_CONTROL.md), per-vehicle role checks.
