package go.meethour.io.javasdk.types;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;

/**
 * Request body for {@code meeting/editmeeting}. {@link #prepare()} sends the API's field names
 * ({@code duration_hr}, {@code is_show_portal}, {@code end_date_time}, ...); fields left null are not sent.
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
    // Presentation mode, share audio, share video: 1 = on, 0 = off, null = not sent.
    // Not sent on schedule means on; not sent on edit keeps the saved value.
    private Integer presentationMode;
    private Integer shareAudio;
    private Integer shareVideo;
    private String videoQuality;
    private String defaultRecordingStorage;
    private Integer sendCalendarInvite;

    public EditMeeting(String meeting_id) {
        this.meeting_id = meeting_id;
    }

    public String getMeetingId() {
        return meeting_id;
    }

    public EditMeeting setMeetingName(String meeting_name) {
        this.meeting_name = meeting_name;
        return this;
    }

    public String getMeetingName() {
        return meeting_name;
    }

    public EditMeeting setAgenda(String agenda) {
        this.agenda = agenda;
        return this;
    }

    public String getAgenda() {
        return agenda;
    }

    public EditMeeting setPasscode(String passcode) {
        this.passcode = passcode;
        return this;
    }

    public String getPasscode() {
        return passcode;
    }

    public EditMeeting setMeetingDate(String meeting_date) {
        this.meeting_date = meeting_date;
        return this;
    }

    public String getMeetingDate() {
        return meeting_date;
    }

    public EditMeeting setMeetingMeridiem(String meeting_meridiem) {
        this.meeting_meridiem = meeting_meridiem;
        return this;
    }

    public String getMeetingMeridiem() {
        return meeting_meridiem;
    }

    public EditMeeting setMeetingTime(String meeting_time) {
        this.meeting_time = meeting_time;
        return this;
    }

    public String getMeetingTime() {
        return meeting_time;
    }

    public EditMeeting setDurationHr(Integer durationHr) {
        this.durationHr = durationHr;
        return this;
    }

    public Integer getDurationHr() {
        return durationHr;
    }

    public EditMeeting setDurationMin(Integer durationMin) {
        this.durationMin = durationMin;
        return this;
    }

    public Integer getDurationMin() {
        return durationMin;
    }

    public EditMeeting setTimezone(String timezone) {
        this.timezone = timezone;
        return this;
    }

    public String getTimezone() {
        return timezone;
    }

    public EditMeeting setIsRecurring(Integer isRecurring) {
        this.isRecurring = isRecurring;
        return this;
    }

    public Integer getIsRecurring() {
        return isRecurring;
    }

    public EditMeeting setRecurringType(String recurringType) {
        this.recurringType = recurringType;
        return this;
    }

    public String getRecurringType() {
        return recurringType;
    }

    public EditMeeting setRepeatInterval(Integer repeatInterval) {
        this.repeatInterval = repeatInterval;
        return this;
    }

    public Integer getRepeatInterval() {
        return repeatInterval;
    }

    public EditMeeting setAttend(List<Object> attend) {
        this.attend = attend;
        return this;
    }

    public List<Object> getAttend() {
        return attend;
    }

    public EditMeeting setEnablePreRegistration(Integer enablePreRegistration) {
        this.enablePreRegistration = enablePreRegistration;
        return this;
    }

    public Integer getEnablePreRegistration() {
        return enablePreRegistration;
    }

    public EditMeeting setEndBy(String endBy) {
        this.endBy = endBy;
        return this;
    }

    public String getEndBy() {
        return endBy;
    }

    public EditMeeting setEndDateTime(String endDateTime) {
        this.endDateTime = endDateTime;
        return this;
    }

    public String getEndDateTime() {
        return endDateTime;
    }

    public EditMeeting setGroups(List<Integer> groups) {
        this.groups = groups;
        return this;
    }

    public List<Integer> getGroups() {
        return groups;
    }

    public EditMeeting setHostusers(List<Object> hostusers) {
        this.hostusers = hostusers;
        return this;
    }

    public List<Object> getHostusers() {
        return hostusers;
    }

    public EditMeeting setInstructions(String instructions) {
        this.instructions = instructions;
        return this;
    }

    public String getInstructions() {
        return instructions;
    }

    public EditMeeting setIsShowPortal(Integer isShowPortal) {
        this.isShowPortal = isShowPortal;
        return this;
    }

    public Integer getIsShowPortal() {
        return isShowPortal;
    }

    public EditMeeting setMeetingAgenda(String meetingAgenda) {
        this.meetingAgenda = meetingAgenda;
        return this;
    }

    public String getMeetingAgenda() {
        return meetingAgenda;
    }

    public EditMeeting setMeetingTopic(String meetingTopic) {
        this.meetingTopic = meetingTopic;
        return this;
    }

    public String getMeetingTopic() {
        return meetingTopic;
    }

    public EditMeeting setOldAttend(List<Object> oldAttend) {
        this.oldAttend = oldAttend;
        return this;
    }

    public List<Object> getOldAttend() {
        return oldAttend;
    }

    public EditMeeting setOptions(List<String> options) {
        this.options = options;
        return this;
    }

    public List<String> getOptions() {
        return options;
    }

    /** {@code presentation_mode}: 1 on, 0 off, null not sent. Needs the Meet Hour portal release with this option; older servers ignore it. */
    public EditMeeting setPresentationMode(Integer presentationMode) {
        this.presentationMode = presentationMode;
        return this;
    }

    public Integer getPresentationMode() {
        return presentationMode;
    }

    /** {@code share_audio}: 1 on, 0 off, null not sent. */
    public EditMeeting setShareAudio(Integer shareAudio) {
        this.shareAudio = shareAudio;
        return this;
    }

    public Integer getShareAudio() {
        return shareAudio;
    }

    /** {@code share_video}: 1 on, 0 off, null not sent. */
    public EditMeeting setShareVideo(Integer shareVideo) {
        this.shareVideo = shareVideo;
        return this;
    }

    public Integer getShareVideo() {
        return shareVideo;
    }

    /**
     * Optional. Video quality for this meeting: "auto", "1080" (Full HD), "2160" (Ultra HD / 4K), or "" for the
     * account's Config Settings. Not set (null): not sent (the meeting keeps its saved value). 1080 / 2160 need the meeting owner's plan
     * (Developer, Webinar, Enterprise, Enterprise Self Host) or exclusive access, otherwise the API answers code
     * 1151; an unknown value answers 1152.
     */
    public EditMeeting setVideoQuality(String videoQuality) {
        this.videoQuality = videoQuality;
        return this;
    }

    public String getVideoQuality() {
        return videoQuality;
    }

    /**
     * Weekday for a weekly recurring meeting. The API takes an array, so it is sent as a one-item array.
     */
    public EditMeeting setWeeklyWeekDays(Integer weeklyWeekDays) {
        this.weeklyWeekDays = weeklyWeekDays;
        return this;
    }

    public Integer getWeeklyWeekDays() {
        return weeklyWeekDays;
    }

    public EditMeeting setMonthlyBy(String monthlyBy) {
        this.monthlyBy = monthlyBy;
        return this;
    }

    public String getMonthlyBy() {
        return monthlyBy;
    }

    public EditMeeting setMonthlyByDay(String monthlyByDay) {
        this.monthlyByDay = monthlyByDay;
        return this;
    }

    public String getMonthlyByDay() {
        return monthlyByDay;
    }

    /** Sent as {@code montlyByWeekdayIndex}, the edit meeting API's spelling. */
    public EditMeeting setMonthlyByWeekdayIndex(String monthlyByWeekdayIndex) {
        this.monthlyByWeekdayIndex = monthlyByWeekdayIndex;
        return this;
    }

    public String getMonthlyByWeekdayIndex() {
        return monthlyByWeekdayIndex;
    }

    /** Sent as {@code montlyByWeekday}, the edit meeting API's spelling. */
    public EditMeeting setMonthlyByWeekday(String monthlyByWeekday) {
        this.monthlyByWeekday = monthlyByWeekday;
        return this;
    }

    public String getMonthlyByWeekday() {
        return monthlyByWeekday;
    }

    public EditMeeting setDefaultRecordingStorage(String defaultRecordingStorage) {
        this.defaultRecordingStorage = defaultRecordingStorage;
        return this;
    }

    public String getDefaultRecordingStorage() {
        return defaultRecordingStorage;
    }

    public EditMeeting setSendCalendarInvite(Integer sendCalendarInvite) {
        this.sendCalendarInvite = sendCalendarInvite;
        return this;
    }

    public Integer getSendCalendarInvite() {
        return sendCalendarInvite;
    }

    public String prepare() {
        Map<String, Object> editMeeting = new HashMap<>();
        editMeeting.put("meeting_id", meeting_id);
        editMeeting.put("meeting_date", meeting_date);
        editMeeting.put("meeting_meridiem", meeting_meridiem);
        editMeeting.put("meeting_name", meeting_name);
        editMeeting.put("meeting_time", meeting_time);
        editMeeting.put("passcode", passcode);
        editMeeting.put("is_show_portal", isShowPortal);
        editMeeting.put("timezone", timezone);
        if (attend != null)
            editMeeting.put("attend", attend);
        if (agenda != null)
            editMeeting.put("agenda", agenda);
        if (durationHr != null)
            editMeeting.put("duration_hr", durationHr);
        if (durationMin != null)
            editMeeting.put("duration_min", durationMin);
        if (enablePreRegistration != null)
            editMeeting.put("enable_pre_registration", enablePreRegistration);
        if (endBy != null)
            editMeeting.put("endBy", endBy);
        if (endDateTime != null)
            editMeeting.put("end_date_time", endDateTime);
        if (instructions != null)
            editMeeting.put("instructions", instructions);
        if (groups != null)
            editMeeting.put("groups", groups);
        if (hostusers != null)
            editMeeting.put("hostusers", hostusers);
        if (meetingAgenda != null)
            editMeeting.put("meeting_agenda", meetingAgenda);
        if (meetingTopic != null)
            editMeeting.put("meeting_topic", meetingTopic);
        if (oldAttend != null)
            editMeeting.put("old_attend", oldAttend);
        if (options != null)
            editMeeting.put("options", options);
        if (isRecurring != null)
            editMeeting.put("is_recurring", isRecurring);
        if (repeatInterval != null)
            editMeeting.put("repeat_interval", repeatInterval);
        if (recurringType != null)
            editMeeting.put("recurring_type", recurringType);
        if (presentationMode != null)
            editMeeting.put("presentation_mode", presentationMode);
        if (shareAudio != null)
            editMeeting.put("share_audio", shareAudio);
        if (shareVideo != null)
            editMeeting.put("share_video", shareVideo);
        if (videoQuality != null)
            editMeeting.put("video_quality", videoQuality);
        if (weeklyWeekDays != null)
            editMeeting.put("weeklyWeekDays", java.util.Collections.singletonList(weeklyWeekDays));
        if (monthlyBy != null)
            editMeeting.put("monthlyBy", monthlyBy);
        if (monthlyByDay != null)
            editMeeting.put("monthlyByDay", monthlyByDay);
        if (monthlyByWeekday != null)
            editMeeting.put("montlyByWeekday", monthlyByWeekday);
        if (monthlyByWeekdayIndex != null)
            editMeeting.put("montlyByWeekdayIndex", monthlyByWeekdayIndex);
        if (defaultRecordingStorage != null)
            editMeeting.put("default_recording_storage", defaultRecordingStorage);
        if (sendCalendarInvite != null)
            editMeeting.put("send_calendar_invite", sendCalendarInvite);
        Gson gson = new Gson();
        return gson.toJson(editMeeting);
    }
}
