package go.meethour.io.javasdk.webhooks;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import go.meethour.io.javasdk.exceptions.MeetHourException;

/**
 * Helpers for receiving Meet Hour webhooks.
 *
 * <p>Each delivery carries an {@code X-Signature} header: the lowercase hex HMAC-SHA256 of the
 * raw request body, keyed with the webhook's signing secret. Verify it against the body exactly
 * as received, before parsing.
 *
 * <pre>{@code
 * if (!Webhooks.verifySignature(rawBody, request.getHeader("X-Signature"), secret)) {
 *     response.setStatus(401);
 *     return;
 * }
 * WebhookEvent event = Webhooks.parseEvent(rawBody);
 * }</pre>
 */
public final class Webhooks {

    /** Name of the header that carries the signature. */
    public static final String SIGNATURE_HEADER = "X-Signature";

    private Webhooks() {
    }

    /** Lowercase hex HMAC-SHA256 of {@code rawBody} keyed with {@code secret}. */
    public static String computeSignature(byte[] rawBody, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(rawBody);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new MeetHourException("HMAC-SHA256 is not available", e);
        }
    }

    /** Lowercase hex HMAC-SHA256 of the UTF-8 bytes of {@code rawBody}. */
    public static String computeSignature(String rawBody, String secret) {
        return computeSignature(rawBody.getBytes(StandardCharsets.UTF_8), secret);
    }

    /**
     * Checks the {@code X-Signature} header against the raw body, in constant time.
     *
     * @return false when any argument is null or empty, or the signature does not match
     */
    public static boolean verifySignature(byte[] rawBody, String signature, String secret) {
        if (rawBody == null || signature == null || secret == null || secret.isEmpty()) {
            return false;
        }
        String given = signature.trim().toLowerCase(Locale.ROOT);
        if (given.startsWith("sha256=")) {
            given = given.substring("sha256=".length());
        }
        if (given.isEmpty()) {
            return false;
        }
        String expected = computeSignature(rawBody, secret);
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.US_ASCII),
                given.getBytes(StandardCharsets.US_ASCII));
    }

    /** As {@link #verifySignature(byte[], String, String)}, for a body read as a UTF-8 string. */
    public static boolean verifySignature(String rawBody, String signature, String secret) {
        if (rawBody == null) {
            return false;
        }
        return verifySignature(rawBody.getBytes(StandardCharsets.UTF_8), signature, secret);
    }

    /**
     * Decodes a webhook body.
     *
     * @throws MeetHourException when the body is not a JSON object
     */
    public static WebhookEvent parseEvent(String rawBody) {
        JsonObject o;
        try {
            JsonElement e = JsonParser.parseString(rawBody == null ? "" : rawBody);
            if (!e.isJsonObject()) {
                throw new MeetHourException("Webhook body is not a JSON object");
            }
            o = e.getAsJsonObject();
        } catch (JsonParseException e) {
            throw new MeetHourException("Webhook body is not valid JSON", e);
        }
        JsonElement data = o.get("data");
        return new WebhookEvent(str(o, "event_type"), str(o, "event_id"), str(o, "timestamp"),
                data != null && data.isJsonObject() ? data.getAsJsonObject() : new JsonObject(), o);
    }

    /** As {@link #parseEvent(String)}, for the raw UTF-8 bytes. */
    public static WebhookEvent parseEvent(byte[] rawBody) {
        return parseEvent(rawBody == null ? null : new String(rawBody, StandardCharsets.UTF_8));
    }

    private static String str(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e == null || e.isJsonNull() ? null : (e.isJsonPrimitive() ? e.getAsString() : e.toString());
    }
}
