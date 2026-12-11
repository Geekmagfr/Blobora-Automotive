# Launcher–Cloud device pairing v1

J2-03 decision: use the OAuth 2.0 Device Authorization Grant (RFC 8628) for the read-only Android Launcher connection to Auto Cloud. The Launcher is a public native client; it has no client secret. A user signs in to Portal on a separate trusted browser/phone, reviews the device and explicitly approves one vehicle and the minimum read scope.

Portal currently exposes OIDC Authorization Code with PKCE S256 for registered applications, issues 10-minute access tokens, requires a client secret at token exchange, and does not issue refresh tokens. It does not expose the Device Authorization Grant or an authenticated Cloud resource API. Therefore this design requires Portal work before it can be implemented; no Portal capability is claimed by this repository change.

## Flow

1. Launcher requests device authorization from Portal using its public `client_id`, a device-generated `deviceId`, display label, and requested scope `vehicle.read`. No client secret, password, VIN, or real vehicle identifier is sent.
2. Portal returns a short-lived opaque `device_code`, an 8-character `user_code`, a fixed Portal verification URI and a polling interval. The Launcher displays the code and a QR/deep link to the fixed URI.
3. The user opens that URI in the Portal browser, authenticates with the existing Portal session, sees the device label and requested read-only scope, selects a vehicle to which they have an explicit Cloud role, and approves or denies.
4. The Launcher polls no more frequently than the returned interval. Portal returns standard pending/slow-down/denied/expired statuses. For J2-03, a successful authorization creates a device grant tied to one Portal account, one enrolled device, one vehicle and only the requested `vehicle.read` scope; it does not prove that the physical vehicle is installed in or connected to this Launcher. The separately approved `trip.gpx.upload` grant defined by J2-05 is a distinct grant and never inherits `vehicle.read`.
5. The Launcher receives a 10-minute access token scoped only to the approved grant and that one vehicle, plus a rotating refresh token. Store only the current refresh token in Android Keystore; keep access tokens in memory. Refresh-token reuse revokes the grant family. The grant remains revocable by the user in Portal and is revoked on account/role/vehicle-access changes.

The requested vehicle selection is an authorization association, not proof of a real vehicle. Real-vehicle association and ingestion remain blocked until the J7.1 proof and hardware validation.

## Security rules

- A client secret is never embedded in the APK. OAuth authorization uses Portal's trusted user agent; no credential entry in an embedded WebView.
- Device and user codes expire after 10 minutes; `device_code` is never shown to the user. Codes are one-time, rate-limited, and stored hashed where persisted.
- Use the exact Portal verification URI from trusted server configuration, never a request `Host` header.
- The J2-03 device-pairing v1 grant has audience `blobora-auto-cloud`, one vehicle and only `vehicle.read`. The separate J2-05 grant uses only `trip.gpx.upload` and does not inherit read access. `vehicle.write`, `obd.write`, `can.write`, trip export and member administration are excluded.
- Every Cloud API call verifies token validity/revocation, audience, device grant, selected vehicle and current Cloud role. A device ID or vehicle ID supplied by the client is never an authorization.
- Access tokens expire after 10 minutes. Refresh tokens rotate on every use, are bound to this grant and expire after 90 days of inactivity; reuse of a rotated token revokes the grant. These rules follow the Portal's existing short-lived access-token pattern and the public-client refresh-token requirement in RFC 9700.
- User-code approval is explicit and shows device label, requested scope and vehicle. Denial, revocation and account suspension stop subsequent requests.
- Errors use Shared error envelope v1; inaccessible or unassociated vehicles return the same external 404/ACCESS_DENIED response as missing private vehicles.

## Versioned response

[device-authorization-response.schema.json](device-authorization-response.schema.json) validates the synthetic response that gives the Launcher its short-lived codes and polling interval. The fixture uses synthetic values only. Device-token status values remain the RFC 8628 vocabulary. Real token issuance is not represented in a fixture and no token service is implemented here.

## Why this model

Authorization Code + PKCE is the native-app best practice when the user can complete sign-in in an external browser. Portal currently demands a client secret at token exchange, so it cannot yet serve a public Launcher client under that path. The Device Authorization Grant is designed for input-limited devices and lets the user approve the screen's request using their already authenticated phone/browser without embedding credentials or a secret. It still requires Portal to add and secure the grant endpoints, device registry, per-vehicle consent and refresh-token rotation.

## References

- [Portal API](https://github.com/Geekmagfr/Blobora-Portal/blob/main/API.md), current OIDC endpoints and token properties.
- [Portal SECURITY.md](https://github.com/Geekmagfr/Blobora-Portal/blob/main/SECURITY.md), sessions, permissions, revocation and CSRF.
- [RFC 8628 — OAuth 2.0 Device Authorization Grant](https://www.rfc-editor.org/rfc/rfc8628.html).
- [RFC 8252 — OAuth 2.0 for Native Apps](https://www.rfc-editor.org/rfc/rfc8252.html), external user agent and PKCE requirements.
- [RFC 9700 — OAuth 2.0 Security BCP](https://www.rfc-editor.org/rfc/rfc9700.html), public-client refresh-token rotation/replay detection.

This is a protocol decision and synthetic contract only; production identity, vehicle association, and on-device key storage remain unimplemented.
