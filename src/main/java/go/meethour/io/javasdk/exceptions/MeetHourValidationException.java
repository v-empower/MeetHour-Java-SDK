package go.meethour.io.javasdk.exceptions;

import java.util.Collections;
import java.util.List;

/** Thrown before sending a request when required fields are missing. */
public class MeetHourValidationException extends MeetHourException {
    private static final long serialVersionUID = 1L;

    private final String endpoint;
    private final List<String> missingFields;

    public MeetHourValidationException(String endpoint, List<String> missingFields) {
        super(endpoint + ": missing required field(s): " + join(missingFields));
        this.endpoint = endpoint;
        this.missingFields = Collections.unmodifiableList(missingFields);
    }

    private static String join(List<String> fields) {
        StringBuilder sb = new StringBuilder();
        for (String field : fields) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(field);
        }
        return sb.toString();
    }

    /** Catalogue name of the method that was called. */
    public String getEndpoint() {
        return endpoint;
    }

    /** Names of the required fields that were missing or null. */
    public List<String> getMissingFields() {
        return missingFields;
    }
}
