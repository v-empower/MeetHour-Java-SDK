package go.meethour.io.javasdk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import go.meethour.io.javasdk.exceptions.MeetHourApiException;
import go.meethour.io.javasdk.exceptions.MeetHourValidationException;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;

/** Webinar registration, registrants, payments and participants (portal PRs #1576 and #1581). */
class WebinarEndpointsTest {

    private MockWebServer server;
    private MeetHourClient client;

    @BeforeEach
    void start() throws IOException {
        server = new MockWebServer();
        server.start();
        client = MeetHourClient.builder().baseUrl(server.url("/").toString()).timeout(Duration.ofSeconds(5))
                .accessToken("tok").build();
    }

    @AfterEach
    void stop() throws IOException {
        server.shutdown();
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

    private static Map<String, Object> map(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put((String) kv[i], kv[i + 1]);
        }
        return m;
    }

    interface Call {
        Object run(MeetHourClient c, Map<String, Object> params);
    }

    static Stream<Arguments> jsonEndpoints() {
        return Stream.of(
                Arguments.of("webinar/registration/view", map("room", "r1"),
                        (Call) (c, p) -> c.webinars().viewRegistration(p)),
                Arguments.of("webinar/registration/update", map("room", "r1", "mode", "page", "capacity", 100,
                        "questions", List.of(map("label", "Company", "type", "text", "required", true)),
                        "price", map("amount", 25.5, "currency", "usd"), "reminders", List.of(1440, 60)),
                        (Call) (c, p) -> c.webinars().updateRegistration(p)),
                Arguments.of("webinar/registrants/view", map("room", "r1", "registrant_id", 7),
                        (Call) (c, p) -> c.webinars().viewRegistrant(p)),
                Arguments.of("webinar/registrants/delete", map("room", "r1", "registrant_ids", List.of(7, 8)),
                        (Call) (c, p) -> c.webinars().deleteRegistrants(p)),
                Arguments.of("webinar/registrants/resend", map("meeting_id", "MH1", "email", "a@b.c"),
                        (Call) (c, p) -> c.webinars().resendRegistrantEmail(p)),
                Arguments.of("webinar/registrants/import", map("room", "r1",
                        "registrants", List.of(map("email", "a@b.c", "first_name", "A")), "contact_group_id", 3),
                        (Call) (c, p) -> c.webinars().importRegistrants(p)),
                Arguments.of("webinar/payments/list", map("room", "r1"),
                        (Call) (c, p) -> c.webinars().listWebinarPayments(p)),
                Arguments.of("webinar/participants/list", map("room", "r1"),
                        (Call) (c, p) -> c.webinars().listParticipants(p)),
                Arguments.of("webinar/participants/add", map("room", "r1", "name", "Pat", "role", "panelist",
                        "email", "pat@example.com", "initial_destination", "backstage", "notify", false),
                        (Call) (c, p) -> c.webinars().addParticipant(p)),
                Arguments.of("webinar/participants/update", map("room", "r1", "participant_id", 4, "role", "moderator"),
                        (Call) (c, p) -> c.webinars().updateParticipant(p)),
                Arguments.of("webinar/participants/remove", map("room", "r1", "email", "pat@example.com",
                        "notify", true), (Call) (c, p) -> c.removeParticipant(p)),
                Arguments.of("webinar/schedule", map("startAt", "2026-12-30 10:00", "endAt", "2026-12-30 11:00",
                        "notify", true, "registration", map("mode", "page", "capacity", 50,
                                "fields", map("phone", "optional"))),
                        (Call) (c, p) -> c.webinars().scheduleWebinar(p)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("jsonEndpoints")
    void sendsJsonToTheRightUrl(String path, Map<String, Object> params, Call call) throws Exception {
        server.enqueue(json(200, "{\"success\":true,\"room\":\"r1\"}"));

        Object result = call.run(client, params);

        assertTrue(result instanceof JsonObject);
        RecordedRequest r = take();
        assertEquals("POST", r.getMethod());
        assertEquals("/api/v1.2/" + path, r.getPath());
        assertEquals("Bearer tok", r.getHeader("Authorization"));
        assertTrue(r.getHeader("Content-Type").startsWith("application/json"));
        JsonObject expected = JsonParser.parseString(new com.google.gson.GsonBuilder().serializeNulls().create()
                .toJson(params)).getAsJsonObject();
        assertEquals(expected, JsonParser.parseString(r.getBody().readUtf8()));
    }

    @Test
    void addParticipantNeedsNameAndRole() {
        MeetHourValidationException e = assertThrows(MeetHourValidationException.class,
                () -> client.webinars().addParticipant(map("room", "r1", "name", "Pat")));
        assertEquals(List.of("role"), e.getMissingFields());
        assertEquals(0, server.getRequestCount());
    }

    @Test
    void updateRegistrationWithABannerIsMultipart() throws Exception {
        server.enqueue(json(200, "{\"success\":true,\"registration\":{\"banner_url\":\"https://x/b.png\"}}"));
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 0, 1, 2};

        JsonObject res = client.webinars().updateRegistration(map(
                "room", "r1",
                "mode", "page",
                "show_speakers", true,
                "show_host", false,
                "price", null,
                "questions", List.of(map("label", "Company", "type", "select", "required", true,
                        "options", List.of("A", "B"))),
                "landing", map("tagline", "Hi", "faq", List.of(map("q", "Why?", "a", "Because"))),
                "reminders", List.of(1440, 15),
                "banner", MeetHourFile.of(png, "banner.png")));

        assertEquals("https://x/b.png", res.getAsJsonObject("registration").get("banner_url").getAsString());
        RecordedRequest r = take();
        assertEquals("/api/v1.2/webinar/registration/update", r.getPath());
        String type = r.getHeader("Content-Type");
        assertTrue(type.startsWith("multipart/form-data; boundary="), type);
        String boundary = type.substring(type.indexOf("boundary=") + 9);
        byte[] raw = r.getBody().readByteArray();
        String body = new String(raw, StandardCharsets.ISO_8859_1);

        assertField(body, "room", "r1");
        assertField(body, "mode", "page");
        assertField(body, "show_speakers", "1");
        assertField(body, "show_host", "0");
        assertField(body, "questions[0][label]", "Company");
        assertField(body, "questions[0][required]", "1");
        assertField(body, "questions[0][options][1]", "B");
        assertField(body, "landing[faq][0][q]", "Why?");
        assertField(body, "reminders[0]", "1440");
        assertField(body, "reminders[1]", "15");
        assertField(body, "price", ""); // null: the API reads an empty field as null (free webinar)
        assertTrue(body.contains("Content-Disposition: form-data; name=\"banner\"; filename=\"banner.png\"\r\n"
                + "Content-Type: image/png\r\n\r\n" + new String(png, StandardCharsets.ISO_8859_1) + "\r\n"));
        assertTrue(body.endsWith("--" + boundary + "--\r\n"));
    }

    @Test
    void uploadRegistrationMediaAcceptsAPathAndChecksTheFile(@TempDir Path dir) throws Exception {
        Path photo = dir.resolve("speaker.jpg");
        Files.write(photo, new byte[] {1, 2, 3});
        server.enqueue(json(200, "{\"success\":true,\"url\":\"https://x/speaker.jpg\",\"kind\":\"photo\"}"));
        server.enqueue(json(200, "{\"success\":true,\"url\":\"https://x/v\",\"kind\":\"video\"}"));

        JsonObject res = client.webinars().uploadRegistrationMedia(map("room", "r1", "kind", "photo", "file", photo));
        client.webinars().uploadRegistrationMedia(map("meeting_id", "MH1", "kind", "video",
                "file", new ByteArrayInputStream(new byte[] {9})));

        assertEquals("photo", res.get("kind").getAsString());
        RecordedRequest r = take();
        assertEquals("/api/v1.2/webinar/registration/media", r.getPath());
        String body = r.getBody().readString(StandardCharsets.ISO_8859_1);
        assertField(body, "kind", "photo");
        assertTrue(body.contains("name=\"file\"; filename=\"speaker.jpg\""));
        assertTrue(take().getBody().readUtf8().contains("name=\"file\"; filename=\"file\""));

        MeetHourValidationException e = assertThrows(MeetHourValidationException.class,
                () -> client.webinars().uploadRegistrationMedia(map("room", "r1", "kind", "image")));
        assertEquals(List.of("file"), e.getMissingFields());
    }

    @Test
    void updateRegistrationWithoutAFileStaysJson() throws Exception {
        server.enqueue(json(200, "{\"success\":true}"));

        client.webinars().updateRegistration(map("room", "r1", "remove_banner", true, "price", null));

        RecordedRequest r = take();
        assertTrue(r.getHeader("Content-Type").startsWith("application/json"));
        assertEquals("{\"room\":\"r1\",\"remove_banner\":true,\"price\":null}", r.getBody().readUtf8());
    }

    @Test
    void exportRegistrantsReturnsCsvText() throws Exception {
        String csv = "First name,Last name,Email\r\nAda,Lovelace,ada@example.com\r\n";
        server.enqueue(new MockResponse().setHeader("Content-Type", "text/csv; charset=UTF-8").setBody(csv));
        server.enqueue(new MockResponse().setHeader("Content-Type", "text/csv").setBody("Email\n"));

        String out = client.webinars().exportRegistrants(map("room", "r1"));
        String flat = client.exportRegistrants(map("meeting_id", "MH1"));

        assertEquals(csv, out);
        assertEquals("Email\n", flat);
        RecordedRequest r = take();
        assertEquals("/api/v1.2/webinar/registrants/export", r.getPath());
        assertTrue(r.getHeader("Accept").contains("text/csv"));
        assertEquals("{\"room\":\"r1\"}", r.getBody().readUtf8());
        assertEquals(String.class, WebinarsServiceMethods.returnType("exportRegistrants"));
    }

    @Test
    void exportRegistrantsErrorsAreApiExceptions() {
        server.enqueue(json(404, "{\"success\":false,\"message\":\"Webinar not found\"}"));
        server.enqueue(json(200, "{\"success\":false,\"message\":\"Not a webinar\"}"));

        MeetHourApiException notFound = assertThrows(MeetHourApiException.class,
                () -> client.webinars().exportRegistrants(map("room", "nope")));
        MeetHourApiException failed = assertThrows(MeetHourApiException.class,
                () -> client.webinars().exportRegistrants(map("room", "r2")));

        assertEquals(404, notFound.getStatus());
        assertEquals("Webinar not found", notFound.getMessage());
        assertEquals(200, failed.getStatus());
        assertEquals("Not a webinar", failed.getMessage());
    }

    @Test
    void textEndpointsAreNotDecodedAsJson() {
        assertThrows(IllegalArgumentException.class, () -> client.call("exportRegistrants", map("room", "r1")));
        assertEquals(0, server.getRequestCount());
    }

    @Test
    void pendingEndpointsAreMarked() {
        for (String name : new String[] {"listParticipants", "addParticipant", "updateParticipant",
                "removeParticipant"}) {
            assertEquals("portal PR #1581", Endpoints.get(name).getPending(), name);
        }
        assertNull(Endpoints.get("viewRegistration").getPending());
    }

    private static void assertField(String body, String name, String value) {
        String part = "Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n" + value + "\r\n";
        assertTrue(body.contains(part), "missing form field " + name + "=" + value);
    }

    /** Reflection helper: return type of a WebinarsService method. */
    static final class WebinarsServiceMethods {
        static Class<?> returnType(String name) throws NoSuchMethodException {
            return go.meethour.io.javasdk.services.WebinarsService.class.getMethod(name, Map.class).getReturnType();
        }
    }
}
