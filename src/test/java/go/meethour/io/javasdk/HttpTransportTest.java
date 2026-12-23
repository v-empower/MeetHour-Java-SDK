package go.meethour.io.javasdk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import go.meethour.io.javasdk.exceptions.MeetHourApiException;
import go.meethour.io.javasdk.exceptions.MeetHourNetworkException;
import go.meethour.io.javasdk.http.HttpTransport;
import go.meethour.io.javasdk.http.HttpTransports;
import go.meethour.io.javasdk.http.JdkHttpTransport;
import go.meethour.io.javasdk.http.UrlConnectionTransport;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;

/** The HttpURLConnection transport (what Android uses), forced whatever the JVM offers. */
class HttpTransportTest {

    private MockWebServer server;
    private MeetHourClient client;

    @BeforeEach
    void start() throws IOException {
        server = new MockWebServer();
        server.start();
        client = MeetHourClient.builder().baseUrl(server.url("/").toString()).timeoutMillis(5_000)
                .transport(new UrlConnectionTransport()).accessToken("acc").build();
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
        assertTrue(r != null, "no request reached the server");
        return r;
    }

    private static Map<String, Object> map(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put((String) kv[i], kv[i + 1]);
        }
        return m;
    }

    @Test
    void defaultTransportIsJavaNetHttpOnTheJvmUnlessForced() {
        HttpTransport transport = MeetHourClient.builder().build().getTransport();
        if ("urlconnection".equals(System.getProperty(HttpTransports.TRANSPORT_PROPERTY))) {
            assertInstanceOf(UrlConnectionTransport.class, transport);
        } else {
            assertTrue(HttpTransports.isJavaNetHttpAvailable());
            assertInstanceOf(JdkHttpTransport.class, transport);
        }
        assertEquals(30_000L, MeetHourClient.builder().build().getTimeoutMillis());
    }

    @Test
    void ownHttpClientCanBeWrapped() {
        HttpClient own = HttpClient.newHttpClient();
        MeetHourClient c = MeetHourClient.builder().transport(new JdkHttpTransport(own)).build();
        assertEquals(own, ((JdkHttpTransport) c.getTransport()).client());
    }

    @Test
    void sendsJsonPostWithHeaders() throws Exception {
        server.enqueue(json(200, "{\"success\":true,\"meetings\":[]}"));

        JsonObject res = client.meetings().upcomingMeetings(map("limit", 5, "note", "é"));

        assertTrue(res.get("success").getAsBoolean());
        RecordedRequest r = take();
        assertEquals("POST", r.getMethod());
        assertEquals("/api/v1.2/meeting/upcomingmeetings", r.getPath());
        assertEquals("Bearer acc", r.getHeader("Authorization"));
        assertEquals("application/json", r.getHeader("Accept"));
        assertTrue(r.getHeader("User-Agent").startsWith("meethour-java-sdk/"));
        assertTrue(r.getHeader("Content-Type").startsWith("application/json"));
        JsonObject body = JsonParser.parseString(r.getBody().readUtf8()).getAsJsonObject();
        assertEquals(5, body.get("limit").getAsInt());
        assertEquals("é", body.get("note").getAsString());
    }

    @Test
    void sendsGetWithQueryAndNoBody() throws Exception {
        server.enqueue(json(200, "{\"success\":true,\"data\":{\"id\":1}}"));

        client.call("getUserDetailsFromToken", map("a b", "x&y"));

        RecordedRequest r = take();
        assertEquals("GET", r.getMethod());
        assertEquals("/api/v1.2/userdetails?a+b=x%26y", r.getPath());
        assertEquals(0, r.getBodySize());
    }

    @Test
    void errorStatusBodiesAreRead() {
        server.enqueue(json(422, "{\"success\":false,\"message\":\"The name field is required.\"}"));

        MeetHourApiException e = assertThrows(MeetHourApiException.class,
                () -> client.contacts().addContact(map("email", "a@b.c", "firstname", "A")));

        assertEquals(422, e.getStatus());
        assertTrue(e.getBody().contains("name field is required"));
    }

    @Test
    void unauthorizedRefreshesOnceAndRetries() throws Exception {
        MeetHourClient c = MeetHourClient.builder().baseUrl(server.url("/").toString()).timeoutMillis(5_000)
                .transport(new UrlConnectionTransport()).accessToken("old").refreshToken("ref")
                .clientId("cid").clientSecret("sec").build();
        server.enqueue(json(401, "{\"message\":\"Unauthenticated.\"}").setHeader("WWW-Authenticate", "Bearer"));
        server.enqueue(json(200, "{\"access_token\":\"new-acc\",\"refresh_token\":\"new-ref\"}"));
        server.enqueue(json(200, "{\"success\":true}"));

        c.meetings().upcomingMeetings();

        assertEquals("Bearer old", take().getHeader("Authorization"));
        assertEquals("/oauth/token", take().getPath());
        assertEquals("Bearer new-acc", take().getHeader("Authorization"));
        assertEquals("new-ref", c.getRefreshToken());
    }

    @Test
    void multipartUploadFromAFile(@TempDir File dir) throws Exception {
        File photo = new File(dir, "speaker.png");
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 0, (byte) 0xff};
        Files.write(photo.toPath(), png);
        server.enqueue(json(200, "{\"success\":true,\"url\":\"https://x/speaker.png\"}"));

        client.webinars().uploadRegistrationMedia(map("room", "r1", "kind", "photo", "file", photo));

        RecordedRequest r = take();
        String type = r.getHeader("Content-Type");
        assertTrue(type.startsWith("multipart/form-data; boundary="), type);
        String boundary = type.substring(type.indexOf("boundary=") + 9);
        String body = new String(r.getBody().readByteArray(), StandardCharsets.ISO_8859_1);
        assertTrue(body.contains("name=\"room\"\r\n\r\nr1\r\n"));
        assertTrue(body.contains("name=\"file\"; filename=\"speaker.png\"\r\nContent-Type: image/png\r\n\r\n"
                + new String(png, StandardCharsets.ISO_8859_1) + "\r\n"));
        assertTrue(body.endsWith("--" + boundary + "--\r\n"));
    }

    @Test
    void textResponseIsReturnedAsIs() throws Exception {
        String csv = "First name,Email\r\nZoë,zoe@example.com\r\n";
        server.enqueue(new MockResponse().setHeader("Content-Type", "text/csv; charset=UTF-8").setBody(csv));

        assertEquals(csv, client.webinars().exportRegistrants(map("room", "r1")));
        assertTrue(take().getHeader("Accept").contains("text/csv"));
    }

    @Test
    void connectionFailureIsANetworkException() throws IOException {
        int port;
        try (ServerSocket socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }
        MeetHourClient c = MeetHourClient.builder().baseUrl("http://127.0.0.1:" + port).timeoutMillis(2_000)
                .transport(new UrlConnectionTransport()).build();

        assertThrows(MeetHourNetworkException.class, () -> c.utility().getCountries());
    }

    @Test
    void customTransportReceivesTheRequest() {
        List<HttpTransport.Request> seen = new ArrayList<>();
        MeetHourClient c = MeetHourClient.builder().accessToken("t").timeoutMillis(1234).transport(request -> {
            seen.add(request);
            return new HttpTransport.Response(200, "{\"success\":true}".getBytes(StandardCharsets.UTF_8));
        }).build();

        c.meetings().viewMeeting(map("meeting_id", "MH1"));

        HttpTransport.Request r = seen.get(0);
        assertEquals("POST", r.method());
        assertEquals("https://api.meethour.io/api/v1.2/meeting/viewmeeting", r.url());
        assertEquals("Bearer t", r.headers().get("Authorization"));
        assertEquals(1234, r.timeoutMillis());
        assertEquals("{\"meeting_id\":\"MH1\"}", new String(r.body(), StandardCharsets.UTF_8));
        assertNull(seen.size() > 1 ? seen.get(1) : null);
    }
}
