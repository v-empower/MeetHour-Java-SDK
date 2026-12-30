package go.meethour.io.javasdk.exceptions;

/**
 * Base class of every exception the SDK throws. Unchecked, so callers can catch it
 * where it suits them.
 */
public class MeetHourException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public MeetHourException(String message) {
        super(message);
    }

    public MeetHourException(String message, Throwable cause) {
        super(message, cause);
    }
}
