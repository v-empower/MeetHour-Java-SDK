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

    Endpoint(String module, String name, String http, String path, boolean versioned,
            String[] required, String[] optional, boolean auth) {
        this.module = module;
        this.name = name;
        this.http = http;
        this.path = path;
        this.versioned = versioned;
        this.required = Collections.unmodifiableList(Arrays.asList(required));
        this.optional = Collections.unmodifiableList(Arrays.asList(optional));
        this.auth = auth;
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

    /** True when the endpoint takes the field, as required or optional. */
    public boolean accepts(String field) {
        return required.contains(field) || optional.contains(field);
    }
}
