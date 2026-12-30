package go.meethour.io.javasdk.http;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Sends one HTTP request for {@link go.meethour.io.javasdk.MeetHourClient}.
 *
 * <p>The SDK ships two: {@link JdkHttpTransport} ({@code java.net.http}, Java 11+) and
 * {@link UrlConnectionTransport} ({@code HttpURLConnection}, Java 8+ and Android). By default the
 * client uses {@link HttpTransports#defaultTransport(long)}, which picks {@code java.net.http} when it
 * exists and {@code HttpURLConnection} otherwise. Implement this interface to send requests with
 * another HTTP library (OkHttp, a proxy, a test double) and pass it to
 * {@code MeetHourClient.builder().transport(...)}.
 *
 * <p>Implementations must be safe to call from several threads at once.
 */
public interface HttpTransport {

    /**
     * Sends the request and returns the response, whatever its status code.
     *
     * @throws IOException when no response was received (connection failure, timeout, interruption)
     */
    Response execute(Request request) throws IOException;

    /** An HTTP request: method, absolute URL, headers, optional body and timeout. */
    final class Request {
        private final String method;
        private final String url;
        private final Map<String, String> headers;
        private final byte[] body;
        private final long timeoutMillis;

        /**
         * @param method        HTTP method in upper case, e.g. {@code GET} or {@code POST}
         * @param url           absolute URL, query string included
         * @param headers       request headers (the map is copied)
         * @param body          request body, or null for none
         * @param timeoutMillis time allowed for the whole request in milliseconds; 0 or less for no limit
         */
        public Request(String method, String url, Map<String, String> headers, byte[] body, long timeoutMillis) {
            this.method = method;
            this.url = url;
            this.headers = Collections.unmodifiableMap(new LinkedHashMap<String, String>(headers));
            this.body = body;
            this.timeoutMillis = timeoutMillis;
        }

        public String method() {
            return method;
        }

        public String url() {
            return url;
        }

        public Map<String, String> headers() {
            return headers;
        }

        /** The body, or null when the request has none. */
        public byte[] body() {
            return body;
        }

        public long timeoutMillis() {
            return timeoutMillis;
        }
    }

    /** An HTTP response: status code and body bytes. */
    final class Response {
        private static final Charset UTF_8 = Charset.forName("UTF-8");

        private final int statusCode;
        private final byte[] body;

        public Response(int statusCode, byte[] body) {
            this.statusCode = statusCode;
            this.body = body == null ? new byte[0] : body;
        }

        public int statusCode() {
            return statusCode;
        }

        public byte[] body() {
            return body;
        }

        /** The body decoded as UTF-8. */
        public String bodyAsString() {
            return new String(body, UTF_8);
        }
    }
}
