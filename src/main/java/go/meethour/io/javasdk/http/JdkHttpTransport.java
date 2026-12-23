package go.meethour.io.javasdk.http;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

import go.meethour.io.javasdk.JvmOnly;

/**
 * {@link HttpTransport} on {@code java.net.http.HttpClient} (Java 11 and later). Not available on
 * Android: use {@link UrlConnectionTransport} there (the default picks it automatically).
 */
@JvmOnly
public final class JdkHttpTransport implements HttpTransport {

    private final HttpClient client;

    /** A new {@code HttpClient} with a 30 second connect timeout. */
    public JdkHttpTransport() {
        this(30_000L);
    }

    /** A new {@code HttpClient} with the given connect timeout in milliseconds. */
    public JdkHttpTransport(long connectTimeoutMillis) {
        HttpClient.Builder builder = HttpClient.newBuilder();
        if (connectTimeoutMillis > 0) {
            builder.connectTimeout(Duration.ofMillis(connectTimeoutMillis));
        }
        this.client = builder.build();
    }

    /** Uses your own client (proxy, TLS, executor); its settings are kept. */
    public JdkHttpTransport(HttpClient client) {
        if (client == null) {
            throw new NullPointerException("client");
        }
        this.client = client;
    }

    public HttpClient client() {
        return client;
    }

    @Override
    public Response execute(Request request) throws IOException {
        HttpRequest.Builder builder = HttpRequest.newBuilder().uri(URI.create(request.url()));
        if (request.timeoutMillis() > 0) {
            builder.timeout(Duration.ofMillis(request.timeoutMillis()));
        }
        for (Map.Entry<String, String> header : request.headers().entrySet()) {
            builder.header(header.getKey(), header.getValue());
        }
        byte[] body = request.body();
        if (body == null && "GET".equalsIgnoreCase(request.method())) {
            builder.GET();
        } else {
            builder.method(request.method(), body == null ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofByteArray(body));
        }
        try {
            HttpResponse<byte[]> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofByteArray());
            return new Response(response.statusCode(), response.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            InterruptedIOException interrupted = new InterruptedIOException("interrupted");
            interrupted.initCause(e);
            throw interrupted;
        }
    }
}
