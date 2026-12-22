package go.meethour.io.javasdk.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.net.ServerSocket;

import org.junit.Test;

import go.meethour.io.javasdk.exceptions.MeetHourApiException;

public class ApiServicesTest {

    @Test
    public void networkFailureThrowsInsteadOfReturningNull() throws Exception {
        int port;
        try (ServerSocket socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }
        // Nothing listens on the port now: the connection is refused.
        try {
            ApiServices.postFetch("token", "user_details", "{}", null, "http://127.0.0.1:" + port);
            fail("Expected MeetHourApiException");
        } catch (MeetHourApiException e) {
            assertTrue(e.getMessage().contains("failed"));
        }
    }

    @Test
    public void endpointUrls() {
        assertEquals("https://api.meethour.io/api/v1.2/meeting/archivemeeting", ApiServices.apiEndpointUrl("archive_meetings"));
        assertEquals("https://api.meethour.io/oauth/token", ApiServices.apiEndpointUrl("login"));
    }
}
