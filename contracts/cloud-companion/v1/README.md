# Cloud–Companion API v1

J2-01 decision for the current Companion PWA: serve it from the same Portal origin as Auto Cloud and use HTTPS JSON request/response endpoints under `/cloud/api/v1/`. The PWA reuses the authenticated Portal session. It does not create a second identity, keep an OAuth token in browser storage, or call a cross-origin API.

This is the synchronous application-data path for authorized Cloud/Companion views. It does not decide the simulator remote-control channel, Launcher/Blobbox transfer, offline mutation queue, or live telemetry streaming.

## Alternatives and decision

| Option | Decision | Reason |
|---|---|---|
| Same-origin HTTPS JSON over ordinary HTTP request/response | **Choose for Cloud–Companion v1** | Fits the Portal module architecture and existing Portal session; avoids CORS and a new browser token lifecycle. The PWA can remain installable while using relative API paths. |
| Browser obtains OIDC bearer tokens and calls a separate API origin | Defer | Portal already supports OIDC code + PKCE, but its authenticated resource API is not currently available. This would add a public-client token lifecycle and cross-origin policy before the Companion needs a separate deployment. Revisit only if independent hosting becomes a requirement. |
| WebSocket or Server-Sent Events | Defer | Current Companion requirements are authorized consultation and settings, with no Cloud-to-Companion live push requirement. Revisit for a concrete real-time use case; do not make a persistent channel a prerequisite. |
| File transfer | Not for this path | Appropriate for packages or offline import/export, which are separate J2 scenarios; not for ordinary screen reads and small actions. |

The Portal security model describes one authenticated session for all modules and requires server-side authorization before restricted reads and writes. The Portal API documentation says its authenticated API is not yet available; this contract is for routes implemented by the Auto Cloud module and consumed by the same-origin PWA, not a claim that the generic Portal API already supports it.

## Request and response rules

- Use HTTPS only outside local development. Use JSON UTF-8 and relative same-origin paths below `/cloud/api/v1/`.
- Successful responses use the envelope in [response.schema.json](response.schema.json). The `data` value must match the endpoint's separately versioned resource schema; this envelope does not make arbitrary payloads valid.
- Error responses use the closed [Shared error envelope v1](../../errors/v1/README.md), with no free-form message or sensitive detail.
- Every request uses the Portal session. The server checks `cloud.acceder` and the role for the requested vehicle/object on every protected read and write. An identifier in a URL or payload never grants access.
- State-changing requests use Portal CSRF protection. No CORS exception is required for the same-origin client.
- Private responses use `Cache-Control: private, no-store`. The PWA may cache its static shell; it must not cache private API responses or queued writes under this contract.
- Vehicle data remains read-only. This contract does not expose a command to the vehicle.

## HTTP status mapping

The semantic code remains the stable application contract; HTTP status is the transport mapping:

| HTTP | Error code | Use |
|---:|---|---|
| 400 | `INVALID_INPUT` | Request data does not match the endpoint contract. |
| 400 | `UNSUPPORTED_VERSION` | Requested API version is not supported. |
| 401 | `UNAUTHENTICATED` | Missing, expired, or invalid Portal session. |
| 403 | `ACCESS_DENIED` | Application-level refusal that does not disclose a private resource. |
| 404 | `ACCESS_DENIED` | Missing or inaccessible private vehicle/object; use the same status and body for both. |
| 404 | `NOT_FOUND` | Non-private route/resource whose absence is safe to disclose. |
| 409 | `CONFLICT` | Current resource state prevents the requested operation. |
| 503 | `UNAVAILABLE` | Service or required data temporarily unavailable. |
| 500 | `INTERNAL` | Unexpected failure; details remain server-side. |

Clients localize messages by semantic code. Responses do not contain exception text, VINs, account identifiers, coordinates, request payloads, or private resource names.

A client must not automatically repeat a state-changing request after an ambiguous network failure. Retry and idempotency keys for mutations, offline queues, rate and size limits, and cache revalidation require their own J2 specification.

## Versioning

The path version is `v1`. Breaking changes require a new version and coordinated producer/consumer tests. Unknown versions fail closed with `UNSUPPORTED_VERSION`, without accepting partial payloads.

## Sources

- [Portal security requirements](https://github.com/Geekmagfr/Blobora-Portal/blob/main/SECURITY.md), authentication, authorization, CSRF, caching.
- [Portal API](https://github.com/Geekmagfr/Blobora-Portal/blob/main/API.md), OIDC support and current absence of authenticated resource API.
- [RFC 10017 — OAuth 2.0 for Browser-Based Applications](https://www.rfc-editor.org/rfc/rfc10017.html), §1 notes that same-domain frontend/API architectures can rely on maintained application authentication state instead of OAuth.
- [RFC 9110 — HTTP Semantics](https://www.rfc-editor.org/rfc/rfc9110.html#section-9.2.2), §9.2.2 warns against automatic retry of non-idempotent requests without a way to know the action was not applied.

This is a protocol decision and contract, not an implementation or production-security certification.
