package go.meethour.io.javasdk;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

/**
 * Builds a {@code multipart/form-data} body: the files, plus every other field as a form field.
 * Nested values use bracket notation ({@code questions[0][label]}), booleans are sent as 1/0 and
 * null as an empty value (which the API reads as null).
 */
final class Multipart {
    private static final SecureRandom RANDOM = new SecureRandom();

    private final String boundary;
    private final byte[] bytes;

    Multipart(JsonObject fields, Map<String, MeetHourFile> files) {
        byte[] token = new byte[12];
        RANDOM.nextBytes(token);
        StringBuilder hex = new StringBuilder();
        for (byte b : token) {
            hex.append(String.format("%02x", b));
        }
        this.boundary = "MeetHourFormBoundary" + hex;

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (String[] field : flatten(fields)) {
            write(out, "--" + boundary + "\r\n");
            write(out, "Content-Disposition: form-data; name=\"" + escape(field[0]) + "\"\r\n\r\n");
            write(out, field[1]);
            write(out, "\r\n");
        }
        for (Map.Entry<String, MeetHourFile> file : files.entrySet()) {
            MeetHourFile f = file.getValue();
            write(out, "--" + boundary + "\r\n");
            write(out, "Content-Disposition: form-data; name=\"" + escape(file.getKey()) + "\"; filename=\""
                    + escape(f.getFilename()) + "\"\r\n");
            write(out, "Content-Type: " + f.getContentType() + "\r\n\r\n");
            out.write(f.content(), 0, f.content().length);
            write(out, "\r\n");
        }
        write(out, "--" + boundary + "--\r\n");
        this.bytes = out.toByteArray();
    }

    String contentType() {
        return "multipart/form-data; boundary=" + boundary;
    }

    byte[] bytes() {
        return bytes;
    }

    /** Flattens a JSON object into form field name/value pairs using bracket notation. */
    static List<String[]> flatten(JsonObject fields) {
        List<String[]> out = new ArrayList<>();
        for (Map.Entry<String, JsonElement> e : fields.entrySet()) {
            flatten(e.getKey(), e.getValue(), out);
        }
        return out;
    }

    private static void flatten(String name, JsonElement value, List<String[]> out) {
        if (value == null || value.isJsonNull()) {
            out.add(new String[] {name, ""});
        } else if (value.isJsonObject()) {
            if (value.getAsJsonObject().size() == 0) {
                out.add(new String[] {name, ""});
            }
            for (Map.Entry<String, JsonElement> e : value.getAsJsonObject().entrySet()) {
                flatten(name + "[" + e.getKey() + "]", e.getValue(), out);
            }
        } else if (value.isJsonArray()) {
            if (value.getAsJsonArray().size() == 0) {
                out.add(new String[] {name, ""});
            }
            for (int i = 0; i < value.getAsJsonArray().size(); i++) {
                flatten(name + "[" + i + "]", value.getAsJsonArray().get(i), out);
            }
        } else {
            JsonPrimitive p = value.getAsJsonPrimitive();
            out.add(new String[] {name, p.isBoolean() ? (p.getAsBoolean() ? "1" : "0") : p.getAsString()});
        }
    }

    private static String escape(String s) {
        return s.replace("\r", "").replace("\n", "").replace("\"", "%22");
    }

    private static void write(ByteArrayOutputStream out, String s) {
        byte[] b = s.getBytes(StandardCharsets.UTF_8);
        out.write(b, 0, b.length);
    }
}
