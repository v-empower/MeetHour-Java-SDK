# Changelog

All notable changes to this SDK are documented here. The project follows [Semantic Versioning](https://semver.org/).

## [1.1.0] - 2026-12-22

### Added
- `MeetHourClient` with a builder: `baseUrl`, `apiVersion`, `timeout` / `timeoutMillis`, `accessToken`,
  `refreshToken`, `clientId` / `clientSecret` and an injectable `HttpTransport`. All state is per instance.
- Android support (minSdk 24, Java or Kotlin apps, no desugaring needed). HTTP goes through a small `HttpTransport`
  interface with two implementations: `JdkHttpTransport` (`java.net.http`, Java 11+) and `UrlConnectionTransport`
  (`HttpURLConnection`, Java 8+ and Android). The client picks `java.net.http` when the class exists and
  `HttpURLConnection` otherwise; `builder().transport(...)` takes either, or your own. Multipart uploads and text
  (CSV) responses work on both. The legacy `ApiServices` uses the same transports.
- `@JvmOnly` marks the few members that need API 26 on Android (`timeout(Duration)`, `getTimeout()`,
  `MeetHourFile.of(Path)`); each has an API 24 alternative (`timeoutMillis`, `getTimeoutMillis`, `MeetHourFile.of(File)`).
- R8 / ProGuard rules shipped in the jar (`META-INF/proguard/meethour-java-sdk.pro`).
- The build checks library code against the Android API 24 signature (animal-sniffer), and the test suite runs on
  both transports.
- Every public v1.2 endpoint (114) as a method, grouped by module (`client.meetings().scheduleMeeting(...)`) and also
  flat on the client (`client.scheduleMeeting(...)`). Parameters as `Map`, `JsonObject`, JSON string, the 1.0.x request
  types or any POJO; responses as Gson `JsonObject`.
- Client-side check of required fields (`MeetHourValidationException`); unknown extra keys are passed through.
- `MeetHourApiException` (status, code, message, errors, raw body) for HTTP ≥ 400 and for `"success": false`;
  `MeetHourNetworkException` for transport failures.
- `login(...)` / `refreshToken(...)` store the returned tokens; one automatic refresh and retry on HTTP 401.
- `forgotPassword(...)`, posting to `POST /api/v1.2/forgotpassword`.
- `weeklyWeekDays` is always sent as an array; `ScheduleMeetingType.setWeeklyWeekDays` takes an `Integer` (sent as
  a one-item array) or a `List<Integer>`.
- Optional `presentation_mode`, `share_audio` and `share_video` (1/0) on `scheduleMeeting`, `editMeeting` and
  `editPersonalMeeting`. `ScheduleMeetingType` and `EditMeeting` gain nullable `Integer` setters for them, sent only
  when set. Left out on schedule means on; left out on edit keeps the saved value. Needs the matching portal
  release; older servers ignore them.
- Webinar registration (`viewRegistration`, `updateRegistration`, `uploadRegistrationMedia`), registrants
  (`viewRegistrant`, `deleteRegistrants`, `resendRegistrantEmail`, `importRegistrants`, `exportRegistrants`),
  payments (`listWebinarPayments`) and participants (`listParticipants`, `addParticipant`, `updateParticipant`,
  `removeParticipant`). `scheduleWebinar` takes `registration` and `notify`.
- File uploads: `MeetHourFile`, or a `Path`, `File`, `byte[]` or `InputStream`, in a file field sends the request
  as `multipart/form-data` (nested fields in bracket notation, booleans as 1/0, null as an empty value).
- Text responses: `exportRegistrants` returns the CSV body as a `String` (`client.callText(...)` for any text
  endpoint); API errors still throw `MeetHourApiException`.
- A `null` put in a `Map` parameter is sent as `null` (for example `"price": null` to make a webinar free).
- Webhook helpers: `Webhooks.verifySignature(rawBody, signature, secret)` (HMAC-SHA256 hex, constant time) and
  `Webhooks.parseEvent(rawBody)`.
- `spec/endpoints.json` (endpoint catalogue) and a test that fails if any catalogue endpoint has no method, or if a
  private endpoint is exposed. Private endpoints used only by Meet Hour's own apps and conference servers are left out.
- GitHub Actions test matrix on JDK 11, 17, 21, 25 (latest LTS) and 27 (latest), and a Maven Wrapper (Maven 3.9.16).
- JUnit 5 tests with a mock server, and an opt-in live smoke test driven by `MEETHOUR_*` environment variables.
- Maven publishing metadata (SCM, issue tracker, developers, distribution repository), source and javadoc jars.

### Changed
- Runs on Java 8+ and Android 7.0 (API 24)+; tested on JDK 11-27. Library code is compiled with `--release 8`; only
  `JdkHttpTransport` is compiled for Java 11 and loaded by name when `java.net.http` exists.
- `MeetHourFile.of(File)` reads the file with `FileInputStream` and guesses the content type from its name.
- Gson 2.15.0, org.json 20261213; tests on JUnit 5.14.5 (the last line that runs on Java 11) and MockWebServer 5.5.1.
- `.gitignore` now ignores `.DS_Store`, `.env` and IDE files (no `.DS_Store` files were tracked).

### Fixed
- `EditMeeting` now sends the API's field names. It used to send `durationHr`, `durationMin`, `isShowPortal`,
  `enablePreRegistration`, `endDateTime`, `meetingAgenda`, `meetingTopic`, `oldAttend`, `isRecurring`,
  `repeatInterval` and `recurringType`, which the API never accepted, so `ApiServices.editmeeting` could not work.
  It now sends `duration_hr`, `duration_min`, `is_show_portal`, `enable_pre_registration`, `end_date_time`,
  `meeting_agenda`, `meeting_topic`, `old_attend`, `is_recurring`, `repeat_interval` and `recurring_type`.
- `EditMeeting` had no way to set anything but `meeting_id`; it now has fluent setters and getters for every field.
- `ScheduleMeetingType` sends `end_date_time` instead of `endDateTime`.
- `EditMeeting` also sets and sends `weeklyWeekDays` (as a one-item array), `monthlyBy`, `monthlyByDay`,
  `montlyByWeekday` / `montlyByWeekdayIndex` (the edit API's spelling; the setters are `setMonthlyByWeekday` and
  `setMonthlyByWeekdayIndex`), `default_recording_storage` and `send_calendar_invite`.
- `ScheduleMeetingType` has chainable setters for every optional field (duration, recurrence, agenda, ...), and
  sends `meeting_agenda` and `instructions`.
- `CompletedMeetings` has chainable setters and a `(limit, page, showAll)` constructor, so completed meetings can be
  paged; `show_all` is sent as `1`/`0`.
- `new ArchiveMeetings(meetingId)` archives by the meeting's string `meeting_id`. `ArchiveMeetings(Integer id)` is
  deprecated and still sends the internal `id`, which the API also accepts.
- `ApiServices` no longer swallows network errors: a connection failure, a timeout (30 s to connect, 60 s for the
  response) or an interrupt throws `MeetHourNetworkException` instead of returning `null`, and an interrupt keeps the
  thread's interrupt flag. HTTP error responses are still returned as the API's JSON. One transport is shared, and
  `login` / `refreshtoken` no longer send an empty `Authorization: Bearer` header.
- The published POM lists Gson and org.json, so Maven and Gradle pull them in. The 1.0.0 jar was published without
  a POM, which failed at run time with `NoClassDefFoundError: com/google/gson/Gson`.
- README: no `<scope>test</scope>` on the dependency (the SDK is needed at run time), a Gradle snippet, the correct
  example path (`Web/Java/Core-Java`) and the pre-requisites, including the free trial.
- The live example `Test.java` (a `main` with no tests) is renamed `LiveApiExample.java`, so the test runner no longer
  picks it up.
- `getTimezones` and `getCountries` send the bearer token; the API answers 401 without a signed-in user.
- `login` and `refreshToken` throw `MeetHourApiException` when the response has no `access_token`. Wrong credentials
  come back as HTTP 200 with `{"error": "invalid_grant", ...}`, which used to be returned as if the login had worked.
  The exception keeps the status as received, takes its message from `error_description` / `message` / `error`, and
  uses the OAuth `error` as its code when there is no `code`.
- `addContactsToGroup` and `removeContactsFromGroup` send `contact_id` as a list; a single id is wrapped.

### Removed
- Visitors mode is no longer a meeting option. `enable_visitors_mode`, `visitors_toggle_mode` and
  `visitors_auto_promote` are gone from the `scheduleMeeting` and `editMeeting` catalogue entries and method docs.
  The API still accepts them, but ignores them. The 1.0.x request types never had them, so no public signature
  changes. Webinar `setup.visitors` and `allow_join_before_host` are unchanged.

### Deprecated
- `ApiServices` and its methods; each names its `MeetHourClient` replacement. They keep working as before.

## [1.0.0]

- First release: `ApiServices` with login, refresh token, contacts, meetings, JWT, recordings, time zones and user
  details.
