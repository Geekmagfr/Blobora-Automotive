# Online simulator control channel v1

J2-02 decision for the two-device online demo: use short HTTPS/JSON polling for the Mode Autoradio snapshot and HTTPS/JSON POSTs for explicit Companion commands, all at the Portal origin and under the existing Portal session.

The Portal repository targets shared hosting and its Auto Cloud module already uses same-origin routes. A WebSocket provides full-duplex communication but requires a persistent channel and hosting support not established for Portal; SSE is server-to-client only and would still require POST commands. Current demo scale and UI do not require sub-second streaming. Polling keeps the protocol on the Portal's existing HTTPS/JSON path, with a bounded one-second update delay and no long-lived worker.

## Client roles and session

- The Portal-authenticated user creates a simulator session. The server binds it to that Portal account; the opaque `sessionId` is an identifier, not a bearer credential.
- Both the Companion controller and Mode Autoradio display must authenticate to the same Portal account. Every request checks the session owner and `cloud.acceder`; no anonymous control link or cross-account sharing is introduced here.
- The Companion sends only schema-defined simulator state updates or reset commands. The server never forwards them to Vehicle API, DataProvider, CAN, VAN, OBD, or hardware.
- Session expires after 15 minutes without activity and no later than four hours after creation.
- Commands use a UUID `commandId` and `baseRevision`. The server stores accepted command IDs for the session lifetime and returns the original result if a command is repeated. A stale base revision returns `409 CONFLICT`; the client fetches the latest snapshot before issuing a new command.
- Set operations and reset are explicit, bounded state changes. They are safe to deduplicate; clients must not invent or forward arbitrary commands.

## Request flow

1. The controller posts a versioned command to `/cloud/api/v1/simulator/sessions/{sessionId}/commands`, with the Portal CSRF token.
2. The Portal checks the current user, session owner, app permission, command schema, rate limits and base revision; it stores only synthetic state and increments the session revision.
3. The Mode Autoradio requests `/cloud/api/v1/simulator/sessions/{sessionId}/state?afterRevision={n}` every 1 second while visible. If unchanged, the server returns `204`; if changed, it returns a strict snapshot. Polling pauses when the page is hidden and stops on session expiry or authentication loss.
4. On network failure, the client retries reads with 1, 2, 4, then at most 8 seconds between attempts. For a command, it retries only with the same `commandId`; it never creates a new command ID for an uncertain replay.

HTTP error responses use the shared [error envelope v1](../../errors/v1/README.md). `ACCESS_DENIED` and missing/inaccessible private sessions use the same 404 response so session existence is not disclosed. Private responses use `Cache-Control: private, no-store`. Limit command bodies to 4 KiB and accept at most 10 commands per second per session; the UI coalesces rapid slider changes to at most 5 updates per second.

## Versioned messages

[command.schema.json](command.schema.json) restricts the controller to `setSpeed`, `setRpm`, `setDrive` and `reset`. [snapshot.schema.json](snapshot.schema.json) restricts the remote display to synthetic speed, RPM and fuel values with an explicit `SIMULATED` origin, plus the optional drive fields below. These are demo-only signals; extending them requires a versioned schema change and coordinated tests.

### Linked drive state (optional, 14/12/2026)

Added for Portal CLD-24 (Cloud 0.9.0), where the controller links speed, RPM and engaged gear from a vehicle pack's `powertrain.json`.

**Commands**
- `setDrive` sets the whole linked state atomically. Its `value` is an object with exactly:
  - `speedKph`: 0 to 400, the highest speedometer graduation a pack may declare;
  - `rpm`: 0 to 12,000, or `null` when unknown;
  - `gear`: `"R"`, `"N"` or an integer from 1 to 8;
  - `gearMode`: `auto` or `manual`;
  - optional `driveStatus`: `coupled`, `slipping`, `clutch`, `cutoff` or `neutral`.
- The controller computes this state. The server validates types, bounds and enumerations; it does not check physical consistency, because it does not know the pack.

**Snapshot**
- `state.gear`, `state.gearMode` and `state.driveStatus` are optional and use the same values.
- `state.rpm` may be `null`: unknown RPM is never shown as 0. This happens in reverse when the pack does not document the reverse ratio.
- `speedKph` and `rpm` bounds widen to 400 and 12,000 to carry `setDrive` values.
- `reset` clears the drive fields.

**Unchanged:** `setSpeed` (≤ 250) and `setRpm` (≤ 9,000) keep their bounds.

**Compatibility:** the change is additive. Every command and snapshot valid before it is still valid, and `protocolVersion` stays 1. A strict consumer validating against the earlier schema would reject the new optional fields. The only producer and consumer, the Portal Cloud module, was updated in the same change (Portal PR #185).

The reverse-gear rules simulated for the Peugeot 307 1.6 HDi, including engagement only at standstill because reverse is not synchronized, are documented in the [307 technical sheet](../../../docs/vehicles/peugeot-307-1-6-hdi-fiche-technique.md#marche-arrière).

A simulation session is not a vehicle association and does not authorize access to real vehicle data. The contract, examples and tests demonstrate a synthetic two-client exchange only; they do not implement Portal persistence, authentication, rate limiting, or a production service.

## Alternatives

- **WebSocket:** native bidirectional connection and low latency, but adds a continuously running server endpoint and hosting/proxy requirements. The current Portal stack is PHP/MySQL on shared hosting; this deployment has not established those requirements.
- **SSE + POST:** a server can stream state to the display while the controller posts commands, but still requires long-lived streaming responses and two mechanisms.
- **Short polling + POST (selected):** reuses Portal HTTPS routes and session security; simple to test and operate at demo scale. The expected maximum visible-state delay is one poll interval (1 s), excluding network and server processing.

## References

- [Portal deployment and stack](https://github.com/Geekmagfr/Blobora-Portal/blob/main/README.md) (PHP/MySQL, shared hosting).
- [RFC 6455 — WebSocket Protocol](https://datatracker.ietf.org/doc/html/rfc6455), bidirectional persistent connection and HTTP Upgrade.
- [MDN — Server-sent events](https://developer.mozilla.org/en-US/docs/Web/API/Server-sent_events/Using_server-sent_events), server-to-client only.
- [Portal security requirements](https://github.com/Geekmagfr/Blobora-Portal/blob/main/SECURITY.md), session, CSRF, server-side authorization.

