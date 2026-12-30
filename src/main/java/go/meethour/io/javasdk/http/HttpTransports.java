package go.meethour.io.javasdk.http;

/**
 * Chooses the {@link HttpTransport} a client uses when none is given.
 *
 * <p>{@code java.net.http} ({@link JdkHttpTransport}) when the running Java has it, otherwise
 * {@code HttpURLConnection} ({@link UrlConnectionTransport}), which is what Android gets. The system
 * property {@value #TRANSPORT_PROPERTY} set to {@code urlconnection} or {@code jdk} forces one.
 */
public final class HttpTransports {

    /** System property that forces a transport: {@code urlconnection} or {@code jdk}. */
    public static final String TRANSPORT_PROPERTY = "meethour.http.transport";

    private static final String JDK_TRANSPORT = "go.meethour.io.javasdk.http.JdkHttpTransport";

    private HttpTransports() {
    }

    /** Whether {@code java.net.http.HttpClient} exists in this runtime (false on Android). */
    public static boolean isJavaNetHttpAvailable() {
        try {
            Class.forName("java.net.http.HttpClient", false, HttpTransports.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        } catch (LinkageError e) {
            return false;
        }
    }

    /**
     * The default transport.
     *
     * @param connectTimeoutMillis connect timeout in milliseconds; 0 or less for the transport's default
     */
    public static HttpTransport defaultTransport(long connectTimeoutMillis) {
        String forced = forcedTransport();
        if (!"urlconnection".equals(forced) && isJavaNetHttpAvailable()) {
            try {
                Class<?> type = Class.forName(JDK_TRANSPORT);
                return (HttpTransport) type.getConstructor(long.class).newInstance(connectTimeoutMillis);
            } catch (ReflectiveOperationException e) {
                if ("jdk".equals(forced)) {
                    throw new IllegalStateException("java.net.http transport could not be created", e);
                }
            } catch (LinkageError e) {
                if ("jdk".equals(forced)) {
                    throw new IllegalStateException("java.net.http transport could not be created", e);
                }
            }
        } else if ("jdk".equals(forced)) {
            throw new IllegalStateException(TRANSPORT_PROPERTY + "=jdk but java.net.http is not available");
        }
        return new UrlConnectionTransport(connectTimeoutMillis);
    }

    private static String forcedTransport() {
        try {
            String value = System.getProperty(TRANSPORT_PROPERTY);
            return value == null ? null : value.trim().toLowerCase(java.util.Locale.ROOT);
        } catch (SecurityException e) {
            return null;
        }
    }
}
