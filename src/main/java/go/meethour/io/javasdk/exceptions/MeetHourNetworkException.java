package go.meethour.io.javasdk.exceptions;

/** Thrown when the request could not be sent or no response was received. */
public class MeetHourNetworkException extends MeetHourException {
    private static final long serialVersionUID = 1L;

    public MeetHourNetworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
