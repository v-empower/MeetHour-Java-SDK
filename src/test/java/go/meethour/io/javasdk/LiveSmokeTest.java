package go.meethour.io.javasdk;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;

/**
 * Opt-in test against the real API. Runs only when MEETHOUR_CLIENT_ID, MEETHOUR_CLIENT_SECRET,
 * MEETHOUR_USERNAME and MEETHOUR_PASSWORD are set in the environment or in an uncommitted
 * {@code .env} file at the project root (MEETHOUR_BASE_URL is optional). Read-only calls only.
 */
class LiveSmokeTest {

    private static Map<String, String> config() throws IOException {
        Map<String, String> c = new HashMap<>();
        Path env = Path.of(".env");
        if (Files.isRegularFile(env)) {
            for (String line : Files.readAllLines(env, StandardCharsets.UTF_8)) {
                String t = line.trim();
                int eq = t.indexOf('=');
                if (t.isEmpty() || t.startsWith("#") || eq < 1) {
                    continue;
                }
                String v = t.substring(eq + 1).trim();
                if (v.length() >= 2 && (v.startsWith("\"") && v.endsWith("\"") || v.startsWith("'") && v.endsWith("'"))) {
                    v = v.substring(1, v.length() - 1);
                }
                c.put(t.substring(0, eq).trim(), v);
            }
        }
        for (String k : new String[] {"MEETHOUR_CLIENT_ID", "MEETHOUR_CLIENT_SECRET", "MEETHOUR_USERNAME",
                "MEETHOUR_PASSWORD", "MEETHOUR_BASE_URL"}) {
            String v = System.getenv(k);
            if (v != null && !v.isEmpty()) {
                c.put(k, v);
            }
        }
        return c;
    }

    @Test
    void loginAndReadOnlyCalls() throws IOException {
        Map<String, String> c = config();
        assumeTrue(c.get("MEETHOUR_CLIENT_ID") != null && c.get("MEETHOUR_CLIENT_SECRET") != null
                && c.get("MEETHOUR_USERNAME") != null && c.get("MEETHOUR_PASSWORD") != null,
                "MEETHOUR_* credentials not set; live smoke test skipped");

        MeetHourClient client = MeetHourClient.builder()
                .baseUrl(c.get("MEETHOUR_BASE_URL"))
                .clientId(c.get("MEETHOUR_CLIENT_ID"))
                .clientSecret(c.get("MEETHOUR_CLIENT_SECRET"))
                .build();

        client.login(c.get("MEETHOUR_USERNAME"), c.get("MEETHOUR_PASSWORD"));
        assertNotNull(client.getAccessToken());

        JsonObject user = client.account().getUserDetails();
        assertNotNull(user);
        assertNotNull(client.utility().getTimezones());
        assertNotNull(client.meetings().upcomingMeetings());
    }
}
