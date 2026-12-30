package go.meethour.io.javasdk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import go.meethour.io.javasdk.exceptions.MeetHourException;
import go.meethour.io.javasdk.webhooks.WebhookEvent;
import go.meethour.io.javasdk.webhooks.Webhooks;

class WebhooksTest {

    private static final String SECRET = "whsec_test";
    private static final String BODY = "{\"event_type\":\"join_meeting\",\"event_id\":\"evt_1\","
            + "\"timestamp\":\"2026-12-22 10:00:00\",\"data\":{\"meeting_id\":\"MH123\"}}";
    // hash_hmac('sha256', BODY, 'whsec_test') as the server computes it.
    private static final String SIGNATURE = "b9edf99e74452702bd18d69e0575c45fbdb82aeab86aa8b3619106499cc18a1d";

    @Test
    void computesTheServerSignature() {
        assertEquals(SIGNATURE, Webhooks.computeSignature(BODY, SECRET));
    }

    @Test
    void acceptsAValidSignature() {
        assertTrue(Webhooks.verifySignature(BODY, SIGNATURE, SECRET));
        assertTrue(Webhooks.verifySignature(BODY.getBytes(StandardCharsets.UTF_8), SIGNATURE, SECRET));
        assertTrue(Webhooks.verifySignature(BODY, SIGNATURE.toUpperCase(), SECRET));
        assertTrue(Webhooks.verifySignature(BODY, " " + SIGNATURE + "\n", SECRET));
    }

    @Test
    void rejectsTamperedBodyWrongSecretOrBadInput() {
        assertFalse(Webhooks.verifySignature(BODY.replace("MH123", "MH124"), SIGNATURE, SECRET));
        assertFalse(Webhooks.verifySignature(BODY, SIGNATURE, "other-secret"));
        assertFalse(Webhooks.verifySignature(BODY, SIGNATURE.substring(1), SECRET));
        assertFalse(Webhooks.verifySignature(BODY, "", SECRET));
        assertFalse(Webhooks.verifySignature(BODY, null, SECRET));
        assertFalse(Webhooks.verifySignature(BODY, SIGNATURE, ""));
        assertFalse(Webhooks.verifySignature((String) null, SIGNATURE, SECRET));
    }

    @Test
    void parsesTheEventEnvelope() {
        WebhookEvent event = Webhooks.parseEvent(BODY);
        assertEquals(WebhookEvent.JOIN_MEETING, event.getEventType());
        assertEquals("evt_1", event.getEventId());
        assertEquals("2026-12-22 10:00:00", event.getTimestamp());
        assertEquals("MH123", event.getData().get("meeting_id").getAsString());
        assertEquals("evt_1", event.getRaw().get("event_id").getAsString());
    }

    @Test
    void parseRejectsNonObjects() {
        assertThrows(MeetHourException.class, () -> Webhooks.parseEvent("not json"));
        assertThrows(MeetHourException.class, () -> Webhooks.parseEvent("[1]"));
    }
}
