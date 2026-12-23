package go.meethour.io.javasdk.http;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.Map;

/**
 * {@link HttpTransport} on {@link HttpURLConnection}: works on Java 8 and later and on Android 7.0
 * (API 24) and later, with no extra dependency.
 *
 * <p>Override {@link #openConnection(URL)} to set a proxy, an {@code SSLSocketFactory} or other
 * connection settings.
 */
public class UrlConnectionTransport implements HttpTransport {

    private final long connectTimeoutMillis;

    /** Connect timeout = the request's timeout. */
    public UrlConnectionTransport() {
        this(0);
    }

    /**
     * @param connectTimeoutMillis connect timeout in milliseconds; 0 or less uses the request's timeout
     */
    public UrlConnectionTransport(long connectTimeoutMillis) {
        this.connectTimeoutMillis = connectTimeoutMillis;
    }

    /** Opens the connection for a request; override to customise it. */
    protected HttpURLConnection openConnection(URL url) throws IOException {
        URLConnection connection = url.openConnection();
        if (!(connection instanceof HttpURLConnection)) {
            throw new IOException("Not an HTTP URL: " + url);
        }
        return (HttpURLConnection) connection;
    }

    @Override
    public Response execute(Request request) throws IOException {
        HttpURLConnection connection = openConnection(new URL(request.url()));
        try {
            int requestTimeout = toInt(request.timeoutMillis());
            int connectTimeout = connectTimeoutMillis > 0 ? toInt(connectTimeoutMillis) : requestTimeout;
            connection.setConnectTimeout(connectTimeout);
            connection.setReadTimeout(requestTimeout);
            connection.setUseCaches(false);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestMethod(request.method());
            for (Map.Entry<String, String> header : request.headers().entrySet()) {
                connection.setRequestProperty(header.getKey(), header.getValue());
            }
            byte[] body = request.body();
            if (body != null) {
                connection.setDoOutput(true);
                OutputStream out = connection.getOutputStream();
                try {
                    out.write(body);
                } finally {
                    out.close();
                }
            }
            int status = connection.getResponseCode();
            return new Response(status, readBody(connection, status));
        } finally {
            connection.disconnect();
        }
    }

    private static byte[] readBody(HttpURLConnection connection, int status) throws IOException {
        InputStream in;
        if (status >= 400) {
            in = connection.getErrorStream();
        } else {
            try {
                in = connection.getInputStream();
            } catch (IOException e) {
                in = connection.getErrorStream();
                if (in == null) {
                    throw e;
                }
            }
        }
        if (in == null) {
            return new byte[0];
        }
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) != -1) {
                out.write(buffer, 0, n);
            }
            return out.toByteArray();
        } finally {
            in.close();
        }
    }

    private static int toInt(long millis) {
        if (millis <= 0) {
            return 0;
        }
        return millis > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) millis;
    }
}
