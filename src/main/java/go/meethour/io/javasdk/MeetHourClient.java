package go.meethour.io.javasdk;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import go.meethour.io.javasdk.exceptions.MeetHourApiException;
import go.meethour.io.javasdk.exceptions.MeetHourException;
import go.meethour.io.javasdk.exceptions.MeetHourNetworkException;
import go.meethour.io.javasdk.exceptions.MeetHourValidationException;
import go.meethour.io.javasdk.http.HttpTransport;
import go.meethour.io.javasdk.http.HttpTransports;
import go.meethour.io.javasdk.services.AccountService;
import go.meethour.io.javasdk.services.AnalyticsService;
import go.meethour.io.javasdk.services.AuthService;
import go.meethour.io.javasdk.services.ContactsService;
import go.meethour.io.javasdk.services.HostsService;
import go.meethour.io.javasdk.services.MeetingsService;
import go.meethour.io.javasdk.services.NotificationsService;
import go.meethour.io.javasdk.services.RecordingsService;
import go.meethour.io.javasdk.services.StorageService;
import go.meethour.io.javasdk.services.SubscriptionsService;
import go.meethour.io.javasdk.services.UtilityService;
import go.meethour.io.javasdk.services.WebinarsService;

/**
 * Client for the Meet Hour REST API (v1.2).
 *
 * <pre>{@code
 * MeetHourClient client = MeetHourClient.builder()
 *         .clientId("...")
 *         .clientSecret("...")
 *         .build();
 * client.login("user@example.com", "password");
 * JsonObject meeting = client.meetings().scheduleMeeting(Map.of(...));
 * }</pre>
 *
 * <p>Every endpoint is reachable through its module ({@code client.meetings().scheduleMeeting(...)})
 * and flat on the client ({@code client.scheduleMeeting(...)}). Parameters can be a {@link Map},
 * a Gson {@link JsonObject}, a JSON string, one of the SDK's request type classes, or any object
 * Gson can serialise. Required fields are checked before the request is sent; extra keys are sent
 * as they are.
 *
 * <p>All configuration and tokens live on the instance, so several clients with different
 * accounts or base URLs can be used side by side. The client is safe to share between threads.
 */
public final class MeetHourClient {

    /** SDK version, sent in the {@code User-Agent} header. */
    public static final String VERSION = "1.1.0";
    public static final String DEFAULT_BASE_URL = "https://api.meethour.io";
    public static final String DEFAULT_API_VERSION = "v1.2";
    /** Default connect and request timeout: 30 seconds. */
    public static final long DEFAULT_TIMEOUT_MILLIS = 30_000L;

    private static final Gson GSON = new Gson();
    /** For Map parameters: a null put in a Map is sent as null (e.g. {@code "price": null} to make a webinar free). */
    private static final Gson GSON_NULLS = new com.google.gson.GsonBuilder().serializeNulls().create();

    /** Endpoints whose {@code contact_id} is a list of contact ids. */
    private static final java.util.Set<String> CONTACT_ID_LISTS = Collections.unmodifiableSet(
            new HashSet<String>(Arrays.asList("addContactsToGroup", "removeContactsFromGroup")));

    private final String baseUrl;
    private final String apiVersion;
    private final long timeoutMillis;
    private final HttpTransport transport;
    private final String clientId;
    private final String clientSecret;
    private final String userAgent;

    private volatile String accessToken;
    private volatile String refreshToken;
    private final Object refreshLock = new Object();

    private final AuthService auth;
    private final AccountService account;
    private final AnalyticsService analytics;
    private final ContactsService contacts;
    private final HostsService hosts;
    private final MeetingsService meetings;
    private final NotificationsService notifications;
    private final RecordingsService recordings;
    private final StorageService storage;
    private final SubscriptionsService subscriptions;
    private final UtilityService utility;
    private final WebinarsService webinars;

    private MeetHourClient(Builder b) {
        String url = isBlank(b.baseUrl) ? DEFAULT_BASE_URL : b.baseUrl.trim();
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        this.baseUrl = url;
        this.apiVersion = isBlank(b.apiVersion) ? DEFAULT_API_VERSION : b.apiVersion.trim();
        this.timeoutMillis = b.timeoutMillis > 0 ? b.timeoutMillis : DEFAULT_TIMEOUT_MILLIS;
        this.transport = b.transport != null ? b.transport : HttpTransports.defaultTransport(this.timeoutMillis);
        this.clientId = emptyToNull(b.clientId);
        this.clientSecret = emptyToNull(b.clientSecret);
        this.accessToken = emptyToNull(b.accessToken);
        this.refreshToken = emptyToNull(b.refreshToken);
        this.userAgent = "meethour-java-sdk/" + VERSION;

        this.auth = new AuthService(this);
        this.account = new AccountService(this);
        this.analytics = new AnalyticsService(this);
        this.contacts = new ContactsService(this);
        this.hosts = new HostsService(this);
        this.meetings = new MeetingsService(this);
        this.notifications = new NotificationsService(this);
        this.recordings = new RecordingsService(this);
        this.storage = new StorageService(this);
        this.subscriptions = new SubscriptionsService(this);
        this.utility = new UtilityService(this);
        this.webinars = new WebinarsService(this);
    }

    public static Builder builder() {
        return new Builder();
    }

    // ------------------------------------------------------------------ modules

    public AuthService auth() {
        return auth;
    }

    public AccountService account() {
        return account;
    }

    public AnalyticsService analytics() {
        return analytics;
    }

    public ContactsService contacts() {
        return contacts;
    }

    public HostsService hosts() {
        return hosts;
    }

    public MeetingsService meetings() {
        return meetings;
    }

    public NotificationsService notifications() {
        return notifications;
    }

    public RecordingsService recordings() {
        return recordings;
    }

    public StorageService storage() {
        return storage;
    }

    public SubscriptionsService subscriptions() {
        return subscriptions;
    }

    public UtilityService utility() {
        return utility;
    }

    public WebinarsService webinars() {
        return webinars;
    }

    // ------------------------------------------------------------------ state

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getApiVersion() {
        return apiVersion;
    }

    /** Connect and request timeout. Needs Android API 26; use {@link #getTimeoutMillis()} on older Android. */
    @JvmOnly
    public Duration getTimeout() {
        return Duration.ofMillis(timeoutMillis);
    }

    /** Connect and request timeout in milliseconds. */
    public long getTimeoutMillis() {
        return timeoutMillis;
    }

    /** The HTTP transport this client sends requests with. */
    public HttpTransport getTransport() {
        return transport;
    }

    public String getClientId() {
        return clientId;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = emptyToNull(accessToken);
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = emptyToNull(refreshToken);
    }

    // ------------------------------------------------------------------ convenience

    /**
     * Logs in with the password grant, using the client id and secret given to the builder, and
     * stores the returned access and refresh tokens on this client.
     */
    public JsonObject login(String username, String password) {
        return auth.login(username, password);
    }

    /** Exchanges the stored refresh token for a new access token and stores it. */
    public JsonObject refreshToken() {
        return auth.refreshToken();
    }

    /** Sends the password reset e-mail ({@code POST /api/v1.2/forgotpassword}). */
    public JsonObject forgotPassword(String email) {
        return auth.forgotPassword(email);
    }

    // ------------------------------------------------------------------ core

    /** Full URL an endpoint is sent to. */
    public String urlFor(Endpoint endpoint) {
        if (endpoint.isVersioned()) {
            return baseUrl + "/api/" + apiVersion + "/" + endpoint.getPath();
        }
        return baseUrl + "/" + endpoint.getPath();
    }

    /**
     * Calls an endpoint by its catalogue name (as in {@code spec/endpoints.json}).
     *
     * @param name   catalogue name, e.g. {@code "scheduleMeeting"}
     * @param params request fields (Map, JsonObject, JSON string, request type object or POJO); may be null
     * @return the decoded JSON response
     * @throws MeetHourValidationException when required fields are missing
     * @throws MeetHourApiException        on HTTP status 400 or above, or {@code "success": false}
     * @throws MeetHourNetworkException    when the request could not be completed
     */
    public JsonObject call(String name, Object params) {
        Endpoint endpoint = endpoint(name);
        if (endpoint.isTextResponse()) {
            throw new IllegalArgumentException(name + " returns text, not JSON: use callText(\"" + name + "\", ...)");
        }
        Payload payload = prepare(endpoint, params);
        JsonObject result = execute(endpoint, payload, true);
        if ("login".equals(name) || "refreshToken".equals(name)) {
            storeTokens(result);
        }
        return result;
    }

    /**
     * Calls an endpoint whose response is not JSON (catalogue {@code "response": "text"}, such as
     * {@code exportRegistrants}, which returns CSV) and returns the body as it was received.
     *
     * @throws MeetHourApiException on HTTP status 400 or above, or a JSON body with {@code "success": false}
     */
    public String callText(String name, Object params) {
        Endpoint endpoint = endpoint(name);
        Payload payload = prepare(endpoint, params);
        HttpTransport.Response response = sendWithRefresh(endpoint, payload, true);
        int status = response.statusCode();
        String raw = response.bodyAsString();
        String trimmed = raw.trim();
        JsonObject json = trimmed.startsWith("{") ? parse(trimmed) : null;
        if (status >= 400) {
            throw MeetHourApiException.fromResponse(status, raw, json);
        }
        if (json != null && isFailure(json)) {
            throw MeetHourApiException.fromResponse(status, raw, json);
        }
        return raw;
    }

    private static Endpoint endpoint(String name) {
        Endpoint endpoint = Endpoints.get(name);
        if (endpoint == null) {
            throw new IllegalArgumentException("Unknown Meet Hour endpoint: " + name);
        }
        return endpoint;
    }

    /** JSON fields plus the files given for the endpoint's multipart fields. */
    private static final class Payload {
        final JsonObject body;
        final Map<String, MeetHourFile> files;

        Payload(JsonObject body, Map<String, MeetHourFile> files) {
            this.body = body;
            this.files = files;
        }
    }

    private Payload prepare(Endpoint endpoint, Object params) {
        Map<String, MeetHourFile> files = new LinkedHashMap<>();
        Object rest = params;
        if (params instanceof Map && !endpoint.getMultipart().isEmpty()) {
            Map<String, Object> copy = new LinkedHashMap<>();
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) params).entrySet()) {
                String key = String.valueOf(entry.getKey());
                MeetHourFile file = endpoint.getMultipart().contains(key) ? MeetHourFile.from(entry.getValue()) : null;
                if (file != null) {
                    files.put(key, file);
                } else {
                    copy.put(key, entry.getValue());
                }
            }
            rest = copy;
        }
        JsonObject body = toJsonObject(rest);
        fillDefaults(endpoint, body);
        validate(endpoint, body, files.keySet());
        return new Payload(body, files);
    }

    private void fillDefaults(Endpoint endpoint, JsonObject body) {
        // Fields the API expects as arrays; a single value is wrapped for compatibility.
        if (endpoint.accepts("weeklyWeekDays")) {
            wrapInArray(body, "weeklyWeekDays");
        }
        if (CONTACT_ID_LISTS.contains(endpoint.getName())) {
            wrapInArray(body, "contact_id");
        }
        if (endpoint.accepts("client_id") && clientId != null && isMissing(body, "client_id")) {
            body.addProperty("client_id", clientId);
        }
        if (endpoint.accepts("client_secret") && clientSecret != null && isMissing(body, "client_secret")) {
            body.addProperty("client_secret", clientSecret);
        }
        if ("login".equals(endpoint.getName()) && isMissing(body, "grant_type")) {
            body.addProperty("grant_type", "password");
        }
        if ("refreshToken".equals(endpoint.getName())) {
            if (isMissing(body, "grant_type")) {
                body.addProperty("grant_type", "refresh_token");
            }
            String stored = refreshToken;
            if (stored != null && isMissing(body, "refresh_token")) {
                body.addProperty("refresh_token", stored);
            }
        }
    }

    private static void wrapInArray(JsonObject body, String field) {
        JsonElement value = body.get(field);
        if (value != null && value.isJsonPrimitive()) {
            JsonArray array = new JsonArray();
            array.add(value);
            body.add(field, array);
        }
    }

    private static void validate(Endpoint endpoint, JsonObject body, java.util.Set<String> files) {
        List<String> missing = new ArrayList<>();
        for (String field : endpoint.getRequired()) {
            if (!files.contains(field) && isMissing(body, field)) {
                missing.add(field);
            }
        }
        if (!missing.isEmpty()) {
            throw new MeetHourValidationException(endpoint.getName(), missing);
        }
    }

    private static boolean isMissing(JsonObject body, String field) {
        JsonElement e = body.get(field);
        if (e == null || e.isJsonNull()) {
            return true;
        }
        return e.isJsonPrimitive() && e.getAsJsonPrimitive().isString() && e.getAsString().isEmpty();
    }

    /** Sends the request; on HTTP 401 with refresh credentials, refreshes the token once and sends it again. */
    private HttpTransport.Response sendWithRefresh(Endpoint endpoint, Payload payload, boolean mayRefresh) {
        String tokenUsed = accessToken;
        HttpTransport.Response response = send(endpoint, payload, tokenUsed);
        if (response.statusCode() == 401 && mayRefresh && endpoint.isAuth() && canRefresh()) {
            refreshAfter401(tokenUsed);
            return sendWithRefresh(endpoint, payload, false);
        }
        return response;
    }

    private static boolean isFailure(JsonObject json) {
        JsonElement success = json.get("success");
        return success != null && success.isJsonPrimitive() && success.getAsJsonPrimitive().isBoolean()
                && !success.getAsBoolean();
    }

    private JsonObject execute(Endpoint endpoint, Payload payload, boolean mayRefresh) {
        HttpTransport.Response response = sendWithRefresh(endpoint, payload, mayRefresh);
        int status = response.statusCode();
        String raw = response.bodyAsString();

        JsonObject json = parse(raw);
        if (status >= 400) {
            throw MeetHourApiException.fromResponse(status, raw, json);
        }
        if (json == null) {
            throw new MeetHourApiException(status, null, "Response is not valid JSON", null, raw);
        }
        if (isFailure(json)) {
            throw MeetHourApiException.fromResponse(status, raw, json);
        }
        // oauth/token answers wrong credentials with HTTP 200 and {"error": ...} but no token.
        if (isTokenEndpoint(endpoint) && stringField(json, "access_token") == null) {
            throw MeetHourApiException.fromResponse(status, raw, json);
        }
        return json;
    }

    private static boolean isTokenEndpoint(Endpoint endpoint) {
        return "login".equals(endpoint.getName()) || "refreshToken".equals(endpoint.getName());
    }

    private boolean canRefresh() {
        return refreshToken != null && clientId != null && clientSecret != null;
    }

    private void refreshAfter401(String tokenUsed) {
        synchronized (refreshLock) {
            // Another thread may already have refreshed while this one waited.
            if (!Objects.equals(tokenUsed, accessToken) && accessToken != null) {
                return;
            }
            JsonObject body = new JsonObject();
            body.addProperty("grant_type", "refresh_token");
            body.addProperty("client_id", clientId);
            body.addProperty("client_secret", clientSecret);
            body.addProperty("refresh_token", refreshToken);
            storeTokens(execute(Endpoints.get("refreshToken"), new Payload(body, Collections.<String, MeetHourFile>emptyMap()), false));
        }
    }

    private void storeTokens(JsonObject result) {
        String access = stringField(result, "access_token");
        if (access != null) {
            accessToken = access;
        }
        String refresh = stringField(result, "refresh_token");
        if (refresh != null) {
            refreshToken = refresh;
        }
    }

    private HttpTransport.Response send(Endpoint endpoint, Payload payload, String token) {
        String url = urlFor(endpoint);
        JsonObject body = payload.body;
        String method = endpoint.getHttp().toUpperCase(java.util.Locale.ROOT);
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Accept", endpoint.isTextResponse() ? "text/csv, text/plain, application/json" : "application/json");
        headers.put("User-Agent", userAgent);
        byte[] content = null;
        if ("GET".equals(method)) {
            String query = toQuery(body);
            if (!query.isEmpty()) {
                url = url + "?" + query;
            }
        } else if (!payload.files.isEmpty()) {
            Multipart multipart = new Multipart(body, payload.files);
            headers.put("Content-Type", multipart.contentType());
            content = multipart.bytes();
        } else {
            headers.put("Content-Type", "application/json");
            content = GSON_NULLS.toJson(body).getBytes(StandardCharsets.UTF_8);
        }
        if (endpoint.isAuth() && token != null) {
            headers.put("Authorization", "Bearer " + token);
        }
        try {
            return transport.execute(new HttpTransport.Request(method, url, headers, content, timeoutMillis));
        } catch (java.io.InterruptedIOException e) {
            if (Thread.currentThread().isInterrupted()) {
                throw new MeetHourNetworkException("Request to " + url + " was interrupted", e);
            }
            throw new MeetHourNetworkException("Request to " + url + " failed: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new MeetHourNetworkException("Request to " + url + " failed: " + e.getMessage(), e);
        }
    }

    private static String toQuery(JsonObject body) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, JsonElement> entry : body.entrySet()) {
            JsonElement v = entry.getValue();
            if (v == null || v.isJsonNull()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append('&');
            }
            sb.append(encode(entry.getKey())).append('=')
                    .append(encode(v.isJsonPrimitive() ? v.getAsString() : v.toString()));
        }
        return sb.toString();
    }

    private static String encode(String s) {
        try {
            return URLEncoder.encode(s, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /** Parses a response body; non-object JSON is wrapped as {@code {"data": ...}}; invalid JSON gives null. */
    private static JsonObject parse(String raw) {
        if (isBlank(raw)) {
            return new JsonObject();
        }
        try {
            JsonElement e = JsonParser.parseString(raw);
            if (e.isJsonObject()) {
                return e.getAsJsonObject();
            }
            JsonObject wrapped = new JsonObject();
            wrapped.add("data", e);
            return wrapped;
        } catch (JsonParseException e) {
            return null;
        }
    }

    /** Turns the accepted parameter shapes into a JSON object (always a fresh copy). */
    static JsonObject toJsonObject(Object params) {
        if (params == null) {
            return new JsonObject();
        }
        if (params instanceof JsonObject) {
            return ((JsonObject) params).deepCopy();
        }
        if (params instanceof JsonElement) {
            throw new IllegalArgumentException("Parameters must be a JSON object");
        }
        if (params instanceof CharSequence) {
            String s = params.toString();
            if (isBlank(s)) {
                return new JsonObject();
            }
            try {
                JsonElement e = JsonParser.parseString(s);
                if (e.isJsonObject()) {
                    return e.getAsJsonObject();
                }
            } catch (JsonParseException ignored) {
                // fall through
            }
            throw new IllegalArgumentException("Parameters string must be a JSON object");
        }
        if (params instanceof Map) {
            JsonElement tree = GSON_NULLS.toJsonTree(params);
            if (!tree.isJsonObject()) {
                throw new IllegalArgumentException("Parameters must serialise to a JSON object");
            }
            return tree.getAsJsonObject();
        }
        String prepared = legacyPrepare(params);
        if (prepared != null) {
            return toJsonObject(prepared);
        }
        JsonElement tree = GSON.toJsonTree(params);
        if (!tree.isJsonObject()) {
            throw new IllegalArgumentException("Parameters must serialise to a JSON object");
        }
        return tree.getAsJsonObject();
    }

    /** The 1.0.x request types expose {@code String prepare()}; use it so their field mapping is kept. */
    private static String legacyPrepare(Object params) {
        if (params instanceof Map) {
            return null;
        }
        try {
            Method m = params.getClass().getMethod("prepare");
            if (m.getReturnType() == String.class && Modifier.isPublic(m.getModifiers())) {
                return (String) m.invoke(params);
            }
        } catch (NoSuchMethodException e) {
            return null;
        } catch (ReflectiveOperationException e) {
            throw new MeetHourException("Could not prepare request from " + params.getClass().getName(), e);
        }
        return null;
    }

    private static String stringField(JsonObject o, String field) {
        if (o == null) {
            return null;
        }
        JsonElement e = o.get(field);
        if (e instanceof JsonPrimitive && !e.getAsString().isEmpty()) {
            return e.getAsString();
        }
        return null;
    }

    private static String emptyToNull(String s) {
        return s == null || s.isEmpty() ? null : s;
    }

    // ------------------------------------------------------------------ builder

    /** Builder for {@link MeetHourClient}. */
    public static final class Builder {
        private String baseUrl;
        private String apiVersion;
        private long timeoutMillis;
        private String accessToken;
        private String refreshToken;
        private String clientId;
        private String clientSecret;
        private HttpTransport transport;

        private Builder() {
        }

        /** API host, default {@value MeetHourClient#DEFAULT_BASE_URL}. */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /** API version path segment, default {@value MeetHourClient#DEFAULT_API_VERSION}. */
        public Builder apiVersion(String apiVersion) {
            this.apiVersion = apiVersion;
            return this;
        }

        /**
         * Connect and request timeout, default 30 seconds. Needs Android API 26; use
         * {@link #timeoutMillis(long)} on older Android.
         */
        @JvmOnly
        public Builder timeout(Duration timeout) {
            this.timeoutMillis = timeout == null ? 0 : timeout.toMillis();
            return this;
        }

        /** Connect and request timeout in milliseconds, default 30000. */
        public Builder timeoutMillis(long timeoutMillis) {
            this.timeoutMillis = timeoutMillis;
            return this;
        }

        /** An access token obtained earlier. */
        public Builder accessToken(String accessToken) {
            this.accessToken = accessToken;
            return this;
        }

        /** A refresh token; with the client credentials it enables one automatic refresh on HTTP 401. */
        public Builder refreshToken(String refreshToken) {
            this.refreshToken = refreshToken;
            return this;
        }

        /** Developer client id, used for login, refresh and forgot password. */
        public Builder clientId(String clientId) {
            this.clientId = clientId;
            return this;
        }

        /** Developer client secret, used for login, refresh and forgot password. */
        public Builder clientSecret(String clientSecret) {
            this.clientSecret = clientSecret;
            return this;
        }

        /**
         * HTTP transport to send requests with. Default: {@code java.net.http} when it exists, otherwise
         * {@code HttpURLConnection} (Android). Pass {@code new JdkHttpTransport(httpClient)} to use your
         * own {@code java.net.http.HttpClient}, {@code new UrlConnectionTransport()} to force
         * {@code HttpURLConnection}, or your own {@link HttpTransport}.
         */
        public Builder transport(HttpTransport transport) {
            this.transport = transport;
            return this;
        }

        public MeetHourClient build() {
            return new MeetHourClient(this);
        }
    }

    // ------------------------------------------------------------------ flat methods
    // BEGIN GENERATED FLAT METHODS

    /**
     * POST {@code /oauth/token} (no access token needed).
     * <p>Required: {@code client_id}, {@code client_secret}, {@code username}, {@code password}.<br>Optional: {@code grant_type}, {@code scope}.
     */
    public JsonObject login(Map<String, ?> params) {
        return call("login", params);
    }

    /**
     * POST {@code /oauth/token} (no access token needed).
     * <p>Required: {@code client_id}, {@code client_secret}, {@code username}, {@code password}.<br>Optional: {@code grant_type}, {@code scope}.
     */
    public JsonObject login(Object request) {
        return call("login", request);
    }

    /**
     * POST {@code /oauth/token} (no access token needed).
     * <p>Required: {@code client_id}, {@code client_secret}, {@code refresh_token}.<br>Optional: {@code grant_type}, {@code scope}.
     */
    public JsonObject refreshToken(Map<String, ?> params) {
        return call("refreshToken", params);
    }

    /**
     * POST {@code /oauth/token} (no access token needed).
     * <p>Required: {@code client_id}, {@code client_secret}, {@code refresh_token}.<br>Optional: {@code grant_type}, {@code scope}.
     */
    public JsonObject refreshToken(Object request) {
        return call("refreshToken", request);
    }

    /**
     * POST {@code /api/{apiVersion}/getjwt}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code app_user_email}, {@code app_user_id}, {@code app_user_name}, {@code config}, {@code contact_id}, {@code is_host}, {@code role}, {@code ui_config}.
     */
    public JsonObject generateJwt(Map<String, ?> params) {
        return call("generateJwt", params);
    }

    /**
     * POST {@code /api/{apiVersion}/getjwt}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code app_user_email}, {@code app_user_id}, {@code app_user_name}, {@code config}, {@code contact_id}, {@code is_host}, {@code role}, {@code ui_config}.
     */
    public JsonObject generateJwt(Object request) {
        return call("generateJwt", request);
    }

    /**
     * POST {@code /api/{apiVersion}/forgotpassword} (no access token needed).
     * <p>Required: {@code client_id}, {@code client_secret}, {@code email}.<br>Optional: none.
     */
    public JsonObject forgotPassword(Map<String, ?> params) {
        return call("forgotPassword", params);
    }

    /**
     * POST {@code /api/{apiVersion}/forgotpassword} (no access token needed).
     * <p>Required: {@code client_id}, {@code client_secret}, {@code email}.<br>Optional: none.
     */
    public JsonObject forgotPassword(Object request) {
        return call("forgotPassword", request);
    }

    /**
     * GET {@code /api/{apiVersion}/userdetails}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getUserDetailsFromToken(Map<String, ?> params) {
        return call("getUserDetailsFromToken", params);
    }

    /**
     * GET {@code /api/{apiVersion}/userdetails}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getUserDetailsFromToken(Object request) {
        return call("getUserDetailsFromToken", request);
    }

    /**
     * GET {@code /api/{apiVersion}/userdetails}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getUserDetailsFromToken() {
        return call("getUserDetailsFromToken", null);
    }

    /**
     * POST {@code /api/{apiVersion}/getCountrylist}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getCountries(Map<String, ?> params) {
        return call("getCountries", params);
    }

    /**
     * POST {@code /api/{apiVersion}/getCountrylist}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getCountries(Object request) {
        return call("getCountries", request);
    }

    /**
     * POST {@code /api/{apiVersion}/getCountrylist}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getCountries() {
        return call("getCountries", null);
    }

    /**
     * POST {@code /api/{apiVersion}/getTimezone}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getTimezones(Map<String, ?> params) {
        return call("getTimezones", params);
    }

    /**
     * POST {@code /api/{apiVersion}/getTimezone}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getTimezones(Object request) {
        return call("getTimezones", request);
    }

    /**
     * POST {@code /api/{apiVersion}/getTimezone}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getTimezones() {
        return call("getTimezones", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/dashboard}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code isEmailVerified}, {@code isEnabledForEmailVerification}, {@code isEnabledForSmsVerification}, {@code isEnabledForVerification}, {@code isSMSVerified}, {@code isSkipEnabledForEmailVerification}, {@code isSkipEnabledForSmsVerification}, {@code isSkipEnabledForVerification}, {@code max_livestreams_allowed}, {@code notifications_count}, {@code personal_meeting}, {@code summary_report}, {@code total_user_contacts}, {@code total_user_recordings}.
     */
    public JsonObject getDashboard(Map<String, ?> params) {
        return call("getDashboard", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/dashboard}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code isEmailVerified}, {@code isEnabledForEmailVerification}, {@code isEnabledForSmsVerification}, {@code isEnabledForVerification}, {@code isSMSVerified}, {@code isSkipEnabledForEmailVerification}, {@code isSkipEnabledForSmsVerification}, {@code isSkipEnabledForVerification}, {@code max_livestreams_allowed}, {@code notifications_count}, {@code personal_meeting}, {@code summary_report}, {@code total_user_contacts}, {@code total_user_recordings}.
     */
    public JsonObject getDashboard(Object request) {
        return call("getDashboard", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/dashboard}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code isEmailVerified}, {@code isEnabledForEmailVerification}, {@code isEnabledForSmsVerification}, {@code isEnabledForVerification}, {@code isSMSVerified}, {@code isSkipEnabledForEmailVerification}, {@code isSkipEnabledForSmsVerification}, {@code isSkipEnabledForVerification}, {@code max_livestreams_allowed}, {@code notifications_count}, {@code personal_meeting}, {@code summary_report}, {@code total_user_contacts}, {@code total_user_recordings}.
     */
    public JsonObject getDashboard() {
        return call("getDashboard", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/changepassword}.
     * <p>Required: {@code connewpwd}, {@code cpwd}, {@code newpwd}.<br>Optional: none.
     */
    public JsonObject changePassword(Map<String, ?> params) {
        return call("changePassword", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/changepassword}.
     * <p>Required: {@code connewpwd}, {@code cpwd}, {@code newpwd}.<br>Optional: none.
     */
    public JsonObject changePassword(Object request) {
        return call("changePassword", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/editprofile}.
     * <p>Required: {@code email}, {@code mobile}, {@code name}.<br>Optional: {@code country}, {@code country_code}, {@code gender}, {@code organization}, {@code picture}, {@code timezone}.
     */
    public JsonObject editProfile(Map<String, ?> params) {
        return call("editProfile", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/editprofile}.
     * <p>Required: {@code email}, {@code mobile}, {@code name}.<br>Optional: {@code country}, {@code country_code}, {@code gender}, {@code organization}, {@code picture}, {@code timezone}.
     */
    public JsonObject editProfile(Object request) {
        return call("editProfile", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addcontact}.
     * <p>Required: {@code email}, {@code firstname}.<br>Optional: {@code country_code}, {@code image}, {@code is_show_portal}, {@code lastname}, {@code phone}, {@code subscription_id}.
     */
    public JsonObject addContact(Map<String, ?> params) {
        return call("addContact", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addcontact}.
     * <p>Required: {@code email}, {@code firstname}.<br>Optional: {@code country_code}, {@code image}, {@code is_show_portal}, {@code lastname}, {@code phone}, {@code subscription_id}.
     */
    public JsonObject addContact(Object request) {
        return call("addContact", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/editcontact}.
     * <p>Required: {@code contact_id}, {@code email}, {@code firstname}.<br>Optional: {@code country_code}, {@code image}, {@code is_show_portal}, {@code lastname}, {@code phone}.
     */
    public JsonObject editContact(Map<String, ?> params) {
        return call("editContact", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/editcontact}.
     * <p>Required: {@code contact_id}, {@code email}, {@code firstname}.<br>Optional: {@code country_code}, {@code image}, {@code is_show_portal}, {@code lastname}, {@code phone}.
     */
    public JsonObject editContact(Object request) {
        return call("editContact", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/deletecontact}.
     * <p>Required: {@code contact_id}.<br>Optional: {@code subscription_id}.
     */
    public JsonObject deleteContact(Map<String, ?> params) {
        return call("deleteContact", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/deletecontact}.
     * <p>Required: {@code contact_id}.<br>Optional: {@code subscription_id}.
     */
    public JsonObject deleteContact(Object request) {
        return call("deleteContact", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addgroup}.
     * <p>Required: {@code name}.<br>Optional: {@code description}, {@code image}, {@code subscription_id}.
     */
    public JsonObject addGroup(Map<String, ?> params) {
        return call("addGroup", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addgroup}.
     * <p>Required: {@code name}.<br>Optional: {@code description}, {@code image}, {@code subscription_id}.
     */
    public JsonObject addGroup(Object request) {
        return call("addGroup", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/editgroup}.
     * <p>Required: {@code group_id}, {@code name}.<br>Optional: {@code description}, {@code image}.
     */
    public JsonObject editGroup(Map<String, ?> params) {
        return call("editGroup", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/editgroup}.
     * <p>Required: {@code group_id}, {@code name}.<br>Optional: {@code description}, {@code image}.
     */
    public JsonObject editGroup(Object request) {
        return call("editGroup", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/deletegroup}.
     * <p>Required: {@code group_id}.<br>Optional: none.
     */
    public JsonObject deleteGroup(Map<String, ?> params) {
        return call("deleteGroup", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/deletegroup}.
     * <p>Required: {@code group_id}.<br>Optional: none.
     */
    public JsonObject deleteGroup(Object request) {
        return call("deleteGroup", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/groups}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}.
     */
    public JsonObject listGroups(Map<String, ?> params) {
        return call("listGroups", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/groups}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}.
     */
    public JsonObject listGroups(Object request) {
        return call("listGroups", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/groups}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}.
     */
    public JsonObject listGroups() {
        return call("listGroups", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/contacts}.
     * <p>Required: none.<br>Optional: {@code exclude_hosts}, {@code filter_by_subscription_id}, {@code from_user_id}, {@code group_id}, {@code limit}, {@code page}.
     */
    public JsonObject listContacts(Map<String, ?> params) {
        return call("listContacts", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/contacts}.
     * <p>Required: none.<br>Optional: {@code exclude_hosts}, {@code filter_by_subscription_id}, {@code from_user_id}, {@code group_id}, {@code limit}, {@code page}.
     */
    public JsonObject listContacts(Object request) {
        return call("listContacts", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/contacts}.
     * <p>Required: none.<br>Optional: {@code exclude_hosts}, {@code filter_by_subscription_id}, {@code from_user_id}, {@code group_id}, {@code limit}, {@code page}.
     */
    public JsonObject listContacts() {
        return call("listContacts", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addcontacttogroup}.
     * <p>Required: {@code contact_id}, {@code group_id}.<br>Optional: none.
     */
    public JsonObject addContactToGroup(Map<String, ?> params) {
        return call("addContactToGroup", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addcontacttogroup}.
     * <p>Required: {@code contact_id}, {@code group_id}.<br>Optional: none.
     */
    public JsonObject addContactToGroup(Object request) {
        return call("addContactToGroup", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/groupcontacts}.
     * <p>Required: {@code group_id}.<br>Optional: {@code include_contacts}, {@code limit}, {@code page}.
     */
    public JsonObject listGroupContacts(Map<String, ?> params) {
        return call("listGroupContacts", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/groupcontacts}.
     * <p>Required: {@code group_id}.<br>Optional: {@code include_contacts}, {@code limit}, {@code page}.
     */
    public JsonObject listGroupContacts(Object request) {
        return call("listGroupContacts", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addhost}.
     * <p>Required: {@code subscription_id}, {@code usercontact_id}.<br>Optional: none.
     */
    public JsonObject addHost(Map<String, ?> params) {
        return call("addHost", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addhost}.
     * <p>Required: {@code subscription_id}, {@code usercontact_id}.<br>Optional: none.
     */
    public JsonObject addHost(Object request) {
        return call("addHost", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/edithost}.
     * <p>Required: {@code host_id}, {@code usercontact_id}.<br>Optional: none.
     */
    public JsonObject editHost(Map<String, ?> params) {
        return call("editHost", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/edithost}.
     * <p>Required: {@code host_id}, {@code usercontact_id}.<br>Optional: none.
     */
    public JsonObject editHost(Object request) {
        return call("editHost", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/deletehost}.
     * <p>Required: {@code host_id}.<br>Optional: none.
     */
    public JsonObject deleteHost(Map<String, ?> params) {
        return call("deleteHost", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/deletehost}.
     * <p>Required: {@code host_id}.<br>Optional: none.
     */
    public JsonObject deleteHost(Object request) {
        return call("deleteHost", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/hosts}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listHosts(Map<String, ?> params) {
        return call("listHosts", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/hosts}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listHosts(Object request) {
        return call("listHosts", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/hosts}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listHosts() {
        return call("listHosts", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/hostpermissions}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listHostPermissions(Map<String, ?> params) {
        return call("listHostPermissions", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/hostpermissions}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listHostPermissions(Object request) {
        return call("listHostPermissions", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/hostpermissions}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listHostPermissions() {
        return call("listHostPermissions", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/savehostpermissions}.
     * <p>Required: {@code host_id}.<br>Optional: {@code config_settings}, {@code create_contact}, {@code developer_settings}, {@code get_all_analytics}, {@code get_all_contacts}, {@code get_all_invoices}, {@code get_all_recordings}, {@code get_own_analytics}, {@code get_own_contacts}, {@code get_own_invoice}, {@code get_own_recordings}, {@code theme_settings}, {@code ui_settings}.
     */
    public JsonObject saveHostPermissions(Map<String, ?> params) {
        return call("saveHostPermissions", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/savehostpermissions}.
     * <p>Required: {@code host_id}.<br>Optional: {@code config_settings}, {@code create_contact}, {@code developer_settings}, {@code get_all_analytics}, {@code get_all_contacts}, {@code get_all_invoices}, {@code get_all_recordings}, {@code get_own_analytics}, {@code get_own_contacts}, {@code get_own_invoice}, {@code get_own_recordings}, {@code theme_settings}, {@code ui_settings}.
     */
    public JsonObject saveHostPermissions(Object request) {
        return call("saveHostPermissions", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/gethostpermissions}.
     * <p>Required: {@code host_id}.<br>Optional: none.
     */
    public JsonObject getHostPermissions(Map<String, ?> params) {
        return call("getHostPermissions", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/gethostpermissions}.
     * <p>Required: {@code host_id}.<br>Optional: none.
     */
    public JsonObject getHostPermissions(Object request) {
        return call("getHostPermissions", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/user_details}.
     * <p>Required: none.<br>Optional: {@code client_subscription_id}, {@code current_client_id}, {@code meeting_id}, {@code strip_details}, {@code subscription}.
     */
    public JsonObject getUserDetails(Map<String, ?> params) {
        return call("getUserDetails", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/user_details}.
     * <p>Required: none.<br>Optional: {@code client_subscription_id}, {@code current_client_id}, {@code meeting_id}, {@code strip_details}, {@code subscription}.
     */
    public JsonObject getUserDetails(Object request) {
        return call("getUserDetails", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/user_details}.
     * <p>Required: none.<br>Optional: {@code client_subscription_id}, {@code current_client_id}, {@code meeting_id}, {@code strip_details}, {@code subscription}.
     */
    public JsonObject getUserDetails() {
        return call("getUserDetails", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/theme_mode}.
     * <p>Required: {@code theme_mode}.<br>Optional: {@code data}.
     */
    public JsonObject setThemeMode(Map<String, ?> params) {
        return call("setThemeMode", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/theme_mode}.
     * <p>Required: {@code theme_mode}.<br>Optional: {@code data}.
     */
    public JsonObject setThemeMode(Object request) {
        return call("setThemeMode", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/parallelmeeting}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getParallelMeetings(Map<String, ?> params) {
        return call("getParallelMeetings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/parallelmeeting}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getParallelMeetings(Object request) {
        return call("getParallelMeetings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/parallelmeeting}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getParallelMeetings() {
        return call("getParallelMeetings", null);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/upcomingmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject upcomingMeetings(Map<String, ?> params) {
        return call("upcomingMeetings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/upcomingmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject upcomingMeetings(Object request) {
        return call("upcomingMeetings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/upcomingmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject upcomingMeetings() {
        return call("upcomingMeetings", null);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/completedmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject completedMeetings(Map<String, ?> params) {
        return call("completedMeetings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/completedmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject completedMeetings(Object request) {
        return call("completedMeetings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/completedmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject completedMeetings() {
        return call("completedMeetings", null);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/missedmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject missedMeetings(Map<String, ?> params) {
        return call("missedMeetings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/missedmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject missedMeetings(Object request) {
        return call("missedMeetings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/missedmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject missedMeetings() {
        return call("missedMeetings", null);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/personalroom}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject personalRoom(Map<String, ?> params) {
        return call("personalRoom", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/personalroom}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject personalRoom(Object request) {
        return call("personalRoom", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/personalroom}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject personalRoom() {
        return call("personalRoom", null);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/deletemeeting}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code occurrence_id}.
     */
    public JsonObject deleteMeeting(Map<String, ?> params) {
        return call("deleteMeeting", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/deletemeeting}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code occurrence_id}.
     */
    public JsonObject deleteMeeting(Object request) {
        return call("deleteMeeting", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/getContactSearch}.
     * <p>Required: {@code search_string}.<br>Optional: {@code filter_by_subscription_id}.
     */
    public JsonObject searchContacts(Map<String, ?> params) {
        return call("searchContacts", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/getContactSearch}.
     * <p>Required: {@code search_string}.<br>Optional: {@code filter_by_subscription_id}.
     */
    public JsonObject searchContacts(Object request) {
        return call("searchContacts", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/removeAttendeeMeeting}.
     * <p>Required: {@code id}.<br>Optional: none.
     */
    public JsonObject removeAttendee(Map<String, ?> params) {
        return call("removeAttendee", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/removeAttendeeMeeting}.
     * <p>Required: {@code id}.<br>Optional: none.
     */
    public JsonObject removeAttendee(Object request) {
        return call("removeAttendee", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/schedulemeeting}.
     * <p>Required: {@code duration_hr}, {@code duration_min}, {@code meeting_date}, {@code meeting_meridiem}, {@code meeting_name}, {@code meeting_time}, {@code passcode}, {@code timezone}.<br>Optional: {@code additional_webinar_fields}, {@code agenda}, {@code allow_join_before}, {@code attend}, {@code client_app_meeting}, {@code default_recording_storage}, {@code enable_pre_registration}, {@code endBy}, {@code end_date_time}, {@code end_times}, {@code ghostusers}, {@code groups}, {@code hostusers}, {@code instructions}, {@code is_recurring}, {@code is_show_portal}, {@code live_stream_settings}, {@code meeting_agenda}, {@code meeting_id}, {@code meeting_image}, {@code meeting_settings}, {@code meeting_topic}, {@code monthlyBy}, {@code monthlyByDay}, {@code monthlyByWeekday}, {@code monthlyByWeekdayIndex}, {@code montlyByWeekday}, {@code montlyByWeekdayIndex}, {@code options}, {@code presentation_mode}, {@code recurring_type}, {@code repeat_interval}, {@code send_calendar_invite}, {@code share_audio}, {@code share_video}, {@code show_in_portal}, {@code subscription_id}, {@code weeklyWeekDays}.
     */
    public JsonObject scheduleMeeting(Map<String, ?> params) {
        return call("scheduleMeeting", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/schedulemeeting}.
     * <p>Required: {@code duration_hr}, {@code duration_min}, {@code meeting_date}, {@code meeting_meridiem}, {@code meeting_name}, {@code meeting_time}, {@code passcode}, {@code timezone}.<br>Optional: {@code additional_webinar_fields}, {@code agenda}, {@code allow_join_before}, {@code attend}, {@code client_app_meeting}, {@code default_recording_storage}, {@code enable_pre_registration}, {@code endBy}, {@code end_date_time}, {@code end_times}, {@code ghostusers}, {@code groups}, {@code hostusers}, {@code instructions}, {@code is_recurring}, {@code is_show_portal}, {@code live_stream_settings}, {@code meeting_agenda}, {@code meeting_id}, {@code meeting_image}, {@code meeting_settings}, {@code meeting_topic}, {@code monthlyBy}, {@code monthlyByDay}, {@code monthlyByWeekday}, {@code monthlyByWeekdayIndex}, {@code montlyByWeekday}, {@code montlyByWeekdayIndex}, {@code options}, {@code presentation_mode}, {@code recurring_type}, {@code repeat_interval}, {@code send_calendar_invite}, {@code share_audio}, {@code share_video}, {@code show_in_portal}, {@code subscription_id}, {@code weeklyWeekDays}.
     */
    public JsonObject scheduleMeeting(Object request) {
        return call("scheduleMeeting", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/editmeeting}.
     * <p>Required: {@code duration_hr}, {@code duration_min}, {@code meeting_date}, {@code meeting_id}, {@code meeting_meridiem}, {@code meeting_time}, {@code timezone}.<br>Optional: {@code additional_webinar_fields}, {@code agenda}, {@code allow_join_before}, {@code allow_join_before_host}, {@code attend}, {@code default_recording_storage}, {@code enable_pre_registration}, {@code endBy}, {@code end_date_time}, {@code end_times}, {@code ghostusers}, {@code groups}, {@code hostusers}, {@code instructions}, {@code is_recurring}, {@code is_show_portal}, {@code live_stream_settings}, {@code meeting_agenda}, {@code meeting_name}, {@code meeting_settings}, {@code meeting_topic}, {@code monthlyBy}, {@code monthlyByDay}, {@code montlyByWeekday}, {@code montlyByWeekdayIndex}, {@code old_attend}, {@code options}, {@code passcode}, {@code presentation_mode}, {@code recipientUpdateChoice}, {@code recurring_type}, {@code repeat_interval}, {@code send_calendar_invite}, {@code share_audio}, {@code share_video}, {@code show_in_portal}, {@code subscription_id}, {@code weeklyWeekDays}.
     */
    public JsonObject editMeeting(Map<String, ?> params) {
        return call("editMeeting", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/editmeeting}.
     * <p>Required: {@code duration_hr}, {@code duration_min}, {@code meeting_date}, {@code meeting_id}, {@code meeting_meridiem}, {@code meeting_time}, {@code timezone}.<br>Optional: {@code additional_webinar_fields}, {@code agenda}, {@code allow_join_before}, {@code allow_join_before_host}, {@code attend}, {@code default_recording_storage}, {@code enable_pre_registration}, {@code endBy}, {@code end_date_time}, {@code end_times}, {@code ghostusers}, {@code groups}, {@code hostusers}, {@code instructions}, {@code is_recurring}, {@code is_show_portal}, {@code live_stream_settings}, {@code meeting_agenda}, {@code meeting_name}, {@code meeting_settings}, {@code meeting_topic}, {@code monthlyBy}, {@code monthlyByDay}, {@code montlyByWeekday}, {@code montlyByWeekdayIndex}, {@code old_attend}, {@code options}, {@code passcode}, {@code presentation_mode}, {@code recipientUpdateChoice}, {@code recurring_type}, {@code repeat_interval}, {@code send_calendar_invite}, {@code share_audio}, {@code share_video}, {@code show_in_portal}, {@code subscription_id}, {@code weeklyWeekDays}.
     */
    public JsonObject editMeeting(Object request) {
        return call("editMeeting", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/viewmeeting}.
     * <p>Required: {@code meeting_id}.<br>Optional: none.
     */
    public JsonObject viewMeeting(Map<String, ?> params) {
        return call("viewMeeting", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/viewmeeting}.
     * <p>Required: {@code meeting_id}.<br>Optional: none.
     */
    public JsonObject viewMeeting(Object request) {
        return call("viewMeeting", request);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/mysubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject mySubscription(Map<String, ?> params) {
        return call("mySubscription", params);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/mysubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject mySubscription(Object request) {
        return call("mySubscription", request);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/mysubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject mySubscription() {
        return call("mySubscription", null);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/cancelSubscription}.
     * <p>Required: none.<br>Optional: {@code cancel_type}.
     */
    public JsonObject cancelSubscription(Map<String, ?> params) {
        return call("cancelSubscription", params);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/cancelSubscription}.
     * <p>Required: none.<br>Optional: {@code cancel_type}.
     */
    public JsonObject cancelSubscription(Object request) {
        return call("cancelSubscription", request);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/cancelSubscription}.
     * <p>Required: none.<br>Optional: {@code cancel_type}.
     */
    public JsonObject cancelSubscription() {
        return call("cancelSubscription", null);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/resumeSubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject resumeSubscription(Map<String, ?> params) {
        return call("resumeSubscription", params);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/resumeSubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject resumeSubscription(Object request) {
        return call("resumeSubscription", request);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/resumeSubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject resumeSubscription() {
        return call("resumeSubscription", null);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/refundPreview}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject refundPreview(Map<String, ?> params) {
        return call("refundPreview", params);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/refundPreview}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject refundPreview(Object request) {
        return call("refundPreview", request);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/refundPreview}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject refundPreview() {
        return call("refundPreview", null);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/pauseSubscription}.
     * <p>Required: {@code months}.<br>Optional: none.
     */
    public JsonObject pauseSubscription(Map<String, ?> params) {
        return call("pauseSubscription", params);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/pauseSubscription}.
     * <p>Required: {@code months}.<br>Optional: none.
     */
    public JsonObject pauseSubscription(Object request) {
        return call("pauseSubscription", request);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/cancelScheduledChange}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject cancelScheduledChange(Map<String, ?> params) {
        return call("cancelScheduledChange", params);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/cancelScheduledChange}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject cancelScheduledChange(Object request) {
        return call("cancelScheduledChange", request);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/cancelScheduledChange}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject cancelScheduledChange() {
        return call("cancelScheduledChange", null);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/updateLicenceQty}.
     * <p>Required: none.<br>Optional: {@code qty}.
     */
    public JsonObject updateLicenceQuantity(Map<String, ?> params) {
        return call("updateLicenceQuantity", params);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/updateLicenceQty}.
     * <p>Required: none.<br>Optional: {@code qty}.
     */
    public JsonObject updateLicenceQuantity(Object request) {
        return call("updateLicenceQuantity", request);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/updateLicenceQty}.
     * <p>Required: none.<br>Optional: {@code qty}.
     */
    public JsonObject updateLicenceQuantity() {
        return call("updateLicenceQuantity", null);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/updateSubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject updateSubscription(Map<String, ?> params) {
        return call("updateSubscription", params);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/updateSubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject updateSubscription(Object request) {
        return call("updateSubscription", request);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/updateSubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject updateSubscription() {
        return call("updateSubscription", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/currentSubscriptionFeatures}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getCurrentSubscriptionFeatures(Map<String, ?> params) {
        return call("getCurrentSubscriptionFeatures", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/currentSubscriptionFeatures}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getCurrentSubscriptionFeatures(Object request) {
        return call("getCurrentSubscriptionFeatures", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/currentSubscriptionFeatures}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getCurrentSubscriptionFeatures() {
        return call("getCurrentSubscriptionFeatures", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notifications}.
     * <p>Required: {@code email_notification}, {@code participant_notify_email}, {@code push_notification}, {@code sms_notification}.<br>Optional: none.
     */
    public JsonObject saveNotificationSettings(Map<String, ?> params) {
        return call("saveNotificationSettings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notifications}.
     * <p>Required: {@code email_notification}, {@code participant_notify_email}, {@code push_notification}, {@code sms_notification}.<br>Optional: none.
     */
    public JsonObject saveNotificationSettings(Object request) {
        return call("saveNotificationSettings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/savelivestreamsettings}.
     * <p>Required: none.<br>Optional: {@code customrtmp_stream_key}, {@code customrtmps_stream_key}, {@code facebook_stream_key}, {@code instagram_stream_key}, {@code linkedin_stream_key}, {@code meethour_recording}, {@code twich_stream_key}, {@code vimeo_stream_key}, {@code youtube_stream_key}.
     */
    public JsonObject saveLiveStreamSettings(Map<String, ?> params) {
        return call("saveLiveStreamSettings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/savelivestreamsettings}.
     * <p>Required: none.<br>Optional: {@code customrtmp_stream_key}, {@code customrtmps_stream_key}, {@code facebook_stream_key}, {@code instagram_stream_key}, {@code linkedin_stream_key}, {@code meethour_recording}, {@code twich_stream_key}, {@code vimeo_stream_key}, {@code youtube_stream_key}.
     */
    public JsonObject saveLiveStreamSettings(Object request) {
        return call("saveLiveStreamSettings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/savelivestreamsettings}.
     * <p>Required: none.<br>Optional: {@code customrtmp_stream_key}, {@code customrtmps_stream_key}, {@code facebook_stream_key}, {@code instagram_stream_key}, {@code linkedin_stream_key}, {@code meethour_recording}, {@code twich_stream_key}, {@code vimeo_stream_key}, {@code youtube_stream_key}.
     */
    public JsonObject saveLiveStreamSettings() {
        return call("saveLiveStreamSettings", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/default_livestream_settings}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject saveDefaultLiveStreamSettings(Map<String, ?> params) {
        return call("saveDefaultLiveStreamSettings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/default_livestream_settings}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject saveDefaultLiveStreamSettings(Object request) {
        return call("saveDefaultLiveStreamSettings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/default_livestream_settings}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject saveDefaultLiveStreamSettings() {
        return call("saveDefaultLiveStreamSettings", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/savedropboxtoken}.
     * <p>Required: {@code dropbox_token}, {@code expires}, {@code meeting_id}, {@code refresh_token}.<br>Optional: none.
     */
    public JsonObject saveDropboxToken(Map<String, ?> params) {
        return call("saveDropboxToken", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/savedropboxtoken}.
     * <p>Required: {@code dropbox_token}, {@code expires}, {@code meeting_id}, {@code refresh_token}.<br>Optional: none.
     */
    public JsonObject saveDropboxToken(Object request) {
        return call("saveDropboxToken", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/saveonedrivetoken}.
     * <p>Required: {@code expires_in}, {@code meeting_id}, {@code onedrive_token}, {@code refresh_token}.<br>Optional: none.
     */
    public JsonObject saveOneDriveToken(Map<String, ?> params) {
        return call("saveOneDriveToken", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/saveonedrivetoken}.
     * <p>Required: {@code expires_in}, {@code meeting_id}, {@code onedrive_token}, {@code refresh_token}.<br>Optional: none.
     */
    public JsonObject saveOneDriveToken(Object request) {
        return call("saveOneDriveToken", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/archivemeeting}.
     * <p>Required: {@code id}.<br>Optional: {@code meeting_id}, {@code send_calendar_invite}.
     */
    public JsonObject archiveMeeting(Map<String, ?> params) {
        return call("archiveMeeting", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/archivemeeting}.
     * <p>Required: {@code id}.<br>Optional: {@code meeting_id}, {@code send_calendar_invite}.
     */
    public JsonObject archiveMeeting(Object request) {
        return call("archiveMeeting", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/archivmeetinglist}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject archivedMeetings(Map<String, ?> params) {
        return call("archivedMeetings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/archivmeetinglist}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject archivedMeetings(Object request) {
        return call("archivedMeetings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/archivmeetinglist}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject archivedMeetings() {
        return call("archivedMeetings", null);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/editpersonal_meeting}.
     * <p>Required: {@code id}, {@code meeting_description}, {@code meeting_id}, {@code meeting_name}, {@code meeting_password}.<br>Optional: {@code ALLOW_JOIN_BEFORE_HOST}, {@code allow_join_before_host}, {@code click_pledge_connect}, {@code donor_box_donation}, {@code enable_breakout_rooms}, {@code enable_focus_mode}, {@code enable_livestream}, {@code enable_loby}, {@code enable_meeting_transcriptions}, {@code enable_recording}, {@code livepad}, {@code presentation_mode}, {@code preserve_chat_in_meeting}, {@code restore_chat_in_meeting}, {@code share_audio}, {@code share_video}, {@code white_board}.
     */
    public JsonObject editPersonalMeeting(Map<String, ?> params) {
        return call("editPersonalMeeting", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/editpersonal_meeting}.
     * <p>Required: {@code id}, {@code meeting_description}, {@code meeting_id}, {@code meeting_name}, {@code meeting_password}.<br>Optional: {@code ALLOW_JOIN_BEFORE_HOST}, {@code allow_join_before_host}, {@code click_pledge_connect}, {@code donor_box_donation}, {@code enable_breakout_rooms}, {@code enable_focus_mode}, {@code enable_livestream}, {@code enable_loby}, {@code enable_meeting_transcriptions}, {@code enable_recording}, {@code livepad}, {@code presentation_mode}, {@code preserve_chat_in_meeting}, {@code restore_chat_in_meeting}, {@code share_audio}, {@code share_video}, {@code white_board}.
     */
    public JsonObject editPersonalMeeting(Object request) {
        return call("editPersonalMeeting", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/cancelmeeting}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code occurrence_id}.
     */
    public JsonObject cancelMeeting(Map<String, ?> params) {
        return call("cancelMeeting", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/cancelmeeting}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code occurrence_id}.
     */
    public JsonObject cancelMeeting(Object request) {
        return call("cancelMeeting", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/update-occurrence}.
     * <p>Required: {@code meeting_date}, {@code meeting_id}, {@code meeting_meridiem}, {@code meeting_time}, {@code occurrence_id}, {@code timezone}.<br>Optional: {@code recipientUpdateChoice}.
     */
    public JsonObject updateOccurrence(Map<String, ?> params) {
        return call("updateOccurrence", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/update-occurrence}.
     * <p>Required: {@code meeting_date}, {@code meeting_id}, {@code meeting_meridiem}, {@code meeting_time}, {@code occurrence_id}, {@code timezone}.<br>Optional: {@code recipientUpdateChoice}.
     */
    public JsonObject updateOccurrence(Object request) {
        return call("updateOccurrence", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/delete-meeting-occurrence}.
     * <p>Required: none.<br>Optional: {@code meeting_id}, {@code occurrence_id}.
     */
    public JsonObject deleteOccurrence(Map<String, ?> params) {
        return call("deleteOccurrence", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/delete-meeting-occurrence}.
     * <p>Required: none.<br>Optional: {@code meeting_id}, {@code occurrence_id}.
     */
    public JsonObject deleteOccurrence(Object request) {
        return call("deleteOccurrence", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/delete-meeting-occurrence}.
     * <p>Required: none.<br>Optional: {@code meeting_id}, {@code occurrence_id}.
     */
    public JsonObject deleteOccurrence() {
        return call("deleteOccurrence", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/videorecordinglist}.
     * <p>Required: none.<br>Optional: {@code filter_by}, {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listRecordings(Map<String, ?> params) {
        return call("listRecordings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/videorecordinglist}.
     * <p>Required: none.<br>Optional: {@code filter_by}, {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listRecordings(Object request) {
        return call("listRecordings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/videorecordinglist}.
     * <p>Required: none.<br>Optional: {@code filter_by}, {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listRecordings() {
        return call("listRecordings", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/deleterecording}.
     * <p>Required: {@code recording_id}.<br>Optional: none.
     */
    public JsonObject deleteRecording(Map<String, ?> params) {
        return call("deleteRecording", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/deleterecording}.
     * <p>Required: {@code recording_id}.<br>Optional: none.
     */
    public JsonObject deleteRecording(Object request) {
        return call("deleteRecording", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/convert_to_free_account}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject convertToFreeAccount(Map<String, ?> params) {
        return call("convertToFreeAccount", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/convert_to_free_account}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject convertToFreeAccount(Object request) {
        return call("convertToFreeAccount", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/convert_to_free_account}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject convertToFreeAccount() {
        return call("convertToFreeAccount", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/save_default_storage}.
     * <p>Required: {@code default_recording_storage}.<br>Optional: none.
     */
    public JsonObject saveDefaultStorage(Map<String, ?> params) {
        return call("saveDefaultStorage", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/save_default_storage}.
     * <p>Required: {@code default_recording_storage}.<br>Optional: none.
     */
    public JsonObject saveDefaultStorage(Object request) {
        return call("saveDefaultStorage", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addmultiplecontactstogroup}.
     * <p>Required: {@code contact_id}, {@code group_id}.<br>Optional: none.
     */
    public JsonObject addContactsToGroup(Map<String, ?> params) {
        return call("addContactsToGroup", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addmultiplecontactstogroup}.
     * <p>Required: {@code contact_id}, {@code group_id}.<br>Optional: none.
     */
    public JsonObject addContactsToGroup(Object request) {
        return call("addContactsToGroup", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/removemultiplecontactsfromgroup}.
     * <p>Required: {@code contact_id}, {@code group_id}.<br>Optional: none.
     */
    public JsonObject removeContactsFromGroup(Map<String, ?> params) {
        return call("removeContactsFromGroup", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/removemultiplecontactsfromgroup}.
     * <p>Required: {@code contact_id}, {@code group_id}.<br>Optional: none.
     */
    public JsonObject removeContactsFromGroup(Object request) {
        return call("removeContactsFromGroup", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/importgroupcontacts}.
     * <p>Required: {@code group_id}.<br>Optional: {@code contacts}, {@code csv}, {@code subscription_id}.
     */
    public JsonObject importGroupContacts(Map<String, ?> params) {
        return call("importGroupContacts", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/importgroupcontacts}.
     * <p>Required: {@code group_id}.<br>Optional: {@code contacts}, {@code csv}, {@code subscription_id}.
     */
    public JsonObject importGroupContacts(Object request) {
        return call("importGroupContacts", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/available_features}.
     * <p>Required: none.<br>Optional: {@code subscription_id}.
     */
    public JsonObject getAvailableFeatures(Map<String, ?> params) {
        return call("getAvailableFeatures", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/available_features}.
     * <p>Required: none.<br>Optional: {@code subscription_id}.
     */
    public JsonObject getAvailableFeatures(Object request) {
        return call("getAvailableFeatures", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/available_features}.
     * <p>Required: none.<br>Optional: {@code subscription_id}.
     */
    public JsonObject getAvailableFeatures() {
        return call("getAvailableFeatures", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/delete_account}.
     * <p>Required: {@code email}.<br>Optional: none.
     */
    public JsonObject deleteAccount(Map<String, ?> params) {
        return call("deleteAccount", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/delete_account}.
     * <p>Required: {@code email}.<br>Optional: none.
     */
    public JsonObject deleteAccount(Object request) {
        return call("deleteAccount", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/getsinglerecording}.
     * <p>Required: {@code recording_id}.<br>Optional: none.
     */
    public JsonObject getRecording(Map<String, ?> params) {
        return call("getRecording", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/getsinglerecording}.
     * <p>Required: {@code recording_id}.<br>Optional: none.
     */
    public JsonObject getRecording(Object request) {
        return call("getRecording", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/analytics}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listAnalytics(Map<String, ?> params) {
        return call("listAnalytics", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/analytics}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listAnalytics(Object request) {
        return call("listAnalytics", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/analytics}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listAnalytics() {
        return call("listAnalytics", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notification_centre}.
     * <p>Required: none.<br>Optional: {@code limit}, {@code page}, {@code unread_only}.
     */
    public JsonObject notificationCentre(Map<String, ?> params) {
        return call("notificationCentre", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notification_centre}.
     * <p>Required: none.<br>Optional: {@code limit}, {@code page}, {@code unread_only}.
     */
    public JsonObject notificationCentre(Object request) {
        return call("notificationCentre", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notification_centre}.
     * <p>Required: none.<br>Optional: {@code limit}, {@code page}, {@code unread_only}.
     */
    public JsonObject notificationCentre() {
        return call("notificationCentre", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notification_centre/read}.
     * <p>Required: {@code ids}.<br>Optional: {@code all}.
     */
    public JsonObject markNotificationsRead(Map<String, ?> params) {
        return call("markNotificationsRead", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notification_centre/read}.
     * <p>Required: {@code ids}.<br>Optional: {@code all}.
     */
    public JsonObject markNotificationsRead(Object request) {
        return call("markNotificationsRead", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notification_centre/device}.
     * <p>Required: {@code token}.<br>Optional: {@code app_version}, {@code platform}.
     */
    public JsonObject registerDevice(Map<String, ?> params) {
        return call("registerDevice", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notification_centre/device}.
     * <p>Required: {@code token}.<br>Optional: {@code app_version}, {@code platform}.
     */
    public JsonObject registerDevice(Object request) {
        return call("registerDevice", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/usage_analytics}.
     * <p>Required: none.<br>Optional: {@code from_date}, {@code timezone}, {@code to_date}.
     */
    public JsonObject usageAnalytics(Map<String, ?> params) {
        return call("usageAnalytics", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/usage_analytics}.
     * <p>Required: none.<br>Optional: {@code from_date}, {@code timezone}, {@code to_date}.
     */
    public JsonObject usageAnalytics(Object request) {
        return call("usageAnalytics", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/usage_analytics}.
     * <p>Required: none.<br>Optional: {@code from_date}, {@code timezone}, {@code to_date}.
     */
    public JsonObject usageAnalytics() {
        return call("usageAnalytics", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/meeting_analytics}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code date}.
     */
    public JsonObject meetingAnalytics(Map<String, ?> params) {
        return call("meetingAnalytics", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/meeting_analytics}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code date}.
     */
    public JsonObject meetingAnalytics(Object request) {
        return call("meetingAnalytics", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/meeting_feedback}.
     * <p>Required: none.<br>Optional: {@code comment}, {@code comments_total}, {@code data}, {@code date}, {@code dates}, {@code from_date}, {@code limit}, {@code meeting_id}, {@code origin}, {@code page}, {@code participants}, {@code rating}, {@code ratings}, {@code summary}, {@code to_date}.
     */
    public JsonObject meetingFeedback(Map<String, ?> params) {
        return call("meetingFeedback", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/meeting_feedback}.
     * <p>Required: none.<br>Optional: {@code comment}, {@code comments_total}, {@code data}, {@code date}, {@code dates}, {@code from_date}, {@code limit}, {@code meeting_id}, {@code origin}, {@code page}, {@code participants}, {@code rating}, {@code ratings}, {@code summary}, {@code to_date}.
     */
    public JsonObject meetingFeedback(Object request) {
        return call("meetingFeedback", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/meeting_feedback}.
     * <p>Required: none.<br>Optional: {@code comment}, {@code comments_total}, {@code data}, {@code date}, {@code dates}, {@code from_date}, {@code limit}, {@code meeting_id}, {@code origin}, {@code page}, {@code participants}, {@code rating}, {@code ratings}, {@code summary}, {@code to_date}.
     */
    public JsonObject meetingFeedback() {
        return call("meetingFeedback", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/transcriptionslist}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listTranscriptions(Map<String, ?> params) {
        return call("listTranscriptions", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/transcriptionslist}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listTranscriptions(Object request) {
        return call("listTranscriptions", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/transcriptionslist}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listTranscriptions() {
        return call("listTranscriptions", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/viewtranscription}.
     * <p>Required: {@code transcription_id}.<br>Optional: none.
     */
    public JsonObject viewTranscription(Map<String, ?> params) {
        return call("viewTranscription", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/viewtranscription}.
     * <p>Required: {@code transcription_id}.<br>Optional: none.
     */
    public JsonObject viewTranscription(Object request) {
        return call("viewTranscription", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/transcriptionquota}.
     * <p>Required: none.<br>Optional: {@code current_subcription_plan}, {@code price}, {@code total_host_accounts}.
     */
    public JsonObject getTranscriptionQuota(Map<String, ?> params) {
        return call("getTranscriptionQuota", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/transcriptionquota}.
     * <p>Required: none.<br>Optional: {@code current_subcription_plan}, {@code price}, {@code total_host_accounts}.
     */
    public JsonObject getTranscriptionQuota(Object request) {
        return call("getTranscriptionQuota", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/transcriptionquota}.
     * <p>Required: none.<br>Optional: {@code current_subcription_plan}, {@code price}, {@code total_host_accounts}.
     */
    public JsonObject getTranscriptionQuota() {
        return call("getTranscriptionQuota", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/save_language_preference}.
     * <p>Required: {@code language}.<br>Optional: none.
     */
    public JsonObject saveLanguagePreference(Map<String, ?> params) {
        return call("saveLanguagePreference", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/save_language_preference}.
     * <p>Required: {@code language}.<br>Optional: none.
     */
    public JsonObject saveLanguagePreference(Object request) {
        return call("saveLanguagePreference", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/getLanguages}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getLanguages(Map<String, ?> params) {
        return call("getLanguages", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/getLanguages}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getLanguages(Object request) {
        return call("getLanguages", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/getLanguages}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getLanguages() {
        return call("getLanguages", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/list_user_subcriptions}.
     * <p>Required: none.<br>Optional: {@code client_subscription_id}, {@code current_client_id}.
     */
    public JsonObject listUserSubscriptions(Map<String, ?> params) {
        return call("listUserSubscriptions", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/list_user_subcriptions}.
     * <p>Required: none.<br>Optional: {@code client_subscription_id}, {@code current_client_id}.
     */
    public JsonObject listUserSubscriptions(Object request) {
        return call("listUserSubscriptions", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/list_user_subcriptions}.
     * <p>Required: none.<br>Optional: {@code client_subscription_id}, {@code current_client_id}.
     */
    public JsonObject listUserSubscriptions() {
        return call("listUserSubscriptions", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/switch-subscription}.
     * <p>Required: {@code subscription_id}.<br>Optional: none.
     */
    public JsonObject switchSubscription(Map<String, ?> params) {
        return call("switchSubscription", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/switch-subscription}.
     * <p>Required: {@code subscription_id}.<br>Optional: none.
     */
    public JsonObject switchSubscription(Object request) {
        return call("switchSubscription", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/changeSubscription}.
     * <p>Required: {@code meeting_id}, {@code subscription_id}.<br>Optional: none.
     */
    public JsonObject changeMeetingSubscription(Map<String, ?> params) {
        return call("changeMeetingSubscription", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/changeSubscription}.
     * <p>Required: {@code meeting_id}, {@code subscription_id}.<br>Optional: none.
     */
    public JsonObject changeMeetingSubscription(Object request) {
        return call("changeMeetingSubscription", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/default-subscription-meeting-invitation}.
     * <p>Required: {@code subscription_id}.<br>Optional: none.
     */
    public JsonObject defaultSubscriptionMeetingInvitation(Map<String, ?> params) {
        return call("defaultSubscriptionMeetingInvitation", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/default-subscription-meeting-invitation}.
     * <p>Required: {@code subscription_id}.<br>Optional: none.
     */
    public JsonObject defaultSubscriptionMeetingInvitation(Object request) {
        return call("defaultSubscriptionMeetingInvitation", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/add-participants-to-meeting}.
     * <p>Required: {@code meeting_id}, {@code participants}.<br>Optional: none.
     */
    public JsonObject addParticipants(Map<String, ?> params) {
        return call("addParticipants", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/add-participants-to-meeting}.
     * <p>Required: {@code meeting_id}, {@code participants}.<br>Optional: none.
     */
    public JsonObject addParticipants(Object request) {
        return call("addParticipants", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/copymultiplecontacts}.
     * <p>Required: none.<br>Optional: {@code contact_list_copy}, {@code copy_subscription_id}.
     */
    public JsonObject copyContacts(Map<String, ?> params) {
        return call("copyContacts", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/copymultiplecontacts}.
     * <p>Required: none.<br>Optional: {@code contact_list_copy}, {@code copy_subscription_id}.
     */
    public JsonObject copyContacts(Object request) {
        return call("copyContacts", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/copymultiplecontacts}.
     * <p>Required: none.<br>Optional: {@code contact_list_copy}, {@code copy_subscription_id}.
     */
    public JsonObject copyContacts() {
        return call("copyContacts", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/movemultiplecontacts}.
     * <p>Required: none.<br>Optional: {@code contact_list_move}, {@code move_subscription_id}.
     */
    public JsonObject moveContacts(Map<String, ?> params) {
        return call("moveContacts", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/movemultiplecontacts}.
     * <p>Required: none.<br>Optional: {@code contact_list_move}, {@code move_subscription_id}.
     */
    public JsonObject moveContacts(Object request) {
        return call("moveContacts", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/movemultiplecontacts}.
     * <p>Required: none.<br>Optional: {@code contact_list_move}, {@code move_subscription_id}.
     */
    public JsonObject moveContacts() {
        return call("moveContacts", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/assign_contacts}.
     * <p>Required: none.<br>Optional: {@code all_contacts}, {@code contact_list}, {@code from_user_id}, {@code to_user_id}.
     */
    public JsonObject assignContacts(Map<String, ?> params) {
        return call("assignContacts", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/assign_contacts}.
     * <p>Required: none.<br>Optional: {@code all_contacts}, {@code contact_list}, {@code from_user_id}, {@code to_user_id}.
     */
    public JsonObject assignContacts(Object request) {
        return call("assignContacts", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/assign_contacts}.
     * <p>Required: none.<br>Optional: {@code all_contacts}, {@code contact_list}, {@code from_user_id}, {@code to_user_id}.
     */
    public JsonObject assignContacts() {
        return call("assignContacts", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/onedriveauth}.
     * <p>Required: {@code code}, {@code code_verifier}, {@code grant_type}, {@code redirect_uri}, {@code refresh_token}.<br>Optional: {@code scope}.
     */
    public JsonObject oneDriveAuth(Map<String, ?> params) {
        return call("oneDriveAuth", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/onedriveauth}.
     * <p>Required: {@code code}, {@code code_verifier}, {@code grant_type}, {@code redirect_uri}, {@code refresh_token}.<br>Optional: {@code scope}.
     */
    public JsonObject oneDriveAuth(Object request) {
        return call("oneDriveAuth", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/logoutCloudProviders}.
     * <p>Required: {@code provider}.<br>Optional: none.
     */
    public JsonObject logoutCloudProviders(Map<String, ?> params) {
        return call("logoutCloudProviders", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/logoutCloudProviders}.
     * <p>Required: {@code provider}.<br>Optional: none.
     */
    public JsonObject logoutCloudProviders(Object request) {
        return call("logoutCloudProviders", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/saveVoiceClonepreference}.
     * <p>Required: {@code voiceClone}.<br>Optional: none.
     */
    public JsonObject saveVoiceClonePreference(Map<String, ?> params) {
        return call("saveVoiceClonePreference", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/saveVoiceClonepreference}.
     * <p>Required: {@code voiceClone}.<br>Optional: none.
     */
    public JsonObject saveVoiceClonePreference(Object request) {
        return call("saveVoiceClonePreference", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/schedule}.
     * <p>Required: {@code startAt}, {@code endAt}.<br>Optional: {@code room}, {@code meeting_id}, {@code topic}, {@code title}, {@code agenda}, {@code passcode}, {@code timezone}, {@code options}, {@code people}, {@code setup}, {@code visitorsToggleMode}, {@code videoSource}, {@code videoUrl}, {@code videoSecureId}, {@code durationSec}, {@code loop}, {@code waitingText}, {@code waitingVideoUrl}, {@code breakText}, {@code breakVideoUrl}, {@code registration}, {@code notify}.
     */
    public JsonObject scheduleWebinar(Map<String, ?> params) {
        return call("scheduleWebinar", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/schedule}.
     * <p>Required: {@code startAt}, {@code endAt}.<br>Optional: {@code room}, {@code meeting_id}, {@code topic}, {@code title}, {@code agenda}, {@code passcode}, {@code timezone}, {@code options}, {@code people}, {@code setup}, {@code visitorsToggleMode}, {@code videoSource}, {@code videoUrl}, {@code videoSecureId}, {@code durationSec}, {@code loop}, {@code waitingText}, {@code waitingVideoUrl}, {@code breakText}, {@code breakVideoUrl}, {@code registration}, {@code notify}.
     */
    public JsonObject scheduleWebinar(Object request) {
        return call("scheduleWebinar", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/view}.
     * <p>Required: {@code room}.<br>Optional: none.
     */
    public JsonObject viewWebinar(Map<String, ?> params) {
        return call("viewWebinar", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/view}.
     * <p>Required: {@code room}.<br>Optional: none.
     */
    public JsonObject viewWebinar(Object request) {
        return call("viewWebinar", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/list}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listWebinars(Map<String, ?> params) {
        return call("listWebinars", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/list}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listWebinars(Object request) {
        return call("listWebinars", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/list}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listWebinars() {
        return call("listWebinars", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/delete}.
     * <p>Required: {@code room}.<br>Optional: none.
     */
    public JsonObject deleteWebinar(Map<String, ?> params) {
        return call("deleteWebinar", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/delete}.
     * <p>Required: {@code room}.<br>Optional: none.
     */
    public JsonObject deleteWebinar(Object request) {
        return call("deleteWebinar", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/token}.
     * <p>Required: {@code room}.<br>Optional: {@code role}, {@code name}, {@code email}, {@code user_id}, {@code initial_destination}.
     */
    public JsonObject webinarToken(Map<String, ?> params) {
        return call("webinarToken", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/token}.
     * <p>Required: {@code room}.<br>Optional: {@code role}, {@code name}, {@code email}, {@code user_id}, {@code initial_destination}.
     */
    public JsonObject webinarToken(Object request) {
        return call("webinarToken", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/create}.
     * <p>Required: {@code room}, {@code email}, {@code first_name}.<br>Optional: {@code last_name}, {@code phone}, {@code org}, {@code job_title}, {@code country}, {@code answers}.
     */
    public JsonObject createRegistrant(Map<String, ?> params) {
        return call("createRegistrant", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/create}.
     * <p>Required: {@code room}, {@code email}, {@code first_name}.<br>Optional: {@code last_name}, {@code phone}, {@code org}, {@code job_title}, {@code country}, {@code answers}.
     */
    public JsonObject createRegistrant(Object request) {
        return call("createRegistrant", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/list}.
     * <p>Required: {@code room}.<br>Optional: {@code search}, {@code limit}, {@code offset}.
     */
    public JsonObject listRegistrants(Map<String, ?> params) {
        return call("listRegistrants", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/list}.
     * <p>Required: {@code room}.<br>Optional: {@code search}, {@code limit}, {@code offset}.
     */
    public JsonObject listRegistrants(Object request) {
        return call("listRegistrants", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registration/view}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     */
    public JsonObject viewRegistration(Map<String, ?> params) {
        return call("viewRegistration", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registration/view}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     */
    public JsonObject viewRegistration(Object request) {
        return call("viewRegistration", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registration/view}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     */
    public JsonObject viewRegistration() {
        return call("viewRegistration", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registration/update}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code mode}, {@code open}, {@code external_url}, {@code capacity}, {@code closes_at}, {@code fields}, {@code questions}, {@code highlights}, {@code show_speakers}, {@code show_host}, {@code show_seats_left}, {@code landing}, {@code price}, {@code reminders}, {@code remove_banner}, {@code banner}.
     * <p>File field(s) {@code banner}: pass a {@link go.meethour.io.javasdk.MeetHourFile}, {@code Path}, {@code File}, {@code byte[]} or {@code InputStream} in a Map; the request is then sent as {@code multipart/form-data}.
     */
    public JsonObject updateRegistration(Map<String, ?> params) {
        return call("updateRegistration", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registration/update}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code mode}, {@code open}, {@code external_url}, {@code capacity}, {@code closes_at}, {@code fields}, {@code questions}, {@code highlights}, {@code show_speakers}, {@code show_host}, {@code show_seats_left}, {@code landing}, {@code price}, {@code reminders}, {@code remove_banner}, {@code banner}.
     * <p>File field(s) {@code banner}: pass a {@link go.meethour.io.javasdk.MeetHourFile}, {@code Path}, {@code File}, {@code byte[]} or {@code InputStream} in a Map; the request is then sent as {@code multipart/form-data}.
     */
    public JsonObject updateRegistration(Object request) {
        return call("updateRegistration", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registration/update}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code mode}, {@code open}, {@code external_url}, {@code capacity}, {@code closes_at}, {@code fields}, {@code questions}, {@code highlights}, {@code show_speakers}, {@code show_host}, {@code show_seats_left}, {@code landing}, {@code price}, {@code reminders}, {@code remove_banner}, {@code banner}.
     * <p>File field(s) {@code banner}: pass a {@link go.meethour.io.javasdk.MeetHourFile}, {@code Path}, {@code File}, {@code byte[]} or {@code InputStream} in a Map; the request is then sent as {@code multipart/form-data}.
     */
    public JsonObject updateRegistration() {
        return call("updateRegistration", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registration/media}.
     * <p>Required: {@code kind}, {@code file}.<br>Optional: {@code room}, {@code meeting_id}.
     * <p>File field(s) {@code file}: pass a {@link go.meethour.io.javasdk.MeetHourFile}, {@code Path}, {@code File}, {@code byte[]} or {@code InputStream} in a Map; the request is then sent as {@code multipart/form-data}.
     */
    public JsonObject uploadRegistrationMedia(Map<String, ?> params) {
        return call("uploadRegistrationMedia", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registration/media}.
     * <p>Required: {@code kind}, {@code file}.<br>Optional: {@code room}, {@code meeting_id}.
     * <p>File field(s) {@code file}: pass a {@link go.meethour.io.javasdk.MeetHourFile}, {@code Path}, {@code File}, {@code byte[]} or {@code InputStream} in a Map; the request is then sent as {@code multipart/form-data}.
     */
    public JsonObject uploadRegistrationMedia(Object request) {
        return call("uploadRegistrationMedia", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/view}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}.
     */
    public JsonObject viewRegistrant(Map<String, ?> params) {
        return call("viewRegistrant", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/view}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}.
     */
    public JsonObject viewRegistrant(Object request) {
        return call("viewRegistrant", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/view}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}.
     */
    public JsonObject viewRegistrant() {
        return call("viewRegistrant", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/delete}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}, {@code registrant_ids}.
     */
    public JsonObject deleteRegistrants(Map<String, ?> params) {
        return call("deleteRegistrants", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/delete}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}, {@code registrant_ids}.
     */
    public JsonObject deleteRegistrants(Object request) {
        return call("deleteRegistrants", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/delete}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}, {@code registrant_ids}.
     */
    public JsonObject deleteRegistrants() {
        return call("deleteRegistrants", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/resend}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}.
     */
    public JsonObject resendRegistrantEmail(Map<String, ?> params) {
        return call("resendRegistrantEmail", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/resend}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}.
     */
    public JsonObject resendRegistrantEmail(Object request) {
        return call("resendRegistrantEmail", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/resend}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}.
     */
    public JsonObject resendRegistrantEmail() {
        return call("resendRegistrantEmail", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/import}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrants}, {@code contact_group_id}.
     */
    public JsonObject importRegistrants(Map<String, ?> params) {
        return call("importRegistrants", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/import}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrants}, {@code contact_group_id}.
     */
    public JsonObject importRegistrants(Object request) {
        return call("importRegistrants", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/import}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrants}, {@code contact_group_id}.
     */
    public JsonObject importRegistrants() {
        return call("importRegistrants", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/export}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     * <p>Returns the response body as text (CSV), not JSON.
     */
    public String exportRegistrants(Map<String, ?> params) {
        return callText("exportRegistrants", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/export}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     * <p>Returns the response body as text (CSV), not JSON.
     */
    public String exportRegistrants(Object request) {
        return callText("exportRegistrants", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/export}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     * <p>Returns the response body as text (CSV), not JSON.
     */
    public String exportRegistrants() {
        return callText("exportRegistrants", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/payments/list}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     */
    public JsonObject listWebinarPayments(Map<String, ?> params) {
        return call("listWebinarPayments", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/payments/list}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     */
    public JsonObject listWebinarPayments(Object request) {
        return call("listWebinarPayments", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/payments/list}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     */
    public JsonObject listWebinarPayments() {
        return call("listWebinarPayments", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/list}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject listParticipants(Map<String, ?> params) {
        return call("listParticipants", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/list}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject listParticipants(Object request) {
        return call("listParticipants", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/list}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject listParticipants() {
        return call("listParticipants", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/add}.
     * <p>Required: {@code name}, {@code role}.<br>Optional: {@code room}, {@code meeting_id}, {@code email}, {@code initial_destination}, {@code id}, {@code notify}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject addParticipant(Map<String, ?> params) {
        return call("addParticipant", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/add}.
     * <p>Required: {@code name}, {@code role}.<br>Optional: {@code room}, {@code meeting_id}, {@code email}, {@code initial_destination}, {@code id}, {@code notify}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject addParticipant(Object request) {
        return call("addParticipant", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/update}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code participant_id}, {@code email}, {@code role}, {@code initial_destination}, {@code name}, {@code notify}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject updateParticipant(Map<String, ?> params) {
        return call("updateParticipant", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/update}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code participant_id}, {@code email}, {@code role}, {@code initial_destination}, {@code name}, {@code notify}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject updateParticipant(Object request) {
        return call("updateParticipant", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/update}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code participant_id}, {@code email}, {@code role}, {@code initial_destination}, {@code name}, {@code notify}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject updateParticipant() {
        return call("updateParticipant", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/remove}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code participant_id}, {@code email}, {@code notify}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject removeParticipant(Map<String, ?> params) {
        return call("removeParticipant", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/remove}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code participant_id}, {@code email}, {@code notify}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject removeParticipant(Object request) {
        return call("removeParticipant", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/remove}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code participant_id}, {@code email}, {@code notify}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject removeParticipant() {
        return call("removeParticipant", null);
    }

    /**
     * POST {@code /api/v1.3/customer/meeting_analytics}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code date}.
     */
    public JsonObject meetingAnalyticsV13(Map<String, ?> params) {
        return call("meetingAnalyticsV13", params);
    }

    /**
     * POST {@code /api/v1.3/customer/meeting_analytics}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code date}.
     */
    public JsonObject meetingAnalyticsV13(Object request) {
        return call("meetingAnalyticsV13", request);
    }

    // END GENERATED FLAT METHODS
}
