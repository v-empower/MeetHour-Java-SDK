package go.meethour.io.javasdk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import go.meethour.io.javasdk.exceptions.MeetHourApiException;
import go.meethour.io.javasdk.exceptions.MeetHourException;
import go.meethour.io.javasdk.exceptions.MeetHourNetworkException;
import go.meethour.io.javasdk.exceptions.MeetHourValidationException;
import go.meethour.io.javasdk.types.EditMeeting;
import go.meethour.io.javasdk.types.GenerateJwt;
import go.meethour.io.javasdk.types.ScheduleMeetingType;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;

class MeetHourClientTest {

    private MockWebServer server;

    @BeforeEach
    void start() throws IOException {
        server = new MockWebServer();
        server.start();
    }

    @AfterEach
    void stop() throws IOException {
        server.shutdown();
    }

    private String base() {
        return server.url("/").toString();
    }

    private MeetHourClient.Builder builder() {
        return MeetHourClient.builder().baseUrl(base()).timeout(Duration.ofSeconds(5));
    }

    private static MockResponse json(int status, String body) {
        return new MockResponse().setResponseCode(status).setHeader("Content-Type", "application/json").setBody(body);
    }

    private RecordedRequest take() throws InterruptedException {
        RecordedRequest r = server.takeRequest(5, TimeUnit.SECONDS);
        if (r == null) {
            throw new AssertionError("no request was received");
        }
        return r;
    }

    private static JsonObject body(RecordedRequest r) {
        return JsonParser.parseString(r.getBody().readUtf8()).getAsJsonObject();
    }

    private static Map<String, Object> map(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put((String) kv[i], kv[i + 1]);
        }
        return m;
    }

    @Test
    void versionedEndpointUsesApiVersionPathAndBearerToken() throws Exception {
        server.enqueue(json(200, "{\"success\":true,\"meeting\":{\"meeting_id\":\"MH1\"}}"));
        MeetHourClient client = builder().accessToken("tok-1").build();

        JsonObject res = client.meetings().viewMeeting(map("meeting_id", "MH1"));

        assertEquals("MH1", res.getAsJsonObject("meeting").get("meeting_id").getAsString());
        RecordedRequest r = take();
        assertEquals("POST", r.getMethod());
        assertEquals("/api/v1.2/meeting/viewmeeting", r.getPath());
        assertEquals("Bearer tok-1", r.getHeader("Authorization"));
        assertEquals("application/json", r.getHeader("Accept"));
        assertTrue(r.getHeader("Content-Type").startsWith("application/json"));
        assertEquals("meethour-java-sdk/" + MeetHourClient.VERSION, r.getHeader("User-Agent"));
        assertEquals("MH1", body(r).get("meeting_id").getAsString());
    }

    @Test
    void archiveMeetingWithOnlyMeetingIdIsSent() throws Exception {
        server.enqueue(json(200, "{\"success\":true}"));
        MeetHourClient client = builder().accessToken("tok-1").build();

        client.meetings().archiveMeeting(map("meeting_id", "MH123"));

        RecordedRequest r = take();
        assertEquals("/api/v1.2/meeting/archivemeeting", r.getPath());
        JsonObject sent = body(r);
        assertEquals("MH123", sent.get("meeting_id").getAsString());
        assertFalse(sent.has("id"));
    }

    @Test
    void customBaseUrlAndApiVersionArePerInstance() throws Exception {
        server.enqueue(json(200, "{\"success\":true}"));
        server.enqueue(json(200, "{\"success\":true}"));
        MeetHourClient a = builder().apiVersion("v9.9").accessToken("a").build();
        MeetHourClient b = builder().accessToken("b").build();

        a.meetings().upcomingMeetings();
        b.meetings().upcomingMeetings();

        RecordedRequest ra = take();
        RecordedRequest rb = take();
        assertEquals("/api/v9.9/meeting/upcomingmeetings", ra.getPath());
        assertEquals("Bearer a", ra.getHeader("Authorization"));
        assertEquals("/api/v1.2/meeting/upcomingmeetings", rb.getPath());
        assertEquals("Bearer b", rb.getHeader("Authorization"));
    }

    @Test
    void unversionedEndpointsUseThePathAsIs() throws Exception {
        server.enqueue(json(200, "{\"success\":true}"));
        MeetHourClient client = builder().accessToken("t").build();

        client.analytics().meetingAnalyticsV13(map("meeting_id", "MH1"));

        assertEquals("/api/v1.3/customer/meeting_analytics", take().getPath());
    }

    @Test
    void publicEndpointSendsNoAuthorizationHeader() throws Exception {
        server.enqueue(json(200, "{\"success\":true}"));
        MeetHourClient client = builder().accessToken("t").clientId("cid").clientSecret("sec").build();

        client.forgotPassword("user@example.com");

        assertNull(take().getHeader("Authorization"));
    }

    @Test
    void timezonesAndCountriesSendTheBearerToken() throws Exception {
        server.enqueue(json(200, "{\"success\":true,\"timezones\":[]}"));
        server.enqueue(json(200, "{\"success\":true,\"countries\":[]}"));
        MeetHourClient client = builder().accessToken("t").build();

        client.utility().getTimezones();
        client.utility().getCountries();

        RecordedRequest tz = take();
        assertEquals("/api/v1.2/getTimezone", tz.getPath());
        assertEquals("Bearer t", tz.getHeader("Authorization"));
        RecordedRequest countries = take();
        assertEquals("/api/v1.2/getCountrylist", countries.getPath());
        assertEquals("Bearer t", countries.getHeader("Authorization"));
    }

    @Test
    void loginWithoutAccessTokenThrows() {
        String body = "{\"error\":\"invalid_grant\",\"error_description\":\"The user credentials were incorrect.\","
                + "\"message\":\"The user credentials were incorrect.\"}";
        server.enqueue(json(200, body));
        server.enqueue(json(200, "{\"token_type\":\"Bearer\"}"));
        MeetHourClient client = builder().clientId("cid").clientSecret("sec").refreshToken("ref").build();

        MeetHourApiException e = assertThrows(MeetHourApiException.class, () -> client.login("u@example.com", "bad"));

        assertEquals(200, e.getStatus());
        assertEquals("invalid_grant", e.getCode());
        assertEquals("The user credentials were incorrect.", e.getMessage());
        assertEquals(body, e.getBody());
        assertNull(client.getAccessToken());

        MeetHourApiException r = assertThrows(MeetHourApiException.class, () -> client.refreshToken());
        assertEquals(200, r.getStatus());
        assertTrue(r.getMessage().contains("access_token"));
        assertEquals("ref", client.getRefreshToken());
    }

    @Test
    void groupContactIdsAreSentAsAList() throws Exception {
        for (int i = 0; i < 3; i++) {
            server.enqueue(json(200, "{\"success\":true}"));
        }
        MeetHourClient client = builder().accessToken("t").build();

        client.contacts().addContactsToGroup(map("group_id", 9, "contact_id", List.of(1, 2, 3)));
        client.contacts().addContactsToGroup(map("group_id", 9, "contact_id", 4));
        client.contacts().removeContactsFromGroup(map("group_id", 9, "contact_id", 5));

        assertEquals("[1,2,3]", body(take()).get("contact_id").toString());
        assertEquals("[4]", body(take()).get("contact_id").toString());
        RecordedRequest remove = take();
        assertEquals("/api/v1.2/customer/removemultiplecontactsfromgroup", remove.getPath());
        assertEquals("[5]", body(remove).get("contact_id").toString());
    }

    @Test
    void loginUsesClientCredentialsAndStoresTokens() throws Exception {
        server.enqueue(json(200, "{\"token_type\":\"Bearer\",\"access_token\":\"acc\",\"refresh_token\":\"ref\"}"));
        server.enqueue(json(200, "{\"success\":true}"));
        MeetHourClient client = builder().clientId("cid").clientSecret("sec").build();

        client.login("user@example.com", "pw");
        client.account().getUserDetails();

        RecordedRequest login = take();
        assertEquals("/oauth/token", login.getPath());
        JsonObject b = body(login);
        assertEquals("password", b.get("grant_type").getAsString());
        assertEquals("cid", b.get("client_id").getAsString());
        assertEquals("sec", b.get("client_secret").getAsString());
        assertEquals("user@example.com", b.get("username").getAsString());
        assertEquals("pw", b.get("password").getAsString());
        assertNull(login.getHeader("Authorization"));
        assertEquals("acc", client.getAccessToken());
        assertEquals("ref", client.getRefreshToken());
        assertEquals("Bearer acc", take().getHeader("Authorization"));
    }

    @Test
    void refreshTokenUsesStoredRefreshToken() throws Exception {
        server.enqueue(json(200, "{\"access_token\":\"acc2\",\"refresh_token\":\"ref2\"}"));
        MeetHourClient client = builder().clientId("cid").clientSecret("sec").refreshToken("ref1").build();

        client.refreshToken();

        JsonObject b = body(take());
        assertEquals("refresh_token", b.get("grant_type").getAsString());
        assertEquals("ref1", b.get("refresh_token").getAsString());
        assertEquals("acc2", client.getAccessToken());
        assertEquals("ref2", client.getRefreshToken());
    }

    @Test
    void forgotPasswordPostsToVersionedForgotpassword() throws Exception {
        server.enqueue(json(200, "{\"success\":true,\"message\":\"sent\"}"));
        MeetHourClient client = builder().clientId("cid").clientSecret("sec").build();

        client.forgotPassword("user@example.com");

        RecordedRequest r = take();
        assertEquals("/api/v1.2/forgotpassword", r.getPath());
        JsonObject b = body(r);
        assertEquals("cid", b.get("client_id").getAsString());
        assertEquals("user@example.com", b.get("email").getAsString());
    }

    @Test
    void missingRequiredFieldsThrowBeforeSending() {
        MeetHourClient client = builder().accessToken("t").build();
        Map<String, Object> params = new HashMap<>();
        params.put("meeting_name", "Standup");
        params.put("passcode", "");

        MeetHourValidationException e = assertThrows(MeetHourValidationException.class,
                () -> client.meetings().scheduleMeeting(params));

        assertEquals("scheduleMeeting", e.getEndpoint());
        assertTrue(e.getMissingFields().contains("passcode"));
        assertTrue(e.getMissingFields().contains("meeting_date"));
        assertTrue(!e.getMissingFields().contains("meeting_name"));
        assertEquals(0, server.getRequestCount());
    }

    @Test
    void extraKeysArePassedThrough() throws Exception {
        server.enqueue(json(200, "{\"success\":true}"));
        MeetHourClient client = builder().accessToken("t").build();

        client.contacts().addContact(map("email", "a@b.c", "firstname", "A", "brand_new_field", List.of(1, 2)));

        JsonObject b = body(take());
        assertEquals(2, b.getAsJsonArray("brand_new_field").size());
    }

    @Test
    void legacyRequestTypesAreAccepted() throws Exception {
        server.enqueue(json(200, "{\"success\":true,\"jwt\":\"x\"}"));
        MeetHourClient client = builder().accessToken("t").build();

        client.meetings().generateJwt(new GenerateJwt("MH42"));

        RecordedRequest r = take();
        assertEquals("/api/v1.2/getjwt", r.getPath());
        assertEquals("MH42", body(r).get("meeting_id").getAsString());
    }

    @Test
    void weeklyWeekDaysIsAlwaysSentAsAnArray() throws Exception {
        server.enqueue(json(200, "{\"success\":true}"));
        server.enqueue(json(200, "{\"success\":true}"));
        server.enqueue(json(200, "{\"success\":true}"));
        MeetHourClient client = builder().accessToken("t").build();
        Map<String, Object> edit = map("meeting_id", "MH1", "meeting_date", "30-12-2026", "meeting_time", "10:00",
                "meeting_meridiem", "AM", "duration_hr", 1, "duration_min", 0, "timezone", "UTC",
                "weeklyWeekDays", 3);

        client.meetings().editMeeting(edit);
        edit.put("weeklyWeekDays", List.of(1, 5));
        client.meetings().editMeeting(edit);
        ScheduleMeetingType legacy = new ScheduleMeetingType("Sync", "123456", "10:00", "AM", "30-12-2026", "UTC",
                0, 0, null, null, null).setWeeklyWeekDays(2);
        client.call("scheduleMeeting", map("duration_hr", 1, "duration_min", 0,
                "weeklyWeekDays", legacy.getWeeklyWeekDays(), "meeting_name", "Sync", "passcode", "123456",
                "meeting_date", "30-12-2026", "meeting_time", "10:00", "meeting_meridiem", "AM", "timezone", "UTC"));

        assertEquals("[3]", body(take()).get("weeklyWeekDays").toString());
        assertEquals("[1,5]", body(take()).get("weeklyWeekDays").toString());
        assertEquals("[2]", body(take()).get("weeklyWeekDays").toString());
        assertTrue(legacy.prepare().contains("\"weeklyWeekDays\":[2]"));
        assertTrue(legacy.setWeeklyWeekDays(List.of(1, 3)).prepare().contains("\"weeklyWeekDays\":[1,3]"));
    }

    @Test
    void presentationAndShareOptionsAreSentOnlyWhenSet() throws Exception {
        for (int i = 0; i < 4; i++) {
            server.enqueue(json(200, "{\"success\":true}"));
        }
        MeetHourClient client = builder().accessToken("t").build();
        Map<String, Object> schedule = map("meeting_name", "Sync", "passcode", "123456", "meeting_date", "30-12-2026",
                "meeting_time", "10:00", "meeting_meridiem", "AM", "duration_hr", 1, "duration_min", 0,
                "timezone", "UTC");

        client.meetings().scheduleMeeting(schedule);
        schedule.put("presentation_mode", 0);
        schedule.put("share_audio", 1);
        schedule.put("share_video", 0);
        client.meetings().scheduleMeeting(schedule);
        client.meetings().editMeeting(map("meeting_id", "MH1", "meeting_date", "30-12-2026", "meeting_time", "10:00",
                "meeting_meridiem", "AM", "duration_hr", 1, "duration_min", 0, "timezone", "UTC"));
        client.meetings().editPersonalMeeting(map("id", 5, "meeting_id", "MH1", "meeting_name", "Room",
                "meeting_description", "Daily room", "meeting_password", "x", "share_video", 1));

        JsonObject unset = body(take());
        assertTrue(!unset.has("presentation_mode") && !unset.has("share_audio") && !unset.has("share_video"));
        JsonObject set = body(take());
        assertEquals(0, set.get("presentation_mode").getAsInt());
        assertEquals(1, set.get("share_audio").getAsInt());
        assertEquals(0, set.get("share_video").getAsInt());
        JsonObject edit = body(take());
        assertTrue(!edit.has("presentation_mode") && !edit.has("share_audio") && !edit.has("share_video"));
        assertEquals(1, body(take()).get("share_video").getAsInt());

        ScheduleMeetingType legacy = new ScheduleMeetingType("Sync", "123456", "10:00", "AM", "30-12-2026", "UTC",
                0, 0, null, null, null);
        assertTrue(!legacy.prepare().contains("share_audio"));
        String prepared = legacy.setPresentationMode(1).setShareAudio(0).setShareVideo(1).prepare();
        assertTrue(prepared.contains("\"presentation_mode\":1"));
        assertTrue(prepared.contains("\"share_audio\":0"));
        assertTrue(prepared.contains("\"share_video\":1"));
        EditMeeting legacyEdit = new EditMeeting("MH1");
        assertTrue(!legacyEdit.prepare().contains("presentation_mode"));
        assertTrue(legacyEdit.setPresentationMode(0).prepare().contains("\"presentation_mode\":0"));
        for (String name : new String[] {"scheduleMeeting", "editMeeting", "editPersonalMeeting"}) {
            for (String field : new String[] {"presentation_mode", "share_audio", "share_video"}) {
                assertTrue(Endpoints.get(name).getOptional().contains(field), name + " " + field);
            }
        }
    }

    @Test
    void legacyEditMeetingSendsTheApiFieldNames() throws Exception {
        server.enqueue(json(200, "{\"success\":true}"));
        MeetHourClient client = builder().accessToken("t").build();
        EditMeeting edit = new EditMeeting("MH1").setMeetingName("Sync").setMeetingDate("30-12-2026")
                .setMeetingTime("10:00").setMeetingMeridiem("AM").setDurationHr(1).setDurationMin(30)
                .setTimezone("UTC").setIsShowPortal(1).setEnablePreRegistration(0).setIsRecurring(1)
                .setRecurringType("weekly").setRepeatInterval(2).setEndBy("date").setEndDateTime("2027-01-31")
                .setMeetingAgenda("Plan").setMeetingTopic("Q1").setOldAttend(List.of(4));

        client.meetings().editMeeting(edit);

        RecordedRequest r = take();
        assertEquals("/api/v1.2/meeting/editmeeting", r.getPath());
        JsonObject b = body(r);
        for (String key : Endpoints.get("editMeeting").getRequired()) {
            assertTrue(b.has(key), "missing " + key);
        }
        assertEquals(1, b.get("duration_hr").getAsInt());
        assertEquals(30, b.get("duration_min").getAsInt());
        assertEquals(1, b.get("is_show_portal").getAsInt());
        assertEquals(0, b.get("enable_pre_registration").getAsInt());
        assertEquals(1, b.get("is_recurring").getAsInt());
        assertEquals("weekly", b.get("recurring_type").getAsString());
        assertEquals(2, b.get("repeat_interval").getAsInt());
        assertEquals("date", b.get("endBy").getAsString());
        assertEquals("2027-01-31", b.get("end_date_time").getAsString());
        assertEquals("Plan", b.get("meeting_agenda").getAsString());
        assertEquals("Q1", b.get("meeting_topic").getAsString());
        assertEquals(1, b.getAsJsonArray("old_attend").size());
        Endpoint ep = Endpoints.get("editMeeting");
        for (String key : b.keySet()) {
            assertTrue(ep.accepts(key), "editMeeting does not take " + key);
        }
        assertEquals(1, edit.getDurationHr());
    }

    @Test
    void jsonObjectAndStringParametersAreAccepted() throws Exception {
        server.enqueue(json(200, "{\"success\":true}"));
        server.enqueue(json(200, "{\"success\":true}"));
        MeetHourClient client = builder().accessToken("t").build();
        JsonObject o = new JsonObject();
        o.addProperty("recording_id", 7);

        client.recordings().getRecording(o);
        client.recordings().getRecording("{\"recording_id\":8}");

        assertEquals(7, body(take()).get("recording_id").getAsInt());
        assertEquals(8, body(take()).get("recording_id").getAsInt());
    }

    @Test
    void flatMethodsHitTheSameEndpoint() throws Exception {
        server.enqueue(json(200, "{\"success\":true}"));
        MeetHourClient client = builder().accessToken("t").build();

        client.scheduleWebinar(map("startAt", "2026-12-30 10:00", "endAt", "2026-12-30 11:00"));

        assertEquals("/api/v1.2/webinar/schedule", take().getPath());
    }

    @Test
    void getEndpointSendsQueryAndNoBody() throws Exception {
        server.enqueue(json(200, "{\"success\":true,\"data\":{}}"));
        MeetHourClient client = builder().accessToken("t").build();

        server.enqueue(json(200, "{\"success\":true}"));

        client.account().getUserDetailsFromToken();
        client.account().getUserDetailsFromToken(map("include", "a b"));

        RecordedRequest r = take();
        assertEquals("GET", r.getMethod());
        assertEquals("/api/v1.2/userdetails", r.getPath());
        assertEquals(0, r.getBodySize());
        assertEquals("Bearer t", r.getHeader("Authorization"));
        assertEquals("/api/v1.2/userdetails?include=a+b", take().getPath());
    }

    @Test
    void httpErrorBecomesApiExceptionWithDetails() {
        String body = "{\"success\":false,\"code\":422,\"message\":\"The given data was invalid.\","
                + "\"errors\":{\"email\":[\"The email field is required.\"]}}";
        server.enqueue(json(422, body));
        MeetHourClient client = builder().accessToken("t").build();

        MeetHourApiException e = assertThrows(MeetHourApiException.class,
                () -> client.contacts().addContact(map("email", "x", "firstname", "y")));

        assertEquals(422, e.getStatus());
        assertEquals("422", e.getCode());
        assertEquals("The given data was invalid.", e.getMessage());
        assertTrue(e.getErrors().has("email"));
        assertEquals(body, e.getBody());
    }

    @Test
    void successFalseWithHttp200IsAnError() {
        server.enqueue(json(200, "{\"success\":false,\"message\":\"Meeting not found\"}"));
        MeetHourClient client = builder().accessToken("t").build();

        MeetHourApiException e = assertThrows(MeetHourApiException.class,
                () -> client.meetings().viewMeeting(map("meeting_id", "nope")));

        assertEquals(200, e.getStatus());
        assertEquals("Meeting not found", e.getMessage());
    }

    @Test
    void nonJsonErrorBodyIsKept() {
        server.enqueue(new MockResponse().setResponseCode(502).setBody("<html>Bad gateway</html>"));
        MeetHourClient client = builder().accessToken("t").build();

        MeetHourApiException e = assertThrows(MeetHourApiException.class, () -> client.meetings().upcomingMeetings());

        assertEquals(502, e.getStatus());
        assertEquals("<html>Bad gateway</html>", e.getBody());
    }

    @Test
    void unauthorizedRefreshesOnceAndRetries() throws Exception {
        server.enqueue(json(401, "{\"message\":\"Unauthenticated.\"}"));
        server.enqueue(json(200, "{\"access_token\":\"new-acc\",\"refresh_token\":\"new-ref\"}"));
        server.enqueue(json(200, "{\"success\":true,\"meetings\":[]}"));
        MeetHourClient client = builder().accessToken("old").refreshToken("ref").clientId("cid").clientSecret("sec")
                .build();

        JsonObject res = client.meetings().upcomingMeetings();

        assertTrue(res.get("success").getAsBoolean());
        RecordedRequest first = take();
        RecordedRequest refresh = take();
        RecordedRequest retry = take();
        assertEquals("Bearer old", first.getHeader("Authorization"));
        assertEquals("/oauth/token", refresh.getPath());
        JsonObject rb = body(refresh);
        assertEquals("refresh_token", rb.get("grant_type").getAsString());
        assertEquals("ref", rb.get("refresh_token").getAsString());
        assertEquals("/api/v1.2/meeting/upcomingmeetings", retry.getPath());
        assertEquals("Bearer new-acc", retry.getHeader("Authorization"));
        assertEquals("new-acc", client.getAccessToken());
        assertEquals("new-ref", client.getRefreshToken());
    }

    @Test
    void secondUnauthorizedIsNotRetriedAgain() {
        server.enqueue(json(401, "{\"message\":\"Unauthenticated.\"}"));
        server.enqueue(json(200, "{\"access_token\":\"new-acc\"}"));
        server.enqueue(json(401, "{\"message\":\"Unauthenticated.\"}"));
        MeetHourClient client = builder().accessToken("old").refreshToken("ref").clientId("cid").clientSecret("sec")
                .build();

        MeetHourApiException e = assertThrows(MeetHourApiException.class, () -> client.meetings().upcomingMeetings());

        assertEquals(401, e.getStatus());
        assertEquals(3, server.getRequestCount());
    }

    @Test
    void unauthorizedWithoutRefreshCredentialsThrows() {
        server.enqueue(json(401, "{\"message\":\"Unauthenticated.\"}"));
        MeetHourClient client = builder().accessToken("old").build();

        MeetHourApiException e = assertThrows(MeetHourApiException.class, () -> client.meetings().upcomingMeetings());

        assertEquals(401, e.getStatus());
        assertEquals("Unauthenticated.", e.getMessage());
        assertEquals(1, server.getRequestCount());
    }

    @Test
    void transportFailureIsANetworkException() throws IOException {
        MeetHourClient client = builder().accessToken("t").build();
        server.shutdown();

        MeetHourNetworkException e = assertThrows(MeetHourNetworkException.class,
                () -> client.meetings().upcomingMeetings());

        assertTrue(e.getCause() instanceof IOException);
        assertTrue(e instanceof MeetHourException);
    }

    @Test
    void nonObjectResponseIsWrappedInData() {
        server.enqueue(json(200, "[1,2,3]"));
        MeetHourClient client = builder().build();

        JsonObject res = client.utility().getCountries();

        assertEquals(3, res.getAsJsonArray("data").size());
    }

    @Test
    void unknownEndpointNameIsRejected() {
        MeetHourClient client = builder().build();
        assertThrows(IllegalArgumentException.class, () -> client.call("noSuchThing", null));
    }

    @Test
    void defaultsAreTheProductionApi() {
        MeetHourClient client = MeetHourClient.builder().build();
        assertEquals("https://api.meethour.io", client.getBaseUrl());
        assertEquals("v1.2", client.getApiVersion());
        assertEquals(Duration.ofSeconds(30), client.getTimeout());
        assertEquals("https://api.meethour.io/api/v1.2/meeting/schedulemeeting",
                client.urlFor(Endpoints.get("scheduleMeeting")));
        assertEquals("https://api.meethour.io/oauth/token", client.urlFor(Endpoints.get("login")));
        assertSame(client.meetings(), client.meetings());
    }
}
