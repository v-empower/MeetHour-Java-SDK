package go.meethour.io.javasdk;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** One public API endpoint, as listed in {@code spec/endpoints.json}. */
public final class Endpoint {
    private final String module;
    private final String name;
    private final String http;
    private final String path;
    private final boolean versioned;
    private final List<String> required;
    private final List<String> optional;
    private final boolean auth;
    private final List<String> multipart;
    private final String response;
    private final String pending;

    Endpoint(String module, String name, String http, String path, boolean versioned,
            String[] required, String[] optional, boolean auth) {
        this(module, name, http, path, versioned, required, optional, auth, new String[0], "json", null);
    }

    Endpoint(String module, String name, String http, String path, boolean versioned,
            String[] required, String[] optional, boolean auth, String[] multipart, String response,
            String pending) {
        this.module = module;
        this.name = name;
        this.http = http;
        this.path = path;
        this.versioned = versioned;
        this.required = Collections.unmodifiableList(Arrays.asList(required));
        this.optional = Collections.unmodifiableList(Arrays.asList(optional));
        this.auth = auth;
        this.multipart = Collections.unmodifiableList(Arrays.asList(multipart));
        this.response = response == null ? "json" : response;
        this.pending = pending;
    }

    public String getModule() {
        return module;
    }

    public String getName() {
        return name;
    }

    public String getHttp() {
        return http;
    }

    public String getPath() {
        return path;
    }

    public boolean isVersioned() {
        return versioned;
    }

    public List<String> getRequired() {
        return required;
    }

    public List<String> getOptional() {
        return optional;
    }

    public boolean isAuth() {
        return auth;
    }

    /** Fields that are uploaded as files ({@code multipart/form-data}). */
    public List<String> getMultipart() {
        return multipart;
    }

    /** {@code "json"} (decoded to a JsonObject) or {@code "text"} (returned as a String, e.g. CSV). */
    public String getResponse() {
        return response;
    }

    public boolean isTextResponse() {
        return "text".equals(response);
    }

    /** Non-null when the endpoint needs a portal release that is not deployed yet (e.g. "portal PR #1581"). */
    public String getPending() {
        return pending;
    }

    /** True when the endpoint takes the field, as required or optional. */
    public boolean accepts(String field) {
        return required.contains(field) || optional.contains(field);
    }
}
