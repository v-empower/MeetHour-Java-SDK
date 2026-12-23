package go.meethour.io.javasdk.services;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import go.meethour.io.javasdk.exceptions.MeetHourNetworkException;
import go.meethour.io.javasdk.http.HttpTransport;
import go.meethour.io.javasdk.http.HttpTransports;

import go.meethour.io.javasdk.types.AddContactType;
import go.meethour.io.javasdk.types.ArchiveMeetings;
import go.meethour.io.javasdk.types.CompletedMeetings;
import go.meethour.io.javasdk.types.ContactsType;
import go.meethour.io.javasdk.types.EditContactType;
import go.meethour.io.javasdk.types.EditMeeting;
import go.meethour.io.javasdk.types.GenerateJwt;
import go.meethour.io.javasdk.types.LoginType;
import go.meethour.io.javasdk.types.MissedMeetings;
import go.meethour.io.javasdk.types.RecordingsList;
import go.meethour.io.javasdk.types.RefreshToken;
import go.meethour.io.javasdk.types.ScheduleMeetingType;
import go.meethour.io.javasdk.types.TimeZone;
import go.meethour.io.javasdk.types.UpcomingMeetings;
import go.meethour.io.javasdk.types.UserDetails;
import go.meethour.io.javasdk.types.ViewMeeting;

/**
 * The 1.0.x API helper, kept so existing code keeps working.
 *
 * @deprecated Use {@link go.meethour.io.javasdk.MeetHourClient}: it covers every v1.2 endpoint,
 *             keeps its base URL and tokens per instance, throws typed exceptions instead of
 *             returning {@code null}, and refreshes an expired token automatically. Each method
 *             here names its replacement.
 */
@Deprecated
public class ApiServices {

    private static final String BASE_URL = "https://api.meethour.io";
    private static final String API_VERSION = "v1.2";

    public static String getApi_version() {
        return API_VERSION;
    }

    /** How long to wait for the connection, and for the whole request. */
    private static final long CONNECT_TIMEOUT_MILLIS = 30_000L;
    private static final long REQUEST_TIMEOUT_MILLIS = 60_000L;

    /** One shared transport: java.net.http where it exists, HttpURLConnection otherwise (Android). */
    private static final HttpTransport TRANSPORT = HttpTransports.defaultTransport(CONNECT_TIMEOUT_MILLIS);

    public ApiServices() {
    }

    public static String apiEndpointUrl(String endpoint) {
        return apiEndpointUrl(endpoint, BASE_URL);
    }

    static String apiEndpointUrl(String endpoint, String base_url) {
        switch (endpoint) {
            case "login":
                return base_url + "/oauth/token";
            case "add_contact":
                return base_url + "/api/" + API_VERSION + "/customer/addcontact";
            case "contacts":
                return base_url + "/api/" + API_VERSION + "/customer/contacts";
            case "edit_contact":
                return base_url + "/api/" + API_VERSION + "/customer/editcontact";
            case "edit_meeting":
                return base_url + "/api/" + API_VERSION + "/meeting/editmeeting";
            case "generate_jwt":
                return base_url + "/api/" + API_VERSION + "/getjwt";
            case "schedule_meeting":
                return base_url + "/api/" + API_VERSION + "/meeting/schedulemeeting";
            case "completed_meetings":
                return base_url + "/api/" + API_VERSION + "/meeting/completedmeetings";
            case "missed_meetings":
                return base_url + "/api/" + API_VERSION + "/meeting/missedmeetings";
            case "archive_meetings":
                return base_url + "/api/" + API_VERSION + "/meeting/archivemeeting";
            case "upcoming_meetings":
                return base_url + "/api/" + API_VERSION + "/meeting/upcomingmeetings";
            case "view_meetings":
                return base_url + "/api/" + API_VERSION + "/meeting/viewmeeting";
            case "recordings_list":
                return base_url + "/api/" + API_VERSION + "/customer/videorecordinglist";
            case "time_zone":
                return base_url + "/api/" + API_VERSION + "/getTimezone";
            case "refresh_token":
                return base_url + "/oauth/token";
            case "user_details":
                return base_url + "/api/" + API_VERSION + "/customer/user_details";

            default:
                return " ";
        }
    }

    private static String substitutePathParameter(String endpoint, String pathParam) {
        if (pathParam == null || pathParam.isEmpty()) {
            return endpoint;
        } else {
            return endpoint + "/" + pathParam;
        }
    }

    public static String getHeaders(String token) {
        if (!token.isEmpty()) {
            return "content-type: application/json\nAuthorization: Bearer " + token;
        } else {
            return "content-type: application/json";
        }
    }

    /**
     * Sends the request and returns the response body: the API's JSON, also for HTTP errors (4xx / 5xx),
     * which carry success = false and a message.
     *
     * @throws MeetHourNetworkException if the API could not be reached, the request timed out, or the thread
     *                                  was interrupted (earlier versions returned null without saying why).
     */
    public static String postFetch(String token, String endpoint, String body, String pathParam) {
        return postFetch(token, endpoint, body, pathParam, BASE_URL);
    }

    static String postFetch(String token, String endpoint, String body, String pathParam, String baseUrl) {
        String constructedUrl = substitutePathParameter(apiEndpointUrl(endpoint, baseUrl), pathParam);

        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Content-Type", "application/json");
        if (token != null && !token.trim().isEmpty()) {
            headers.put("Authorization", "Bearer " + token.trim());
        }

        try {
            HttpTransport.Response response = TRANSPORT.execute(new HttpTransport.Request("POST", constructedUrl,
                    headers, body.getBytes(StandardCharsets.UTF_8), REQUEST_TIMEOUT_MILLIS));
            return response.bodyAsString();
        } catch (InterruptedIOException e) {
            // Also thrown for timeouts; the transport keeps the interrupt flag set when the thread was interrupted.
            if (Thread.currentThread().isInterrupted()) {
                throw new MeetHourNetworkException("Meet Hour API request to " + constructedUrl + " was interrupted", e);
            }
            throw new MeetHourNetworkException("Meet Hour API request to " + constructedUrl + " failed: " + e, e);
        } catch (IOException e) {
            throw new MeetHourNetworkException("Meet Hour API request to " + constructedUrl + " failed: " + e, e);
        }
    }

    /** @deprecated Use {@code MeetHourClient.auth().login(...)}. */
    @Deprecated
    public String login(LoginType loginDetails) {
        String body = loginDetails.prepare();
        return postFetch("", "login", body, null);
    }

    /** @deprecated Use {@code MeetHourClient.contacts().addContact(...)}. */
    @Deprecated
    public String addcontact(AddContactType contactDetails, String access_token) {
        String body = contactDetails.prepare();
        return postFetch(access_token, "add_contact", body, null);
    }

    /** @deprecated Use {@code MeetHourClient.contacts().listContacts(...)}. */
    @Deprecated
    public String contacts(ContactsType contactObjects, String access_token) {

        String body = contactObjects.prepare();
        return postFetch(access_token, "contacts", body, null);
    }

    /** @deprecated Use {@code MeetHourClient.contacts().editContact(...)}. */
    @Deprecated
    public String editcontact(EditContactType contacts, String access_token) {
        String body = contacts.prepare();
        return postFetch(access_token, "edit_contact", body, null);
    }

    /** @deprecated Use {@code MeetHourClient.meetings().scheduleMeeting(...)}. */
    @Deprecated
    public String schedulemeeting(ScheduleMeetingType meeting, String access_token) {
        String body = meeting.prepare();
        return postFetch(access_token, "schedule_meeting", body, null);
    }

    /** @deprecated Use {@code MeetHourClient.meetings().editMeeting(...)}. */
    @Deprecated
    public String editmeeting(EditMeeting editmeeting, String access_token) {

        String body = editmeeting.prepare();
        return postFetch(access_token, "edit_meeting", body, null);
    }

    /** @deprecated Use {@code MeetHourClient.meetings().generateJwt(...)}. */
    @Deprecated
    public String generatejwt(GenerateJwt jwt, String access_token) {
        String body = jwt.prepare();
        return postFetch(access_token, "generate_jwt", body, null);

    }

    /** @deprecated Use {@code MeetHourClient.meetings().completedMeetings(...)}. */
    @Deprecated
    public String completedmeeting(CompletedMeetings completedmeeting, String access_token) {
        String body = completedmeeting.prepare();
        return postFetch(access_token, "completed_meetings", body, null);

    }

    /** @deprecated Use {@code MeetHourClient.meetings().upcomingMeetings(...)}. */
    @Deprecated
    public String upcomingmeeting(UpcomingMeetings upcomingmeeting, String access_token) {

        String body = upcomingmeeting.prepare();
        return postFetch(access_token, "upcoming_meetings", body, null);
    }

    /** @deprecated Use {@code MeetHourClient.meetings().missedMeetings(...)}. */
    @Deprecated
    public String missedmeeting(MissedMeetings missed, String access_token) {

        String body = missed.prepare();
        return postFetch(access_token, "missed_meetings", body, null);
    }

    /** @deprecated Use {@code MeetHourClient.meetings().archiveMeeting(...)}. */
    @Deprecated
    public String archivemeetings(ArchiveMeetings archive, String access_token) {

        String body = archive.prepare();
        return postFetch(access_token, "archive_meetings", body, null);
    }

    /** @deprecated Use {@code MeetHourClient.meetings().viewMeeting(...)}. */
    @Deprecated
    public String viewmeeting(ViewMeeting view, String access_token) {

        String body = view.prepare();
        return postFetch(access_token, "view_meetings", body, null);
    }

    /** @deprecated Use {@code MeetHourClient.recordings().listRecordings(...)}. */
    @Deprecated
    public String recordingList(RecordingsList record, String access_token) {
        String body = record.prepare();
        return postFetch(access_token, "recordings_list", body, null);
    }

    /** @deprecated Use {@code MeetHourClient.auth().refreshToken(...)}. */
    @Deprecated
    public String refreshtoken(RefreshToken refresh) {

        String body = refresh.prepare();
        return postFetch("", "refresh_token", body, null);
    }

    /** @deprecated Use {@code MeetHourClient.utility().getTimezones(...)}. */
    @Deprecated
    public String timeZone(TimeZone time, String access_token) {
        String body = time.prepare();
        return postFetch(access_token, "time_zone", body, null);

    }

    /** @deprecated Use {@code MeetHourClient.account().getUserDetails(...)}. */
    @Deprecated
    public String userdetails(UserDetails user, String access_token) {
        String body = user.prepare();
        return postFetch(access_token, "user_details", body, null);
    }
}
