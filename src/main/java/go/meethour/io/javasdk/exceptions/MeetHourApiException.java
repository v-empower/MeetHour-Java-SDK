package go.meethour.io.javasdk.exceptions;

/**
 * Thrown when a Meet Hour API call could not be completed: the server could not be reached, the
 * request timed out, or the calling thread was interrupted. HTTP error responses (4xx / 5xx) are
 * not exceptions: the API's JSON error body is returned as the method's result.
 */
public class MeetHourApiException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public MeetHourApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
