package go.meethour.io.javasdk.types;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;

/**
 * Body for the edit meeting API. Only meeting_id is required: set the fields you want to change
 * with the setters (they return this, so calls can be chained), then pass the object to
 * ApiServices.editmeeting(). Fields left unset are not sent.
 */
public class EditMeeting {
    private String meeting_id;
    private String meeting_name;
    private String agenda;
    private String passcode;
    private String meeting_date;
    private String meeting_meridiem;
    private String meeting_time;
    private Integer durationHr;
    private Integer durationMin;
    private String timezone;
    private Integer isRecurring;
    private String recurringType;
    private Integer repeatInterval;
    private Integer weeklyWeekDays;
    private String monthlyBy;
    private String monthlyByDay;
    private String monthlyByWeekdayIndex;
    private String monthlyByWeekday;
    private List<Object> attend;
    private Integer enablePreRegistration;
    private String endBy;
    private String endDateTime;
    private List<Integer> groups;
    private List<Object> hostusers;
    private String instructions;
    private Integer isShowPortal;
    private String meetingAgenda;
    private String meetingTopic;
    private List<Object> oldAttend;
    private List<String> options;
    private String defaultRecordingStorage;
    private Integer sendCalendarInvite;

    public EditMeeting(String meeting_id) {
        this.meeting_id = meeting_id;
    }

    public EditMeeting setMeetingName(String meetingName) { this.meeting_name = meetingName; return this; }
    public EditMeeting setAgenda(String agenda) { this.agenda = agenda; return this; }
    public EditMeeting setPasscode(String passcode) { this.passcode = passcode; return this; }
    /** Date as dd-mm-yyyy. */
    public EditMeeting setMeetingDate(String meetingDate) { this.meeting_date = meetingDate; return this; }
    /** Time as hh:mm (12-hour clock), used with setMeetingMeridiem. */
    public EditMeeting setMeetingTime(String meetingTime) { this.meeting_time = meetingTime; return this; }
    /** AM or PM. */
    public EditMeeting setMeetingMeridiem(String meetingMeridiem) { this.meeting_meridiem = meetingMeridiem; return this; }
    public EditMeeting setDurationHr(Integer durationHr) { this.durationHr = durationHr; return this; }
    public EditMeeting setDurationMin(Integer durationMin) { this.durationMin = durationMin; return this; }
    public EditMeeting setTimezone(String timezone) { this.timezone = timezone; return this; }
    /** 1 for a recurring meeting, 0 for a one-time meeting. */
    public EditMeeting setIsRecurring(Integer isRecurring) { this.isRecurring = isRecurring; return this; }
    /** daily, weekly or monthly. */
    public EditMeeting setRecurringType(String recurringType) { this.recurringType = recurringType; return this; }
    public EditMeeting setRepeatInterval(Integer repeatInterval) { this.repeatInterval = repeatInterval; return this; }
    public EditMeeting setWeeklyWeekDays(Integer weeklyWeekDays) { this.weeklyWeekDays = weeklyWeekDays; return this; }
    public EditMeeting setMonthlyBy(String monthlyBy) { this.monthlyBy = monthlyBy; return this; }
    public EditMeeting setMonthlyByDay(String monthlyByDay) { this.monthlyByDay = monthlyByDay; return this; }
    public EditMeeting setMonthlyByWeekdayIndex(String monthlyByWeekdayIndex) { this.monthlyByWeekdayIndex = monthlyByWeekdayIndex; return this; }
    public EditMeeting setMonthlyByWeekday(String monthlyByWeekday) { this.monthlyByWeekday = monthlyByWeekday; return this; }
    /** END_DATETIME, END_TIMES or NO_END. */
    public EditMeeting setEndBy(String endBy) { this.endBy = endBy; return this; }
    public EditMeeting setEndDateTime(String endDateTime) { this.endDateTime = endDateTime; return this; }
    /** Contact IDs (numbers) or new attendees (objects with email, first_name, last_name). */
    public EditMeeting setAttend(List<Object> attend) { this.attend = attend; return this; }
    /** The attendees the meeting had before this edit, as returned by view meeting. */
    public EditMeeting setOldAttend(List<Object> oldAttend) { this.oldAttend = oldAttend; return this; }
    public EditMeeting setGroups(List<Integer> groups) { this.groups = groups; return this; }
    public EditMeeting setHostusers(List<Object> hostusers) { this.hostusers = hostusers; return this; }
    public EditMeeting setInstructions(String instructions) { this.instructions = instructions; return this; }
    public EditMeeting setIsShowPortal(Integer isShowPortal) { this.isShowPortal = isShowPortal; return this; }
    public EditMeeting setEnablePreRegistration(Integer enablePreRegistration) { this.enablePreRegistration = enablePreRegistration; return this; }
    public EditMeeting setMeetingTopic(String meetingTopic) { this.meetingTopic = meetingTopic; return this; }
    public EditMeeting setMeetingAgenda(String meetingAgenda) { this.meetingAgenda = meetingAgenda; return this; }
    /** Meeting options, for example ALLOW_GUEST, JOIN_ANYTIME, ENABLE_LOBBY. */
    public EditMeeting setOptions(List<String> options) { this.options = options; return this; }
    public EditMeeting setDefaultRecordingStorage(String defaultRecordingStorage) { this.defaultRecordingStorage = defaultRecordingStorage; return this; }
    public EditMeeting setSendCalendarInvite(Integer sendCalendarInvite) { this.sendCalendarInvite = sendCalendarInvite; return this; }

    public String getMeetingId() {
        return meeting_id;
    }

    public String prepare() {
        Map<String, Object> editMeeting = new HashMap<>();
        editMeeting.put("meeting_id", meeting_id);
        putIfSet(editMeeting, "meeting_name", meeting_name);
        putIfSet(editMeeting, "agenda", agenda);
        putIfSet(editMeeting, "passcode", passcode);
        putIfSet(editMeeting, "meeting_date", meeting_date);
        putIfSet(editMeeting, "meeting_time", meeting_time);
        putIfSet(editMeeting, "meeting_meridiem", meeting_meridiem);
        putIfSet(editMeeting, "duration_hr", durationHr);
        putIfSet(editMeeting, "duration_min", durationMin);
        putIfSet(editMeeting, "timezone", timezone);
        putIfSet(editMeeting, "is_recurring", isRecurring);
        putIfSet(editMeeting, "recurring_type", recurringType);
        putIfSet(editMeeting, "repeat_interval", repeatInterval);
        putIfSet(editMeeting, "weeklyWeekDays", weeklyWeekDays);
        putIfSet(editMeeting, "monthlyBy", monthlyBy);
        putIfSet(editMeeting, "monthlyByDay", monthlyByDay);
        putIfSet(editMeeting, "monthlyByWeekdayIndex", monthlyByWeekdayIndex);
        putIfSet(editMeeting, "monthlyByWeekday", monthlyByWeekday);
        putIfSet(editMeeting, "endBy", endBy);
        putIfSet(editMeeting, "end_date_time", endDateTime);
        putIfSet(editMeeting, "attend", attend);
        putIfSet(editMeeting, "old_attend", oldAttend);
        putIfSet(editMeeting, "groups", groups);
        putIfSet(editMeeting, "hostusers", hostusers);
        putIfSet(editMeeting, "instructions", instructions);
        putIfSet(editMeeting, "is_show_portal", isShowPortal);
        putIfSet(editMeeting, "enable_pre_registration", enablePreRegistration);
        putIfSet(editMeeting, "meeting_topic", meetingTopic);
        putIfSet(editMeeting, "meeting_agenda", meetingAgenda);
        putIfSet(editMeeting, "options", options);
        putIfSet(editMeeting, "default_recording_storage", defaultRecordingStorage);
        putIfSet(editMeeting, "send_calendar_invite", sendCalendarInvite);
        Gson gson = new Gson();
        return gson.toJson(editMeeting);
    }

    private static void putIfSet(Map<String, Object> map, String key, Object value) {
        if (value != null) {
            map.put(key, value);
        }
    }
}
