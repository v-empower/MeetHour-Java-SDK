package go.meethour.io.javasdk.webhooks;

import com.google.gson.JsonObject;

/**
 * A webhook delivery: {@code event_type}, {@code event_id}, {@code timestamp} and {@code data}.
 * Known event types are {@link #JOIN_MEETING}, {@link #EXIT_MEETING} and {@link #SAVE_MEETING_RECORDING}.
 */
public final class WebhookEvent {
    public static final String JOIN_MEETING = "join_meeting";
    public static final String EXIT_MEETING = "exit_meeting";
    public static final String SAVE_MEETING_RECORDING = "save_meeting_recording";

    private final String eventType;
    private final String eventId;
    private final String timestamp;
    private final JsonObject data;
    private final JsonObject raw;

    WebhookEvent(String eventType, String eventId, String timestamp, JsonObject data, JsonObject raw) {
        this.eventType = eventType;
        this.eventId = eventId;
        this.timestamp = timestamp;
        this.data = data;
        this.raw = raw;
    }

    public String getEventType() {
        return eventType;
    }

    public String getEventId() {
        return eventId;
    }

    public String getTimestamp() {
        return timestamp;
    }

    /** The event's {@code data} object (empty when absent). */
    public JsonObject getData() {
        return data;
    }

    /** The whole decoded payload. */
    public JsonObject getRaw() {
        return raw;
    }
}
