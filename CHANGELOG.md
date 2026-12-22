# Changelog

All notable changes to this SDK are documented here. The project follows [Semantic Versioning](https://semver.org/).

## [1.1.0] - 2026-12-22

### Added
- `MeetHourClient` with a builder: `baseUrl`, `apiVersion`, `timeout`, `accessToken`, `refreshToken`,
  `clientId` / `clientSecret` and an injectable `HttpClient`. All state is per instance.
- Every public v1.2 endpoint (111) as a method, grouped by module (`client.meetings().scheduleMeeting(...)`) and also
  flat on the client (`client.scheduleMeeting(...)`). Parameters as `Map`, `JsonObject`, JSON string, the 1.0.x request
  types or any POJO; responses as Gson `JsonObject`.
- Client-side check of required fields (`MeetHourValidationException`); unknown extra keys are passed through.
- `MeetHourApiException` (status, code, message, errors, raw body) for HTTP ≥ 400 and for `"success": false`;
  `MeetHourNetworkException` for transport failures.
- `login(...)` / `refreshToken(...)` store the returned tokens; one automatic refresh and retry on HTTP 401.
- `forgotPassword(...)`, posting to `POST /api/v1.2/forgotpassword`.
- Webhook helpers: `Webhooks.verifySignature(rawBody, signature, secret)` (HMAC-SHA256 hex, constant time) and
  `Webhooks.parseEvent(rawBody)`.
- `spec/endpoints.json` (endpoint catalogue) and a test that fails if any catalogue endpoint has no method.
- JUnit 5 tests with a mock server, and an opt-in live smoke test driven by `MEETHOUR_*` environment variables.
- Maven publishing metadata (SCM, issue tracker, developers, distribution repository), source and javadoc jars.

### Changed
- Requires Java 11 (the 1.0.x code already used `java.net.http`).
- Gson 2.14.0, org.json 20250517; tests on JUnit 5.
- `.gitignore` now ignores `.DS_Store`, `.env` and IDE files (no `.DS_Store` files were tracked).

### Deprecated
- `ApiServices` and its methods; each names its `MeetHourClient` replacement. They keep working as before.

## [1.0.0]

- First release: `ApiServices` with login, refresh token, contacts, meetings, JWT, recordings, time zones and user
  details.
