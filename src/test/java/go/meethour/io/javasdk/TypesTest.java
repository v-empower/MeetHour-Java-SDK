package go.meethour.io.javasdk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import go.meethour.io.javasdk.types.ArchiveMeetings;
import go.meethour.io.javasdk.types.CompletedMeetings;
import go.meethour.io.javasdk.types.EditMeeting;
import go.meethour.io.javasdk.types.ScheduleMeetingType;

/** Offline tests of the request bodies: nothing is sent to the Meet Hour API. */
public class TypesTest {

    @Test
    public void archiveSendsMeetingId() {
        JSONObject body = new JSONObject(new ArchiveMeetings("MH123").prepare());
        assertEquals("MH123", body.getString("meeting_id"));
        assertFalse(body.has("id"));
    }

    @Test
    @SuppressWarnings("deprecation")
    public void archiveByNumericIdStillWorks() {
        JSONObject body = new JSONObject(new ArchiveMeetings(42).setSendCalendarInvite(1).prepare());
        assertEquals(42, body.getInt("id"));
        assertEquals(1, body.getInt("send_calendar_invite"));
    }

    @Test
    public void editMeetingUsesApiFieldNames() {
        JSONObject body = new JSONObject(new EditMeeting("MH123")
                .setMeetingName("Weekly sync")
                .setDurationHr(1)
                .setDurationMin(30)
                .setIsShowPortal(1)
                .setIsRecurring(1)
                .setRecurringType("weekly")
                .setRepeatInterval(1)
                .setEndBy("END_DATETIME")
                .setEndDateTime("31-12-2027")
                .setOldAttend(Arrays.<Object>asList(5))
                .setMeetingAgenda("Plan")
                .setOptions(Arrays.asList("ALLOW_GUEST"))
                .prepare());
        assertEquals("MH123", body.getString("meeting_id"));
        assertEquals("Weekly sync", body.getString("meeting_name"));
        assertEquals(1, body.getInt("duration_hr"));
        assertEquals(30, body.getInt("duration_min"));
        assertEquals(1, body.getInt("is_show_portal"));
        assertEquals(1, body.getInt("is_recurring"));
        assertEquals("weekly", body.getString("recurring_type"));
        assertEquals(1, body.getInt("repeat_interval"));
        assertEquals("END_DATETIME", body.getString("endBy"));
        assertEquals("31-12-2027", body.getString("end_date_time"));
        assertEquals(5, body.getJSONArray("old_attend").getInt(0));
        assertEquals("Plan", body.getString("meeting_agenda"));
        assertEquals("ALLOW_GUEST", body.getJSONArray("options").getString(0));
        for (String camel : new String[] {"isShowPortal", "durationHr", "endDateTime", "oldAttend", "meetingAgenda"}) {
            assertFalse(body.has(camel), camel + " must not be sent");
        }
    }

    @Test
    public void editMeetingRecurrenceAndInviteFields() {
        JSONObject body = new JSONObject(new EditMeeting("MH123")
                .setWeeklyWeekDays(3)
                .setMonthlyBy("weekday")
                .setMonthlyByDay("15")
                .setMonthlyByWeekday("2")
                .setMonthlyByWeekdayIndex("1")
                .setDefaultRecordingStorage("Local")
                .setSendCalendarInvite(1)
                .prepare());
        assertEquals(3, body.getJSONArray("weeklyWeekDays").getInt(0));
        assertEquals("weekday", body.getString("monthlyBy"));
        assertEquals("15", body.getString("monthlyByDay"));
        // The edit meeting API spells these two without the "h".
        assertEquals("2", body.getString("montlyByWeekday"));
        assertEquals("1", body.getString("montlyByWeekdayIndex"));
        assertEquals("Local", body.getString("default_recording_storage"));
        assertEquals(1, body.getInt("send_calendar_invite"));
    }

    @Test
    public void editMeetingSendsOnlyWhatWasSet() {
        JSONObject body = new JSONObject(new EditMeeting("MH123").setPasscode("1234").prepare());
        assertEquals(2, body.length());
        assertEquals("1234", body.getString("passcode"));
    }

    @Test
    public void completedMeetingsSetters() {
        JSONObject body = new JSONObject(new CompletedMeetings().setLimit(10).setPage(2).setShowAll(1).prepare());
        assertEquals(10, body.getInt("limit"));
        assertEquals(2, body.getInt("page"));
        assertEquals(1, body.getInt("show_all"));
        assertTrue(new JSONObject(new CompletedMeetings().prepare()).isEmpty());
    }

    @Test
    public void scheduleMeetingOptionalFields() {
        JSONObject body = new JSONObject(new ScheduleMeetingType("Sync", "123456", "10:00", "AM", "24-12-2026",
                "Asia/Kolkata", 1, 0, null, null, null)
                .setDurationHr(1)
                .setEndBy("END_DATETIME")
                .setEndDateTime("31-12-2027")
                .setMeetingAgenda("Plan")
                .prepare());
        assertEquals(1, body.getInt("duration_hr"));
        assertEquals("31-12-2027", body.getString("end_date_time"));
        assertFalse(body.has("endDateTime"));
        assertEquals("Plan", body.getString("meeting_agenda"));
    }

    @Test
    public void videoQualityIsSentOnlyWhenSet() {
        ScheduleMeetingType schedule = new ScheduleMeetingType("Sync", "123456", "10:00", "AM", "24-12-2026",
                "Asia/Kolkata", 1, 0, null, null, null);
        assertFalse(new JSONObject(schedule.prepare()).has("video_quality"));
        assertEquals("1080", new JSONObject(schedule.setVideoQuality("1080").prepare()).getString("video_quality"));

        EditMeeting edit = new EditMeeting("MH123");
        assertFalse(new JSONObject(edit.prepare()).has("video_quality"));
        // "" (the account's Config Settings) is a value, so it is sent.
        assertEquals("", new JSONObject(edit.setVideoQuality("").prepare()).getString("video_quality"));
    }
}
