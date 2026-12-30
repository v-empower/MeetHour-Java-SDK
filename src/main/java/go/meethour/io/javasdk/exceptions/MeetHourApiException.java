package go.meethour.io.javasdk.exceptions;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Thrown when the API answers with HTTP status 400 or above, or with HTTP 200 and
 * {@code "success": false} in the body.
 */
public class MeetHourApiException extends MeetHourException {
    private static final long serialVersionUID = 1L;

    private final int status;
    private final String code;
    private final transient JsonObject errors;
    private final String body;

    public MeetHourApiException(int status, String code, String message, JsonObject errors, String body) {
        super(message == null || message.isEmpty() ? "Meet Hour API request failed with HTTP " + status : message);
        this.status = status;
        this.code = code;
        this.errors = errors;
        this.body = body;
    }

    /** Builds the exception from an HTTP status and the raw response body. */
    public static MeetHourApiException fromResponse(int status, String body, JsonObject json) {
        String code = null;
        String message = null;
        JsonObject errors = null;
        if (json != null) {
            code = asString(json.get("code"));
            if (code == null) {
                code = asString(json.get("error")); // OAuth errors, e.g. "invalid_grant"
            }
            message = asString(json.get("error_description"));
            if (message == null) {
                message = asString(json.get("message"));
            }
            if (message == null) {
                message = asString(json.get("error"));
            }
            if (message == null && status < 400) {
                message = "Meet Hour API request failed: no access_token in the response";
            }
            JsonElement e = json.get("errors");
            if (e != null && e.isJsonObject()) {
                errors = e.getAsJsonObject();
            }
        }
        return new MeetHourApiException(status, code, message, errors, body);
    }

    private static String asString(JsonElement e) {
        if (e == null || e.isJsonNull()) {
            return null;
        }
        return e.isJsonPrimitive() ? e.getAsString() : e.toString();
    }

    /** HTTP status code of the response. */
    public int getStatus() {
        return status;
    }

    /** The {@code code} field of the response body, or {@code null}. */
    public String getCode() {
        return code;
    }

    /** Validation errors ({@code errors} field) keyed by field name, or {@code null}. */
    public JsonObject getErrors() {
        return errors;
    }

    /** The raw response body. */
    public String getBody() {
        return body;
    }
}
