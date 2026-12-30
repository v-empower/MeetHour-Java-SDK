# MeetHour-Java-SDK

![Meet Hour](https://raw.githubusercontent.com/v-empower/MeetHour-Java-SDK/master/logo.png)

[Meet Hour - 100% free video conference solution](https://meethour.io)
Meet Hour is 100% free video conference solution with End to End Encrypted and many other features such as lobby mode, Donor box & Click&Pledge Connect for fundraising, Video call recording, Youtube Live Stream etc.

# Features:
✅  Free Unlimited Time Group Video Conference
✅  up to 100 Participants Group Meeting
✅  Free Video Conference Recording
✅  YouTube Live Stream
✅  Raise funds via Click&Pledge Connect & DonorBox
✅  Virtual Background
✅  Live Pad
✅  Screensharing on Desktop & Mobile and many other features.

# Try out one free session -
    1. Website - https://meethour.io
    2. Android - https://bit.ly/2U239ll
    3. iOS - https://apple.co/3k8Rpbn

![Meet Hour Core Java example on this SDK](https://raw.githubusercontent.com/v-empower/MeetHour-Java-SDK/master/screenshot.png)

The [Core Java example](https://github.com/v-empower/MeetHour-Web-MobileSDKs/tree/master/Web/Java/Core-Java) built on
this SDK, run against sample data.

# MeetHour API Documentation

    API Documentation Link - https://docs.v-empower.com/docs/MeetHour-API/

## Pre-requisites

1. Go to meethour.io and sign up for the Developer plan or a higher plan. The free trial is 2 days without a card, or 5 days if you add a card.
2. Then go to the Developer menu and keep your client ID, client secret and API key ready for this SDK.
3. Java 8 or later, or Android 7.0 (API 24) or later.

## Meet Hour Java Examples

- Core Java (Servlets and JSP): https://github.com/v-empower/MeetHour-Web-MobileSDKs/tree/master/Web/Java/Core-Java
- Spring Boot: https://github.com/v-empower/MeetHour-Web-MobileSDKs/tree/master/Web/Java/SpringBoot

## Maven Repo

```
    https://repo.meethour.io/maven/releases/go/meethour/io/javasdk/meethour_sdk/
```

## Install

Runs on Java 8 or later and on Android 7.0 (API 24) or later. Tested on JDK 11, 17, 21, 25 (latest LTS) and 27
(latest). Library code is compiled with `--release 8` and checked against the Android API 24 signature; only the
optional `java.net.http` transport is compiled for Java 11. On Android, see [Android](#android).

```xml
<dependencies>
  <dependency>
    <groupId>go.meethour.io.javasdk</groupId>
    <artifactId>meethour_sdk</artifactId>
    <version>1.1.0</version>
  </dependency>
</dependencies>

<repositories>
  <repository>
    <id>meethour-repo</id>
    <url>https://repo.meethour.io/maven/releases/</url>
  </repository>
</repositories>
```

Until 1.1.0 is published to the Meet Hour repository, install it into your local Maven repository from the master
branch (Maven then finds it in `~/.m2`):

```bash
git clone -b master https://github.com/v-empower/MeetHour-Java-SDK.git
cd MeetHour-Java-SDK && ./mvnw -DskipTests install
```

Do not add `<scope>test</scope>`: the SDK is needed at run time. Maven pulls in Gson and org.json from the SDK's POM.

Gradle:

```groovy
repositories {
    mavenCentral()
    maven { url "https://repo.meethour.io/maven/releases/" }
}
dependencies {
    implementation "go.meethour.io.javasdk:meethour_sdk:1.1.0"
}
```

## Android

The SDK works in Android apps written in Java or Kotlin, minSdk 24 or higher. On Android it sends requests with
`HttpURLConnection` (Android has no `java.net.http`); it picks that automatically, so no setup is needed for it.

1. Add the dependency to `app/build.gradle`, with the Meet Hour repository in `settings.gradle`:

   ```groovy
   // settings.gradle
   dependencyResolutionManagement {
       repositories {
           maven { url = uri("https://repo.meethour.io/maven/releases/") }
           google()
           mavenCentral()
       }
   }

   // app/build.gradle
   dependencies {
       implementation 'go.meethour.io.javasdk:meethour_sdk:1.1.0'
   }
   ```

   Until 1.1.0 is published there, build it locally with `./mvnw install -DskipTests` and add `mavenLocal()` first in
   the `repositories` block above.

2. Allow network access in `AndroidManifest.xml`:

   ```xml
   <uses-permission android:name="android.permission.INTERNET" />
   ```

3. Call the API off the main thread (Android throws `NetworkOnMainThreadException` otherwise):

   ```java
   MeetHourClient client = MeetHourClient.builder()
           .accessToken(token)          // from your backend; never ship the client secret in an app
           .timeoutMillis(20_000)
           .build();

   executor.execute(() -> {
       Map<String, Object> params = new HashMap<>();
       params.put("limit", 10);
       JsonObject upcoming = client.meetings().upcomingMeetings(params);
       runOnUiThread(() -> show(upcoming));
   });
   ```

   In Kotlin, call it from `withContext(Dispatchers.IO) { ... }`.

**No desugaring needed.** The SDK uses no `java.time`, `java.nio.file` or other API that Android adds after API 24
on its Android path. A few JVM conveniences need API 26 and are marked `@JvmOnly`: `Builder.timeout(Duration)` and
`getTimeout()` (use `timeoutMillis(long)` / `getTimeoutMillis()`), and `MeetHourFile.of(Path)` (use
`MeetHourFile.of(File)`, a `byte[]` or an `InputStream`). Calling those on API 24-25 needs
[core library desugaring](https://developer.android.com/studio/write/java8-support#library-desugaring); on API 26+
they work as they are.

**R8 / ProGuard:** the jar carries its own rules (`META-INF/proguard/meethour-java-sdk.pro`), so release builds with
`minifyEnabled true` need nothing added.

**org.json:** the SDK still depends on `org.json:json` for 1.0.x code but does not use it itself. Android provides
its own `org.json`, so the Android Gradle plugin ignores that dependency with a warning; to silence it, exclude it:
`implementation('go.meethour.io.javasdk:meethour_sdk:1.1.0') { exclude group: 'org.json', module: 'json' }`.

**Secrets:** don't put your client secret or a Meet Hour password in an app. Log in on your own backend and pass the
access token to the app (`builder().accessToken(...)`).

## Quick start

```java
import java.util.Map;

import com.google.gson.JsonObject;

import go.meethour.io.javasdk.MeetHourClient;
import go.meethour.io.javasdk.exceptions.MeetHourApiException;

MeetHourClient client = MeetHourClient.builder()
        .clientId(System.getenv("MEETHOUR_CLIENT_ID"))
        .clientSecret(System.getenv("MEETHOUR_CLIENT_SECRET"))
        .build();

// Password grant: the access and refresh tokens are stored on the client.
client.login("you@example.com", "your-password");

JsonObject scheduled = client.meetings().scheduleMeeting(Map.of(
        "meeting_name", "Weekly sync",
        "passcode", "123456",
        "meeting_date", "30-12-2026",
        "meeting_time", "10:00",
        "meeting_meridiem", "AM",
        "duration_hr", 1,
        "duration_min", 0,
        "timezone", "Asia/Kolkata"));

String meetingId = scheduled.getAsJsonObject("data").get("meeting_id").getAsString();
JsonObject jwt = client.meetings().generateJwt(Map.of("meeting_id", meetingId));

try {
    client.meetings().viewMeeting(Map.of("meeting_id", "does-not-exist"));
} catch (MeetHourApiException e) {
    System.out.println(e.getStatus() + " " + e.getCode() + " " + e.getMessage() + " " + e.getErrors());
}
```

Every method is available on its module (`client.meetings().scheduleMeeting(...)`) and flat on the client
(`client.scheduleMeeting(...)`). Parameters can be:

- a `Map<String, ?>`,
- a Gson `JsonObject` or a JSON string,
- one of the 1.0.x request types (`ScheduleMeetingType`, `GenerateJwt`, ...),
- any object Gson can serialise.

Methods with no required fields also have a no-argument overload (`client.meetings().upcomingMeetings()`).
Required fields are checked before the request is sent (`MeetHourValidationException` names the missing ones);
any extra keys are sent as they are, so new server fields work without an SDK release. Responses are the decoded
JSON as a Gson `JsonObject` (a top-level array is wrapped as `{"data": [...]}`).

You can also call any catalogue endpoint by name: `client.call("scheduleMeeting", params)`.

### Full HD / Ultra HD video

`ScheduleMeetingType` and `EditMeeting` have `setVideoQuality(String)`: `"1080"` (Full HD), `"2160"` (Ultra HD / 4K), `"auto"`, or `""` to use the account's Config Settings. Leave it unset on edit to keep the saved value. Full HD / Ultra HD need the meeting owner's plan (Developer, Webinar, Enterprise or Enterprise Self Host) or exclusive access from Meet Hour; otherwise the API answers code `1151` (an unknown value answers `1152`).

```java
ScheduleMeetingType meeting = new ScheduleMeetingType("Product demo", "123456", "10:00", "AM",
        "15-01-2027", "America/New_York", 0, 0, null, null, null);
meeting.setVideoQuality("1080"); // Full HD
JSONObject response = new JSONObject(apiServices.schedulemeeting(meeting, access_token));
if (response.optInt("code") == 1151) {
    // The plan does not include Full HD / Ultra HD
}

// Start a join token in Ultra HD: a starting quality and ceiling, not a lock
// (720, 480, 360 or 240 still lock the meeting to that quality).
Map<String, Object> config = new HashMap<>();
config.put("customResolution", 2160);
GenerateJwt jwt = new GenerateJwt(meeting_id, null, null, config);
String jwtObject = apiServices.generatejwt(jwt, access_token);
```

In the meeting, Ultra HD is used only in one-to-one calls and Full HD for up to two videos at once; the quality steps down automatically on hot or slow devices, on cameras that cannot capture it and on slow connections. The mobile apps receive Full HD but never send it.

## Client options

| Builder method | Default | Purpose |
|---|---|---|
| `baseUrl(String)` | `https://api.meethour.io` | API host |
| `apiVersion(String)` | `v1.2` | Version segment of versioned paths (`/api/{apiVersion}/...`) |
| `timeout(Duration)` / `timeoutMillis(long)` | 30 s | Connect and request timeout (`timeoutMillis` on Android below API 26) |
| `accessToken(String)` | — | Token obtained earlier (skip `login`) |
| `refreshToken(String)` | — | Enables automatic refresh together with the client credentials |
| `clientId(String)` / `clientSecret(String)` | — | Used by `login`, `refreshToken` and `forgotPassword`, and for auto-refresh |
| `transport(HttpTransport)` | `java.net.http` if present, else `HttpURLConnection` | How requests are sent (see below) |

All state (base URL, version, tokens) lives on the instance: several clients can run side by side, and a client can be
shared between threads. `getAccessToken()`, `setAccessToken()`, `getRefreshToken()` and `setRefreshToken()` read and
replace the tokens.

**HTTP transport:** requests go through an `HttpTransport`. The default is `JdkHttpTransport`
(`java.net.http`) when the running Java has it and `UrlConnectionTransport` (`HttpURLConnection`) otherwise, which is
what Android gets. Pass `new JdkHttpTransport(myHttpClient)` to use your own `java.net.http.HttpClient` (proxy, TLS),
`new UrlConnectionTransport()` to force `HttpURLConnection` (override its `openConnection(URL)` to customise the
connection), or implement `HttpTransport` yourself to use another HTTP library such as OkHttp. The system property
`meethour.http.transport=urlconnection` (or `jdk`) forces the default choice.

**Auto-refresh:** when a call that needs a token gets HTTP 401 and the client has a refresh token, client id and
client secret, it refreshes the token once (`POST /oauth/token`, `grant_type=refresh_token`), stores the new tokens and
retries the call once. A second 401 is thrown.

## Errors

| Exception | When | Details |
|---|---|---|
| `MeetHourApiException` | HTTP status ≥ 400, or HTTP 200 with `"success": false` | `getStatus()`, `getCode()`, `getMessage()`, `getErrors()` (validation errors by field), `getBody()` (raw) |
| `MeetHourValidationException` | Required fields missing; nothing was sent | `getEndpoint()`, `getMissingFields()` |
| `MeetHourNetworkException` | Connection failure, timeout, interruption | `getCause()` |

All three extend `MeetHourException` (unchecked).

`login` and `refreshToken` throw `MeetHourApiException` whenever the response has no `access_token`. That includes
wrong credentials, which `oauth/token` answers with HTTP 200 and `{"error": "invalid_grant", ...}`. The exception
keeps the status as received. Its message comes from `error_description`, `message` or `error`, and `getCode()` is the
OAuth `error` (for example `invalid_grant`) when the body has no `code`.

## Webhooks

Meet Hour signs each webhook delivery with an `X-Signature` header: the hex HMAC-SHA256 of the raw request body,
keyed with your webhook signing secret. Verify the body exactly as received, before parsing it.

```java
import go.meethour.io.javasdk.webhooks.WebhookEvent;
import go.meethour.io.javasdk.webhooks.Webhooks;

String rawBody = ...; // the request body, unmodified
if (!Webhooks.verifySignature(rawBody, request.getHeader("X-Signature"), signingSecret)) {
    response.setStatus(401);
    return;
}
WebhookEvent event = Webhooks.parseEvent(rawBody);
switch (event.getEventType()) {
    case WebhookEvent.JOIN_MEETING:            // event.getData() has meeting_id, attendee, location, ...
    case WebhookEvent.EXIT_MEETING:
    case WebhookEvent.SAVE_MEETING_RECORDING:
    default:
}
```

The comparison is constant time. The server sends the signature as plain lowercase hex. `verifySignature` also
accepts it in upper case, with surrounding whitespace, or with a `sha256=` prefix; any of these verify the same
signature. `parseEvent` returns `event_type`, `event_id`, `timestamp` and `data`.

## Method reference

All 114 public v1.2 endpoints, generated from [`spec/endpoints.json`](spec/endpoints.json). A unit test fails if any of
them has no SDK method. Every method takes `Map<String, ?>` or `Object` and returns `JsonObject`.

Endpoints that only Meet Hour's own apps and conference servers use (registration, social login, phone and e-mail
verification, recording and live-stream settings lookups, moderator options, participant totals, the feature list) are
private and not part of this SDK.

For weekly recurring meetings, `weeklyWeekDays` is an array of weekdays (`List.of(1, 3)`). A single value is sent as a
one-item array, and `ScheduleMeetingType.setWeeklyWeekDays` takes either an `Integer` or a `List<Integer>`.

**Contact ids for groups.** `addContactsToGroup` and `removeContactsFromGroup` take `contact_id` as a list of contact
ids (`List.of(12, 15)`). A single id is sent as a one-item list.

**Time zones and countries** (`getTimezones`, `getCountries`) need a signed-in user: log in first, or pass an access
token.

**Webinar registration, registrants, payments and participants.** All take `room` or `meeting_id`.

- `viewRegistration` / `updateRegistration` read and change the registration settings: `mode`, `capacity`,
  `closes_at`, `fields`, `questions`, `landing`, `price` (amount in major units, or `null` for free) and `reminders`.
- `uploadRegistrationMedia` uploads a picture or video for the landing page and returns its `url`.
- Registrants: `viewRegistrant`, `deleteRegistrants`, `resendRegistrantEmail` and `importRegistrants`.
  `exportRegistrants` returns the CSV as a `String`.
- Payments: `listWebinarPayments`.
- Participants: `listParticipants`, `addParticipant` (`name` and `role` required), `updateParticipant` and
  `removeParticipant`.
- `scheduleWebinar` also takes `registration` and `notify` (default `false`).

File fields (`banner`, `file`) take a `MeetHourFile`, `Path`, `File`, `byte[]` or `InputStream`. With a file the
request is sent as `multipart/form-data`:

- Other fields go as form fields, with nested values in bracket notation (`questions[0][label]`).
- Booleans go as `1`/`0`, and `null` as an empty value.

Without a file the request is JSON as usual. A `null` you put in a `Map` is sent as `null`.

```java
client.webinars().updateRegistration(Map.of(
        "room", room,
        "mode", "page",
        "capacity", 200,
        "questions", List.of(Map.of("label", "Company", "type", "text", "required", true)),
        "price", Map.of("amount", 25, "currency", "usd"),
        "banner", Path.of("banner.png")));

String csv = client.webinars().exportRegistrants(Map.of("room", room));
client.webinars().addParticipant(Map.of("room", room, "name", "Pat Lee", "role", "panelist",
        "email", "pat@example.com"));
```

**Presentation mode, share audio, share video.** `scheduleMeeting`, `editMeeting` and `editPersonalMeeting` take
optional `presentation_mode`, `share_audio` and `share_video` (`1` on, `0` off). They are sent only when you set
them:

- Left out on schedule, the option is on.
- Left out on edit, the saved value is kept.

The server also accepts them as `meeting_settings` keys (`PRESENTATION_MODE`, `SHARE_AUDIO`, `SHARE_VIDEO`) or as
`options[]` entries; the first one sent wins. `ScheduleMeetingType` and `EditMeeting` have `setPresentationMode`,
`setShareAudio` and `setShareVideo` (`Integer`, `null` = not sent). `viewMeeting` and `personalRoom` return them in
`meeting.settings`, and `getAvailableFeatures` lists them. They need the Meet Hour portal release that added them;
an older server ignores them.

```java
client.meetings().scheduleMeeting(Map.of(
        "meeting_name", "Town hall", "passcode", "123456", "meeting_date", "30-12-2026",
        "meeting_time", "10:00", "meeting_meridiem", "AM", "duration_hr", 1, "duration_min", 0,
        "timezone", "UTC", "presentation_mode", 1, "share_audio", 1, "share_video", 0));
```

#### `auth()`

| Method | HTTP | Path | Required fields | Auth |
|---|---|---|---|---|
| `login` | POST | `/oauth/token` | `client_id`, `client_secret`, `username`, `password` | no |
| `refreshToken` | POST | `/oauth/token` | `client_id`, `client_secret`, `refresh_token` | no |
| `forgotPassword` | POST | `/api/v1.2/forgotpassword` | `client_id`, `client_secret`, `email` | no |

#### `meetings()`

| Method | HTTP | Path | Required fields | Auth |
|---|---|---|---|---|
| `generateJwt` | POST | `/api/v1.2/getjwt` | `meeting_id` | yes |
| `upcomingMeetings` | POST | `/api/v1.2/meeting/upcomingmeetings` | — | yes |
| `completedMeetings` | POST | `/api/v1.2/meeting/completedmeetings` | — | yes |
| `missedMeetings` | POST | `/api/v1.2/meeting/missedmeetings` | — | yes |
| `personalRoom` | POST | `/api/v1.2/meeting/personalroom` | — | yes |
| `deleteMeeting` | POST | `/api/v1.2/meeting/deletemeeting` | `meeting_id` | yes |
| `removeAttendee` | POST | `/api/v1.2/meeting/removeAttendeeMeeting` | `id` | yes |
| `scheduleMeeting` | POST | `/api/v1.2/meeting/schedulemeeting` | `duration_hr`, `duration_min`, `meeting_date`, `meeting_meridiem`, `meeting_name`, `meeting_time`, `passcode`, `timezone` | yes |
| `editMeeting` | POST | `/api/v1.2/meeting/editmeeting` | `duration_hr`, `duration_min`, `meeting_date`, `meeting_id`, `meeting_meridiem`, `meeting_time`, `timezone` | yes |
| `viewMeeting` | POST | `/api/v1.2/meeting/viewmeeting` | `meeting_id` | yes |
| `archiveMeeting` | POST | `/api/v1.2/meeting/archivemeeting` | `id` or `meeting_id` | yes |
| `archivedMeetings` | POST | `/api/v1.2/meeting/archivmeetinglist` | — | yes |
| `editPersonalMeeting` | POST | `/api/v1.2/meeting/editpersonal_meeting` | `id`, `meeting_description`, `meeting_id`, `meeting_name`, `meeting_password` | yes |
| `cancelMeeting` | POST | `/api/v1.2/meeting/cancelmeeting` | `meeting_id` | yes |
| `updateOccurrence` | POST | `/api/v1.2/meeting/update-occurrence` | `meeting_date`, `meeting_id`, `meeting_meridiem`, `meeting_time`, `occurrence_id`, `timezone` | yes |
| `deleteOccurrence` | POST | `/api/v1.2/meeting/delete-meeting-occurrence` | — | yes |
| `changeMeetingSubscription` | POST | `/api/v1.2/meeting/changeSubscription` | `meeting_id`, `subscription_id` | yes |
| `addParticipants` | POST | `/api/v1.2/meeting/add-participants-to-meeting` | `meeting_id`, `participants` | yes |

#### `account()`

| Method | HTTP | Path | Required fields | Auth |
|---|---|---|---|---|
| `getUserDetailsFromToken` | GET | `/api/v1.2/userdetails` | — | yes |
| `getDashboard` | POST | `/api/v1.2/customer/dashboard` | — | yes |
| `changePassword` | POST | `/api/v1.2/customer/changepassword` | `connewpwd`, `cpwd`, `newpwd` | yes |
| `editProfile` | POST | `/api/v1.2/customer/editprofile` | `email`, `mobile`, `name` | yes |
| `getUserDetails` | POST | `/api/v1.2/customer/user_details` | — | yes |
| `setThemeMode` | POST | `/api/v1.2/customer/theme_mode` | `theme_mode` | yes |
| `getParallelMeetings` | POST | `/api/v1.2/customer/parallelmeeting` | — | yes |
| `getCurrentSubscriptionFeatures` | POST | `/api/v1.2/customer/currentSubscriptionFeatures` | — | yes |
| `convertToFreeAccount` | POST | `/api/v1.2/customer/convert_to_free_account` | — | yes |
| `getAvailableFeatures` | POST | `/api/v1.2/customer/available_features` | — | yes |
| `deleteAccount` | POST | `/api/v1.2/customer/delete_account` | `email` | yes |
| `saveLanguagePreference` | POST | `/api/v1.2/customer/save_language_preference` | `language` | yes |
| `getLanguages` | POST | `/api/v1.2/customer/getLanguages` | — | yes |
| `saveVoiceClonePreference` | POST | `/api/v1.2/customer/saveVoiceClonepreference` | `voiceClone` | yes |

#### `utility()`

| Method | HTTP | Path | Required fields | Auth |
|---|---|---|---|---|
| `getCountries` | POST | `/api/v1.2/getCountrylist` | — | yes |
| `getTimezones` | POST | `/api/v1.2/getTimezone` | — | yes |

#### `contacts()`

| Method | HTTP | Path | Required fields | Auth |
|---|---|---|---|---|
| `addContact` | POST | `/api/v1.2/customer/addcontact` | `email`, `firstname` | yes |
| `editContact` | POST | `/api/v1.2/customer/editcontact` | `contact_id`, `email`, `firstname` | yes |
| `deleteContact` | POST | `/api/v1.2/customer/deletecontact` | `contact_id` | yes |
| `addGroup` | POST | `/api/v1.2/customer/addgroup` | `name` | yes |
| `editGroup` | POST | `/api/v1.2/customer/editgroup` | `group_id`, `name` | yes |
| `deleteGroup` | POST | `/api/v1.2/customer/deletegroup` | `group_id` | yes |
| `listGroups` | POST | `/api/v1.2/customer/groups` | — | yes |
| `listContacts` | POST | `/api/v1.2/customer/contacts` | — | yes |
| `addContactToGroup` | POST | `/api/v1.2/customer/addcontacttogroup` | `contact_id`, `group_id` | yes |
| `listGroupContacts` | POST | `/api/v1.2/customer/groupcontacts` | `group_id` | yes |
| `searchContacts` | POST | `/api/v1.2/meeting/getContactSearch` | `search_string` | yes |
| `addContactsToGroup` | POST | `/api/v1.2/customer/addmultiplecontactstogroup` | `contact_id`, `group_id` | yes |
| `removeContactsFromGroup` | POST | `/api/v1.2/customer/removemultiplecontactsfromgroup` | `contact_id`, `group_id` | yes |
| `importGroupContacts` | POST | `/api/v1.2/customer/importgroupcontacts` | `group_id` | yes |
| `copyContacts` | POST | `/api/v1.2/customer/copymultiplecontacts` | — | yes |
| `moveContacts` | POST | `/api/v1.2/customer/movemultiplecontacts` | — | yes |
| `assignContacts` | POST | `/api/v1.2/customer/assign_contacts` | — | yes |

#### `hosts()`

| Method | HTTP | Path | Required fields | Auth |
|---|---|---|---|---|
| `addHost` | POST | `/api/v1.2/customer/addhost` | `subscription_id`, `usercontact_id` | yes |
| `editHost` | POST | `/api/v1.2/customer/edithost` | `host_id`, `usercontact_id` | yes |
| `deleteHost` | POST | `/api/v1.2/customer/deletehost` | `host_id` | yes |
| `listHosts` | POST | `/api/v1.2/customer/hosts` | — | yes |
| `listHostPermissions` | POST | `/api/v1.2/customer/hostpermissions` | — | yes |
| `saveHostPermissions` | POST | `/api/v1.2/customer/savehostpermissions` | `host_id` | yes |
| `getHostPermissions` | POST | `/api/v1.2/customer/gethostpermissions` | `host_id` | yes |

#### `subscriptions()`

| Method | HTTP | Path | Required fields | Auth |
|---|---|---|---|---|
| `mySubscription` | POST | `/api/v1.2/subscription/mysubscription` | — | yes |
| `cancelSubscription` | POST | `/api/v1.2/subscription/cancelSubscription` | — | yes |
| `resumeSubscription` | POST | `/api/v1.2/subscription/resumeSubscription` | — | yes |
| `refundPreview` | POST | `/api/v1.2/subscription/refundPreview` | — | yes |
| `pauseSubscription` | POST | `/api/v1.2/subscription/pauseSubscription` | `months` | yes |
| `cancelScheduledChange` | POST | `/api/v1.2/subscription/cancelScheduledChange` | — | yes |
| `updateLicenceQuantity` | POST | `/api/v1.2/subscription/updateLicenceQty` | — | yes |
| `updateSubscription` | POST | `/api/v1.2/subscription/updateSubscription` | — | yes |
| `listUserSubscriptions` | POST | `/api/v1.2/customer/list_user_subcriptions` | — | yes |
| `switchSubscription` | POST | `/api/v1.2/customer/switch-subscription` | `subscription_id` | yes |
| `defaultSubscriptionMeetingInvitation` | POST | `/api/v1.2/customer/default-subscription-meeting-invitation` | `subscription_id` | yes |

#### `notifications()`

| Method | HTTP | Path | Required fields | Auth |
|---|---|---|---|---|
| `saveNotificationSettings` | POST | `/api/v1.2/customer/notifications` | `email_notification`, `participant_notify_email`, `push_notification`, `sms_notification` | yes |
| `notificationCentre` | POST | `/api/v1.2/customer/notification_centre` | — | yes |
| `markNotificationsRead` | POST | `/api/v1.2/customer/notification_centre/read` | `ids` | yes |
| `registerDevice` | POST | `/api/v1.2/customer/notification_centre/device` | `token` | yes |

#### `storage()`

| Method | HTTP | Path | Required fields | Auth |
|---|---|---|---|---|
| `saveLiveStreamSettings` | POST | `/api/v1.2/customer/savelivestreamsettings` | — | yes |
| `saveDefaultLiveStreamSettings` | POST | `/api/v1.2/customer/default_livestream_settings` | — | yes |
| `saveDropboxToken` | POST | `/api/v1.2/customer/savedropboxtoken` | `dropbox_token`, `expires`, `meeting_id`, `refresh_token` | yes |
| `saveOneDriveToken` | POST | `/api/v1.2/customer/saveonedrivetoken` | `expires_in`, `meeting_id`, `onedrive_token`, `refresh_token` | yes |
| `saveDefaultStorage` | POST | `/api/v1.2/customer/save_default_storage` | `default_recording_storage` | yes |
| `oneDriveAuth` | POST | `/api/v1.2/customer/onedriveauth` | `code`, `code_verifier`, `grant_type`, `redirect_uri`, `refresh_token` | yes |
| `logoutCloudProviders` | POST | `/api/v1.2/customer/logoutCloudProviders` | `provider` | yes |

#### `recordings()`

| Method | HTTP | Path | Required fields | Auth |
|---|---|---|---|---|
| `listRecordings` | POST | `/api/v1.2/customer/videorecordinglist` | — | yes |
| `deleteRecording` | POST | `/api/v1.2/customer/deleterecording` | `recording_id` | yes |
| `getRecording` | POST | `/api/v1.2/customer/getsinglerecording` | `recording_id` | yes |
| `listTranscriptions` | POST | `/api/v1.2/customer/transcriptionslist` | — | yes |
| `viewTranscription` | POST | `/api/v1.2/customer/viewtranscription` | `transcription_id` | yes |
| `getTranscriptionQuota` | POST | `/api/v1.2/customer/transcriptionquota` | — | yes |

#### `analytics()`

| Method | HTTP | Path | Required fields | Auth |
|---|---|---|---|---|
| `listAnalytics` | POST | `/api/v1.2/customer/analytics` | — | yes |
| `usageAnalytics` | POST | `/api/v1.2/customer/usage_analytics` | — | yes |
| `meetingAnalytics` | POST | `/api/v1.2/customer/meeting_analytics` | `meeting_id` | yes |
| `meetingFeedback` | POST | `/api/v1.2/customer/meeting_feedback` | — | yes |
| `meetingAnalyticsV13` | POST | `/api/v1.3/customer/meeting_analytics` | `meeting_id` | yes |

#### `webinars()`

| Method | HTTP | Path | Required fields | Auth |
|---|---|---|---|---|
| `scheduleWebinar` | POST | `/api/v1.2/webinar/schedule` | `startAt`, `endAt` | yes |
| `viewWebinar` | POST | `/api/v1.2/webinar/view` | `room` | yes |
| `listWebinars` | POST | `/api/v1.2/webinar/list` | — | yes |
| `deleteWebinar` | POST | `/api/v1.2/webinar/delete` | `room` | yes |
| `webinarToken` | POST | `/api/v1.2/webinar/token` | `room` | yes |
| `createRegistrant` | POST | `/api/v1.2/webinar/registrants/create` | `room`, `email`, `first_name` | yes |
| `listRegistrants` | POST | `/api/v1.2/webinar/registrants/list` | `room` | yes |
| `viewRegistration` | POST | `/api/v1.2/webinar/registration/view` | — | yes |
| `updateRegistration` (file: `banner`) | POST | `/api/v1.2/webinar/registration/update` | — | yes |
| `uploadRegistrationMedia` (file: `file`) | POST | `/api/v1.2/webinar/registration/media` | `kind`, `file` | yes |
| `viewRegistrant` | POST | `/api/v1.2/webinar/registrants/view` | — | yes |
| `deleteRegistrants` | POST | `/api/v1.2/webinar/registrants/delete` | — | yes |
| `resendRegistrantEmail` | POST | `/api/v1.2/webinar/registrants/resend` | — | yes |
| `importRegistrants` | POST | `/api/v1.2/webinar/registrants/import` | — | yes |
| `exportRegistrants` → `String` (CSV) | POST | `/api/v1.2/webinar/registrants/export` | — | yes |
| `listWebinarPayments` | POST | `/api/v1.2/webinar/payments/list` | — | yes |
| `listParticipants` | POST | `/api/v1.2/webinar/participants/list` | — | yes |
| `addParticipant` | POST | `/api/v1.2/webinar/participants/add` | `name`, `role` | yes |
| `updateParticipant` | POST | `/api/v1.2/webinar/participants/update` | — | yes |
| `removeParticipant` | POST | `/api/v1.2/webinar/participants/remove` | — | yes |

## Upgrading from 1.0.x

`ApiServices` and the request types in `go.meethour.io.javasdk.types` still work, and are now deprecated. They keep
their old behaviour (a static base URL and `String` responses, also for HTTP errors). On a network error, a timeout
(30 s to connect, 60 s for the response) or an interrupt they now throw `MeetHourNetworkException` instead of
returning `null`. The request types can be passed straight to the new methods. `EditMeeting`,
`CompletedMeetings` and `ScheduleMeetingType` have a chainable setter for each optional field, and
`new ArchiveMeetings(meetingId)` archives by the meeting's `meeting_id`.

| 1.0.x (`ApiServices`) | 1.1.0 (`MeetHourClient`) |
|---|---|
| `login(LoginType)` | `auth().login(...)` or `login(username, password)` |
| `refreshtoken(RefreshToken)` | `auth().refreshToken(...)` or `refreshToken()` |
| `addcontact(AddContactType, token)` | `contacts().addContact(...)` |
| `contacts(ContactsType, token)` | `contacts().listContacts(...)` |
| `editcontact(EditContactType, token)` | `contacts().editContact(...)` |
| `schedulemeeting(ScheduleMeetingType, token)` | `meetings().scheduleMeeting(...)` |
| `editmeeting(EditMeeting, token)` | `meetings().editMeeting(...)` |
| `generatejwt(GenerateJwt, token)` | `meetings().generateJwt(...)` |
| `upcomingmeeting(UpcomingMeetings, token)` | `meetings().upcomingMeetings(...)` |
| `completedmeeting(CompletedMeetings, token)` | `meetings().completedMeetings(...)` |
| `missedmeeting(MissedMeetings, token)` | `meetings().missedMeetings(...)` |
| `archivemeetings(ArchiveMeetings, token)` | `meetings().archiveMeeting(...)` |
| `viewmeeting(ViewMeeting, token)` | `meetings().viewMeeting(...)` |
| `recordingList(RecordingsList, token)` | `recordings().listRecordings(...)` |
| `timeZone(TimeZone, token)` | `utility().getTimezones(...)` |
| `userdetails(UserDetails, token)` | `account().getUserDetails(...)` |

```java
// 1.0.x
String json = new ApiServices().schedulemeeting(meeting, accessToken);
// 1.1.0
JsonObject res = MeetHourClient.builder().accessToken(accessToken).build().meetings().scheduleMeeting(meeting);
```

### Legacy `ApiServices` example (deprecated)

Kept for reference; new code should use `MeetHourClient` as above.

Provide your credentials in the constructor of Login object and hit the login api to get your access token. Which will further be used for making rest of the api calls.
```
<%@ page import="go.meethour.io.javasdk.services.ApiServices"%>
<%@ page import="go.meethour.io.javasdk.types.LoginType"%>
<%@ page import="go.meethour.io.javasdk.types.GenerateJwt" %>
<%@ page import="go.meethour.io.javasdk.types.ViewMeeting" %>
<%@ page import="go.meethour.io.javasdk.types.ScheduleMeetingType" %>
<%@ page import="org.json.JSONObject" %>
<%
 String  CONFERENCE_URL = "meethour.io";
 String GRANT_TYPE = "password";
 String GRANT_REFRESH_TYPE = "refresh_token";
 String BASE_URL = "https://api.meethour.io";
 String API_VERSION = "v1.2";
 String API_RELEASE = "v2.4.6";

 String CLIENT_ID = "";
 String CLIENT_SECRET = "";
 String API_KEY = "";
 String EMAIL = "";
 String PASSWORD = "";
 ApiServices apiServices = new ApiServices();

 LoginType loginDetails = new LoginType(CLIENT_ID,CLIENT_SECRET, GRANT_TYPE,EMAIL, PASSWORD);
 String loginresponse = apiServices.login(loginDetails);

 JSONObject responsesObject = new JSONObject(loginresponse);
 String access_token = responsesObject.getString("access_token");

 String meeting_name = "API Calls";
 String passcode = "123456789";
 String timezone = "Asia/Kolkata";
 String meeting_date = "23-06-2030";
 String meeting_time = "10:00";
 String meeting_meridiem = "PM";
 int send_calendar_invite = 1;
 int is_show_portal = 1;
 String options=null;
 String attend=null;
 String hostusers=null;

ScheduleMeetingType meeting = new ScheduleMeetingType(meeting_name, passcode, meeting_time, meeting_meridiem,meeting_date, timezone, 1, 1,  null,null,null);
String scheduleObject = apiServices.schedulemeeting(meeting, access_token);
JSONObject scheduleresponses = new JSONObject(scheduleObject);

JSONObject data = scheduleresponses.getJSONObject("data");

String meeting_id = data.getString("meeting_id");

String pCode = data.getString("pcode");



ViewMeeting view = new ViewMeeting(meeting_id);
String viewObject = apiServices.viewmeeting(view, access_token);
String viewmeetingResponse=viewObject;

GenerateJwt jwt = new GenerateJwt(meeting_id);
String jwtObject = apiServices.generatejwt(jwt, access_token);
JSONObject jwtresponses = new JSONObject(jwtObject);
String JwtToken = jwtresponses.getString("jwt");


%>


<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <style>
            html, body {
                height: 100%;
                margin: 0;
                padding: 0;
                overflow: hidden;
            }
            #conference-parent {
                height: 100%;
            }
        </style>
    </head>
<body>
    <script type="text/javascript" src="https://api.meethour.io/libs/<%= API_RELEASE %>/external_api.min.js?apiKey=<%= API_KEY %>"></script>
    <div class="relative" id="conference-parent"></div>
    <script type="text/javascript">
        try {
            const conferencePanel = document.createElement("div");
            conferencePanel.setAttribute("id", "conference");
            conferencePanel.setAttribute("style", "height: 100%;");
            const meetingPanel = document.querySelector("#conference-parent");
            meetingPanel.appendChild(conferencePanel);
            var domain = "<%= CONFERENCE_URL %>";
            var options = {
                roomName: "<%= meeting_id %>",
                parentNode: document.querySelector("#conference"),
                jwt: "<%= JwtToken %>",
                apiKey: "<%= API_KEY %>",
                pcode: "<%= pCode %>",
                interfaceConfigOverwrite: {
                    applyMeetingSettings: true,
                    disablePrejoinHeader: true,
                    disablePrejoinFooter: true,
                    SHOW_MEET_HOUR_WATERMARK: false,
                    ENABLE_DESKTOP_DEEPLINK: false,
                    HIDE_DEEP_LINKING_LOGO: true,
                    MOBILE_APP_PROMO: false,
                    ENABLE_MOBILE_BROWSER: true,
                },
            };
            var api = new MeetHourExternalAPI(domain, options);
        } catch (error) {
            console.log(error);
        }
    </script>
</body>
</html>

```
### Join Meeting via Javascript SDK

```
        <script src="https://api.meethour.io/libs/v2.4.6/external_api.min.js?apiKey=f6282h82729080282928298"></script>
```

### `api = new MeetHourExternalAPI(domain, options)`

Config & User Interface Settings Parameters - Parameters - https://docs.v-empower.com/docs/MeetHour-API/281f2d9a6c539-generate-jwt

The next step for embedding Meet Hour is to create the Meet Hour API object.
Its constructor gets a number of options:

- **domain**: domain used to build the conference URL, 'meethour.io' for
  example.
- **options**: object with properties - the optional arguments:
  - **roomName**: (required) name of the room to join.
  - **apiKey**: (required). You will get API key from your Developer Page - https://portal.meethour.io/customer/developers. Make sure you are on our Developer or higher plan. - https://meethour.io/#pricing
  - **jwt**: (required - If you to start meeting or join or moderator) - https://docs.v-empower.com/docs/MeetHour-API/b3A6MzcwODk5MTQ-generate-jwt
  - **pcode**: (optional) Pass encrypted Meeting Password dynamically. Get this from API.
  - **width**: (optional) width for the iframe which will be created. If a number is specified it's treated as pixel units. If a string is specified the format is number followed by 'px', 'em', 'pt' or '%'.
  - **height**: (optional) height for the iframe which will be created. If a number is specified it's treated as pixel units. If a string is specified the format is number followed by 'px', 'em', 'pt' or '%'.
  - **parentNode**: (optional) HTML DOM Element where the iframe will be added as a child.
  - **noSSL**: (optional, defaults to true) Boolean indicating if the server should be contacted using HTTP or HTTPS.
  - **onload**: (optional) handler for the iframe onload event.
  - **invitees**: (optional) Array of objects containing information about new participants that will be invited in the call.
  - **devices**: (optional) A map containing information about the initial devices that will be used in the call.
  - **userInfo**: (optional) JS object containing information about the participant opening the meeting, such as `email`.

```Javascript Standard Example for Conference
<script src='https://api.meethour.io/libs/v2.4.5/external_api.min.js?apiKey=<APIKEY>'></script>
<div id="conference" style="height: 100%;"></div>
 <script>
        var domain = "meethour.io";
        var options = {
            roomName: "TestRoom", //Change to your Meeting ID
            parentNode: document.querySelector("#conference"),
            jwt: "",
            apiKey: "",
            pcode: "5b40602cfea7708895781a8cad71be5b",
            configOverwrite: {
                prejoinPageEnabled: true, // make this false to skip the prejoin page
                disableInviteFunctions: true,
            },
            interfaceConfigOverwrite: {
                applyMeetingSettings: true, // This is managed from this page - https://portal.meethour.io/customer/ui_settings
                disablePrejoinHeader: true,
                disablePrejoinFooter: true,
                SHOW_MEET_HOUR_WATERMARK: false,
                ENABLE_DESKTOP_DEEPLINK: false,
                HIDE_DEEP_LINKING_LOGO: true,
                MOBILE_APP_PROMO: false,
                ENABLE_MOBILE_BROWSER: true
            },

        };
        // Initialization of MeetHour External API
        var api = new MeetHourExternalAPI(domain, options);

 </script>
```

Example:

```javascript
const domain = "meethour.io";
const options = {
  roomName: "MeetHourExternalAPI",
  width: 700,
  height: 700,
  parentNode: document.querySelector("#meet"),
};
const api = new MeetHourExternalAPI(domain, options);
```

You can set the initial media devices for the call:

```javascript
const domain = 'meethour.io';
const options = {
    ...
    devices: {
        audioInput: '<deviceLabel>',
        audioOutput: '<deviceLabel>',
        videoInput: '<deviceLabel>'
    },
    ...
};
const api = new MeetHourExternalAPI(domain, options);
```

You can overwrite options set in [config.js] and [interface_config.js].
For example, to enable the filmstrip-only interface mode, you can use:

```javascript
const options = {
    ...
    interfaceConfigOverwrite: { filmStripOnly: true },
    ...
};
const api = new MeetHourExternalAPI(domain, options);
```

You can also pass a jwt token to Meet Hour:

```javascript
const options = {
   ...
   jwt: '<jwt_token>',
   noSsl: false,
   ...
};
const api = new MeetHourExternalAPI(domain, options);
```

You can set the userInfo(email, display name) for the call:

```javascript
var domain = "meethour.io";
var options = {
    ...
    userInfo: {
        email: 'email@meethourexamplemail.com',
        displayName: 'John Doe'
    }
}
var api = new MeetHourExternalAPI(domain, options);
```

### Controlling the embedded Meet Hour Conference

Device management `MeetHourExternalAPI` methods:

- **getAvailableDevices** - Retrieve a list of available devices.

```javascript
api.getAvailableDevices().then(devices => {
    devices = {
        audioInput: [{
            deviceId: 'ID'
            groupId: 'grpID'
            kind: 'audioinput'
            label: 'label'
        },....],
        audioOutput: [{
            deviceId: 'ID'
            groupId: 'grpID'
            kind: 'audioOutput'
            label: 'label'
        },....],
        videoInput: [{
            deviceId: 'ID'
            groupId: 'grpID'
            kind: 'videoInput'
            label: 'label'
        },....]
    }
    ...
});
```

- **getCurrentDevices** - Retrieve a list with the devices that are currently selected.

```javascript
api.getCurrentDevices().then(devices => {
    devices = {
        audioInput: {
            deviceId: 'ID'
            groupId: 'grpID'
            kind: 'videoInput'
            label: 'label'
        },
        audioOutput: {
            deviceId: 'ID'
            groupId: 'grpID'
            kind: 'videoInput'
            label: 'label'
        },
        videoInput: {
            deviceId: 'ID'
            groupId: 'grpID'
            kind: 'videoInput'
            label: 'label'
        }
    }
    ...
});
```

- **isDeviceChangeAvailable** - Resolves with true if the device change is available and with false if not.

```javascript
// The accepted deviceType values are - 'output', 'input' or undefined.
api.isDeviceChangeAvailable(deviceType).then(isDeviceChangeAvailable => {
    ...
});
```

- **isDeviceListAvailable** - Resolves with true if the device list is available and with false if not.

```javascript
api.isDeviceListAvailable().then(isDeviceListAvailable => {
    ...
});
```

- **isMultipleAudioInputSupported** - Resolves with true if multiple audio input is supported and with false if not.

```javascript
api.isMultipleAudioInputSupported().then(isMultipleAudioInputSupported => {
    ...
});
```

- **setAudioInputDevice** - Sets the audio input device to the one with the label or id that is passed.

```javascript
api.setAudioInputDevice(deviceLabel, deviceId);
```

- **setAudioOutputDevice** - Sets the audio output device to the one with the label or id that is passed.

```javascript
api.setAudioOutputDevice(deviceLabel, deviceId);
```

- **setVideoInputDevice** - Sets the video input device to the one with the label or id that is passed.

```javascript
api.setVideoInputDevice(deviceLabel, deviceId);
```

You can control the embedded Meet Hour conference using the `MeetHourExternalAPI` object by using `executeCommand`:

```javascript
api.executeCommand(command, ...arguments);
```

The `command` parameter is String object with the name of the command. The following commands are currently supported:

- **displayName** - Sets the display name of the local participant. This command requires one argument - the new display name to be set.

```javascript
api.executeCommand("displayName", "New Nickname");
```

- **password** - Sets the password for the room. This command requires one argument - the password name to be set.

```javascript
api.executeCommand("password", "The Password");
```

- **sendTones** - Play touch tones.

```javascript
api.executeCommand("sendTones", {
  tones: string, // The dial pad touch tones to play. For example, '12345#'.
  duration: number, // Optional. The number of milliseconds each tone should play. The default is 200.
  pause: number, // Optional. The number of milliseconds between each tone. The default is 200.
});
```

- **subject** - Sets the subject of the conference. This command requires one argument - the new subject to be set.

```javascript
api.executeCommand("subject", "New Conference Subject");
```

- **toggleAudio** - Mutes / unmutes the audio for the local participant. No arguments are required.

```javascript
api.executeCommand("toggleAudio");
```

- **toggleVideo** - Mutes / unmutes the video for the local participant. No arguments are required.

```javascript
api.executeCommand("toggleVideo");
```

- **toggleFilmStrip** - Hides / shows the filmstrip. No arguments are required.

```javascript
api.executeCommand("toggleFilmStrip");
```

- **toggleChat** - Hides / shows the chat. No arguments are required.

```javascript
api.executeCommand("toggleChat");
```

- **toggleShareScreen** - Starts / stops screen sharing. No arguments are required.

```javascript
api.executeCommand("toggleShareScreen");
```

- **toggleTileView** - Enter / exit tile view layout mode. No arguments are required.

```javascript
api.executeCommand("toggleTileView");
```

- **hangup** - Hangups the call. No arguments are required.

```javascript
api.executeCommand("hangup");
```

- **email** - Changes the local email address. This command requires one argument - the new email address to be set.

```javascript
api.executeCommand("email", "example@example.com");
```

- **avatarUrl** - Changes the local avatar URL. This command requires one argument - the new avatar URL to be set.

```javascript
api.executeCommand(
  "avatarUrl",
  "https://avatars0.githubusercontent.com/u/3671647",
);
```

- **sendEndpointTextMessage** - Sends a text message to another participant through the datachannels.

```javascript
api.executeCommand("receiverParticipantId", "text");
```

- **setVideoQuality** - Sets the send and receive video resolution. This command requires one argument - the resolution height to be set.

```javascript
api.executeCommand("setVideoQuality", 720);
```

You can also execute multiple commands using the `executeCommands` method:

```javascript
api.executeCommands(commands);
```

The `commands` parameter is an object with the names of the commands as keys and the arguments for the commands as values:

```javascript
api.executeCommands({
  displayName: ["nickname"],
  toggleAudio: [],
});
```

You can add event listeners to the embedded Meet Hour using the `addEventListener` method.
**NOTE: This method still exists but it is deprecated. MeetHourExternalAPI class extends [EventEmitter]. Use [EventEmitter] methods (`addListener` or `on`).**

```javascript
api.addEventListener(event, listener);
```

The `event` parameter is a String object with the name of the event.
The `listener` parameter is a Function object with one argument that will be notified when the event occurs with data related to the event.

The following events are currently supported:

- **cameraError** - event notifications about meethour-Meet having failed to access the camera. The listener will receive an object with the following structure:

```javascript
{
    type: string, // A constant representing the overall type of the error.
    message: string // Additional information about the error.
}
```

- **avatarChanged** - event notifications about avatar
  changes. The listener will receive an object with the following structure:

```javascript
{
    id: string, // the id of the participant that changed his avatar.
    avatarURL: string // the new avatar URL.
}
```

- **audioAvailabilityChanged** - event notifications about audio availability status changes. The listener will receive an object with the following structure:

```javascript
{
  available: boolean; // new available status - boolean
}
```

- **audioMuteStatusChanged** - event notifications about audio mute status changes. The listener will receive an object with the following structure:

```javascript
{
  muted: boolean; // new muted status - boolean
}
```

- **endpointTextMessageReceived** - event notifications about a text message received through datachannels.
  The listener will receive an object with the following structure:

```javascript
{
    senderInfo: {
        jid: string, // the jid of the sender
        id: string // the participant id of the sender
    },
    eventData: {
        name: string // the name of the datachannel event: `endpoint-text-message`
        text: string // the received text from the sender
    }
}
```

- **micError** - event notifications about meethour-Meet having failed to access the mic. The listener will receive an object with the following structure:

```javascript
{
    type: string, // A constant representing the overall type of the error.
    message: string // Additional information about the error.
}
```

- **screenSharingStatusChanged** - receives event notifications about turning on/off the local user screen sharing. The listener will receive object with the following structure:

```javascript
{
    on: boolean, //whether screen sharing is on
    details: {

        // From where the screen sharing is capturing, if known. Values which are
        // passed include 'window', 'screen', 'proxy', 'device'. The value undefined
        // will be passed if the source type is unknown or screen share is off.
        sourceType: string|undefined
    }
}
```

- **dominantSpeakerChanged** - receives event notifications about change in the dominant speaker. The listener will receive object with the following structure:

```javascript
{
  id: string; //participantId of the new dominant speaker
}
```

- **tileViewChanged** - event notifications about tile view layout mode being entered or exited. The listener will receive object with the following structure:

```javascript
{
    enabled: boolean, // whether tile view is not displayed or not
}
```

- **incomingMessage** - Event notifications about incoming
  messages. The listener will receive an object with the following structure:

```javascript
{
    from: string, // The id of the user that sent the message
    nick: string, // the nickname of the user that sent the message
    message: string // the text of the message
}
```

- **outgoingMessage** - Event notifications about outgoing
  messages. The listener will receive an object with the following structure:

```javascript
{
  message: string; // the text of the message
}
```

- **displayNameChange** - event notifications about display name
  changes. The listener will receive an object with the following structure:

```javascript
{
    id: string, // the id of the participant that changed his display name
    displayname: string // the new display name
}
```

- **deviceListChanged** - event notifications about device list changes. The listener will receive an object with the following structure:

```javascript
{
  devices: Object; // the new list of available devices.
}
```

NOTE: The devices object has the same format as the getAvailableDevices result format.

- **emailChange** - event notifications about email
  changes. The listener will receive an object with the following structure:

```javascript
{
    id: string, // the id of the participant that changed his email
    email: string // the new email
}
```

- **feedbackSubmitted** - event notifications about conference feedback submission

```javascript
{
  error: string; // The error which occurred during submission, if any.
}
```

- **filmstripDisplayChanged** - event notifications about the visibility of the filmstrip being updated.

```javascript
{
  visible: boolean; // Whether or not the filmstrip is displayed or hidden.
}
```

- **participantJoined** - event notifications about new participants who join the room. The listener will receive an object with the following structure:

```javascript
{
    id: string, // the id of the participant
    displayName: string // the display name of the participant
}
```

- **participantKickedOut** - event notifications about a participants being removed from the room. The listener will receive an object with the following structure:

```javascript
{
    kicked: {
        id: string, // the id of the participant removed from the room
        local: boolean // whether or not the participant is the local particiapnt
    },
    kicker: {
        id: string // the id of the participant who kicked out the other participant
    }
}
```

- **participantLeft** - event notifications about participants that leave the room. The listener will receive an object with the following structure:

```javascript
{
  id: string; // the id of the participant
}
```

- **participantRoleChanged** - event notification fired when the role of the local user has changed (none, moderator, participant). The listener will receive an object with the following structure:

```javascript
{
  id: string; // the id of the participant
  role: string; // the new role of the participant
}
```

- **passwordRequired** - event notifications fired when failing to join a room because it has a password.

- **videoConferenceJoined** - event notifications fired when the local user has joined the video conference. The listener will receive an object with the following structure:

```javascript
{
    roomName: string, // the room name of the conference
    id: string, // the id of the local participant
    displayName: string, // the display name of the local participant
    avatarURL: string // the avatar URL of the local participant
}
```

- **videoConferenceLeft** - event notifications fired when the local user has left the video conference. The listener will receive an object with the following structure:

```javascript
{
  roomName: string; // the room name of the conference
}
```

- **videoAvailabilityChanged** - event notifications about video availability status changes. The listener will receive an object with the following structure:

```javascript
{
  available: boolean; // new available status - boolean
}
```

- **videoMuteStatusChanged** - event notifications about video mute status changes. The listener will receive an object with the following structure:

```javascript
{
  muted: boolean; // new muted status - boolean
}
```

- **readyToClose** - event notification fired when Meet Hour is ready to be closed (hangup operations are completed).

- **subjectChange** - event notifications about subject of conference changes.
  The listener will receive an object with the following structure:

```javascript
{
  subject: string; // the new subject
}
```

- **suspendDetected** - event notifications about detecting suspend event in host computer.

You can also add multiple event listeners by using `addEventListeners`.
This method requires one argument of type Object. The object argument must
have the names of the events as keys and the listeners of the events as values.
**NOTE: This method still exists but it is deprecated. MeetHourExternalAPI class extends [EventEmitter]. Use [EventEmitter] methods.**

```javascript
function incomingMessageListener(object) {
  // ...
}

function outgoingMessageListener(object) {
  // ...
}

api.addEventListeners({
  incomingMessage: incomingMessageListener,
  outgoingMessage: outgoingMessageListener,
});
```

If you want to remove a listener you can use `removeEventListener` method with argument the name of the event.
**NOTE: This method still exists but it is deprecated. MeetHourExternalAPI class extends [EventEmitter]. Use [EventEmitter] methods( `removeListener`).**

```javascript
api.removeEventListener("incomingMessage");
```

If you want to remove more than one event you can use `removeEventListeners` method with an Array with the names of the events as an argument.
**NOTE: This method still exists but it is deprecated. MeetHourExternalAPI class extends [EventEmitter]. Use [EventEmitter] methods.**

```javascript
api.removeEventListeners(["incomingMessage", "outgoingMessageListener"]);
```

You can get the number of participants in the conference with the following API function:

```javascript
const numberOfParticipants = api.getNumberOfParticipants();
```

You can get the avatar URL of a participant in the conference with the following API function:

```javascript
const avatarURL = api.getAvatarURL(participantId);
```

You can get the display name of a participant in the conference with the following API function:

```javascript
const displayName = api.getDisplayName(participantId);
```

You can get the email of a participant in the conference with the following API function:

```javascript
const email = api.getEmail(participantId);
```

You can get the iframe HTML element where Meet Hour is loaded with the following API function:

```javascript
const iframe = api.getIFrame();
```

You can check whether the audio is muted with the following API function:

```javascript
api.isAudioMuted().then(muted => {
    ...
});
```

You can check whether the video is muted with the following API function:

```javascript
api.isVideoMuted().then(muted => {
    ...
});
```

You can check whether the audio is available with the following API function:

```javascript
api.isAudioAvailable().then(available => {
    ...
});
```

You can check whether the video is available with the following API function:

```javascript
api.isVideoAvailable().then(available => {
    ...
});
```

You can invite new participants to the call with the following API function:

```javascript
api.invite([ {...}, {...}, {...} ]).then(() => {
    // success
}).catch(() => {
    // failure
});
```


## Running the tests

```bash
./mvnw test
```

The Maven Wrapper downloads Maven 3.9.16, which the build plugins need (Maven 3.9 or later also works). CI runs
`./mvnw verify` on JDK 11, 17, 21, 25 and 27 (`.github/workflows/test.yml`).

`./mvnw test` runs the suite twice: once on the default transport (`java.net.http`) and once with
`meethour.http.transport=urlconnection`, the `HttpURLConnection` transport Android uses (reports in
`target/surefire-reports-urlconnection`). `HttpTransportTest` also forces `UrlConnectionTransport` directly. The build
fails if library code calls an API that Android API 24 lacks (animal-sniffer, Android API 24 signature).

The unit tests use a local mock server and need no credentials. The live smoke test (`LiveSmokeTest`) runs only when
`MEETHOUR_CLIENT_ID`, `MEETHOUR_CLIENT_SECRET`, `MEETHOUR_USERNAME` and `MEETHOUR_PASSWORD` (and optionally
`MEETHOUR_BASE_URL`) are set in the environment or in a `.env` file at the project root. `.env` is git-ignored; never
commit credentials. The smoke test makes read-only calls only.
