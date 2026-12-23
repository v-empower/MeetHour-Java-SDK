package go.meethour.io.javasdk.types;

import java.util.HashMap;
import java.util.Map;

import com.google.gson.Gson;

/**
 * Body for the archive meeting API. Pass the meeting's Meet Hour meeting_id (the string returned
 * by schedule meeting, for example "MH...").
 */
public class ArchiveMeetings {

    private String meetingId;
    private Integer id;
    private Integer sendCalendarInvite;

    /** Archive the meeting with this meeting_id. */
    public ArchiveMeetings(String meetingId) {
        this.meetingId = meetingId;
    }

    /**
     * Archive by the meeting's internal numeric id. Kept for older code: prefer
     * {@link #ArchiveMeetings(String)} with the meeting_id.
     */
    @Deprecated
    public ArchiveMeetings(Integer id) {
        this.id = id;
    }

    /** 1 to send a calendar update to the attendees, 0 not to. */
    public ArchiveMeetings setSendCalendarInvite(Integer sendCalendarInvite) {
        this.sendCalendarInvite = sendCalendarInvite;
        return this;
    }

    public String prepare() {
        Map<String, Object> archiveMeetings = new HashMap<String, Object>();
        if (meetingId != null) {
            archiveMeetings.put("meeting_id", meetingId);
        } else {
            archiveMeetings.put("id", id);
        }
        if (sendCalendarInvite != null) {
            archiveMeetings.put("send_calendar_invite", sendCalendarInvite);
        }

        Gson gson = new Gson();

        return gson.toJson(archiveMeetings);
    }


}
