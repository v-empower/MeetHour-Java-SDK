package go.meethour.io.javasdk.services;

import java.util.Map;

import com.google.gson.JsonObject;

import go.meethour.io.javasdk.MeetHourClient;

/** Endpoints of the {@code meetings} module. Obtain it with {@code client.meetings()}. */
public final class MeetingsService extends BaseService {

    public MeetingsService(MeetHourClient client) {
        super(client);
    }

    /**
     * POST {@code /api/{apiVersion}/getjwt}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code app_user_email}, {@code app_user_id}, {@code app_user_name}, {@code config}, {@code contact_id}, {@code is_host}, {@code role}, {@code ui_config}.
     */
    public JsonObject generateJwt(Map<String, ?> params) {
        return call("generateJwt", params);
    }

    /**
     * POST {@code /api/{apiVersion}/getjwt}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code app_user_email}, {@code app_user_id}, {@code app_user_name}, {@code config}, {@code contact_id}, {@code is_host}, {@code role}, {@code ui_config}.
     */
    public JsonObject generateJwt(Object request) {
        return call("generateJwt", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/upcomingmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject upcomingMeetings(Map<String, ?> params) {
        return call("upcomingMeetings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/upcomingmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject upcomingMeetings(Object request) {
        return call("upcomingMeetings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/upcomingmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject upcomingMeetings() {
        return call("upcomingMeetings", null);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/completedmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject completedMeetings(Map<String, ?> params) {
        return call("completedMeetings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/completedmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject completedMeetings(Object request) {
        return call("completedMeetings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/completedmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject completedMeetings() {
        return call("completedMeetings", null);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/missedmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject missedMeetings(Map<String, ?> params) {
        return call("missedMeetings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/missedmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject missedMeetings(Object request) {
        return call("missedMeetings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/missedmeetings}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject missedMeetings() {
        return call("missedMeetings", null);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/personalroom}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject personalRoom(Map<String, ?> params) {
        return call("personalRoom", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/personalroom}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject personalRoom(Object request) {
        return call("personalRoom", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/personalroom}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject personalRoom() {
        return call("personalRoom", null);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/deletemeeting}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code occurrence_id}.
     */
    public JsonObject deleteMeeting(Map<String, ?> params) {
        return call("deleteMeeting", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/deletemeeting}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code occurrence_id}.
     */
    public JsonObject deleteMeeting(Object request) {
        return call("deleteMeeting", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/removeAttendeeMeeting}.
     * <p>Required: {@code id}.<br>Optional: none.
     */
    public JsonObject removeAttendee(Map<String, ?> params) {
        return call("removeAttendee", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/removeAttendeeMeeting}.
     * <p>Required: {@code id}.<br>Optional: none.
     */
    public JsonObject removeAttendee(Object request) {
        return call("removeAttendee", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/schedulemeeting}.
     * <p>Required: {@code duration_hr}, {@code duration_min}, {@code meeting_date}, {@code meeting_meridiem}, {@code meeting_name}, {@code meeting_time}, {@code passcode}, {@code timezone}.<br>Optional: {@code additional_webinar_fields}, {@code agenda}, {@code allow_join_before}, {@code attend}, {@code client_app_meeting}, {@code default_recording_storage}, {@code enable_pre_registration}, {@code enable_visitors_mode}, {@code endBy}, {@code end_date_time}, {@code end_times}, {@code ghostusers}, {@code groups}, {@code hostusers}, {@code instructions}, {@code is_recurring}, {@code is_show_portal}, {@code live_stream_settings}, {@code meeting_agenda}, {@code meeting_id}, {@code meeting_image}, {@code meeting_settings}, {@code meeting_topic}, {@code monthlyBy}, {@code monthlyByDay}, {@code monthlyByWeekday}, {@code monthlyByWeekdayIndex}, {@code montlyByWeekday}, {@code montlyByWeekdayIndex}, {@code options}, {@code recurring_type}, {@code repeat_interval}, {@code send_calendar_invite}, {@code show_in_portal}, {@code subscription_id}, {@code visitors_auto_promote}, {@code visitors_toggle_mode}, {@code weeklyWeekDays}.
     */
    public JsonObject scheduleMeeting(Map<String, ?> params) {
        return call("scheduleMeeting", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/schedulemeeting}.
     * <p>Required: {@code duration_hr}, {@code duration_min}, {@code meeting_date}, {@code meeting_meridiem}, {@code meeting_name}, {@code meeting_time}, {@code passcode}, {@code timezone}.<br>Optional: {@code additional_webinar_fields}, {@code agenda}, {@code allow_join_before}, {@code attend}, {@code client_app_meeting}, {@code default_recording_storage}, {@code enable_pre_registration}, {@code enable_visitors_mode}, {@code endBy}, {@code end_date_time}, {@code end_times}, {@code ghostusers}, {@code groups}, {@code hostusers}, {@code instructions}, {@code is_recurring}, {@code is_show_portal}, {@code live_stream_settings}, {@code meeting_agenda}, {@code meeting_id}, {@code meeting_image}, {@code meeting_settings}, {@code meeting_topic}, {@code monthlyBy}, {@code monthlyByDay}, {@code monthlyByWeekday}, {@code monthlyByWeekdayIndex}, {@code montlyByWeekday}, {@code montlyByWeekdayIndex}, {@code options}, {@code recurring_type}, {@code repeat_interval}, {@code send_calendar_invite}, {@code show_in_portal}, {@code subscription_id}, {@code visitors_auto_promote}, {@code visitors_toggle_mode}, {@code weeklyWeekDays}.
     */
    public JsonObject scheduleMeeting(Object request) {
        return call("scheduleMeeting", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/editmeeting}.
     * <p>Required: {@code duration_hr}, {@code duration_min}, {@code meeting_date}, {@code meeting_id}, {@code meeting_meridiem}, {@code meeting_time}, {@code timezone}.<br>Optional: {@code additional_webinar_fields}, {@code agenda}, {@code allow_join_before}, {@code allow_join_before_host}, {@code attend}, {@code default_recording_storage}, {@code enable_pre_registration}, {@code enable_visitors_mode}, {@code endBy}, {@code end_date_time}, {@code end_times}, {@code ghostusers}, {@code groups}, {@code hostusers}, {@code instructions}, {@code is_recurring}, {@code is_show_portal}, {@code live_stream_settings}, {@code meeting_agenda}, {@code meeting_name}, {@code meeting_settings}, {@code meeting_topic}, {@code monthlyBy}, {@code monthlyByDay}, {@code montlyByWeekday}, {@code montlyByWeekdayIndex}, {@code old_attend}, {@code options}, {@code passcode}, {@code recipientUpdateChoice}, {@code recurring_type}, {@code repeat_interval}, {@code send_calendar_invite}, {@code show_in_portal}, {@code subscription_id}, {@code visitors_auto_promote}, {@code visitors_toggle_mode}, {@code weeklyWeekDays}.
     */
    public JsonObject editMeeting(Map<String, ?> params) {
        return call("editMeeting", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/editmeeting}.
     * <p>Required: {@code duration_hr}, {@code duration_min}, {@code meeting_date}, {@code meeting_id}, {@code meeting_meridiem}, {@code meeting_time}, {@code timezone}.<br>Optional: {@code additional_webinar_fields}, {@code agenda}, {@code allow_join_before}, {@code allow_join_before_host}, {@code attend}, {@code default_recording_storage}, {@code enable_pre_registration}, {@code enable_visitors_mode}, {@code endBy}, {@code end_date_time}, {@code end_times}, {@code ghostusers}, {@code groups}, {@code hostusers}, {@code instructions}, {@code is_recurring}, {@code is_show_portal}, {@code live_stream_settings}, {@code meeting_agenda}, {@code meeting_name}, {@code meeting_settings}, {@code meeting_topic}, {@code monthlyBy}, {@code monthlyByDay}, {@code montlyByWeekday}, {@code montlyByWeekdayIndex}, {@code old_attend}, {@code options}, {@code passcode}, {@code recipientUpdateChoice}, {@code recurring_type}, {@code repeat_interval}, {@code send_calendar_invite}, {@code show_in_portal}, {@code subscription_id}, {@code visitors_auto_promote}, {@code visitors_toggle_mode}, {@code weeklyWeekDays}.
     */
    public JsonObject editMeeting(Object request) {
        return call("editMeeting", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/viewmeeting}.
     * <p>Required: {@code meeting_id}.<br>Optional: none.
     */
    public JsonObject viewMeeting(Map<String, ?> params) {
        return call("viewMeeting", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/viewmeeting}.
     * <p>Required: {@code meeting_id}.<br>Optional: none.
     */
    public JsonObject viewMeeting(Object request) {
        return call("viewMeeting", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/totalparticipants}.
     * <p>Required: none.<br>Optional: {@code meeting_id}.
     */
    public JsonObject totalParticipants(Map<String, ?> params) {
        return call("totalParticipants", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/totalparticipants}.
     * <p>Required: none.<br>Optional: {@code meeting_id}.
     */
    public JsonObject totalParticipants(Object request) {
        return call("totalParticipants", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/totalparticipants}.
     * <p>Required: none.<br>Optional: {@code meeting_id}.
     */
    public JsonObject totalParticipants() {
        return call("totalParticipants", null);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/moderatoroptions}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code ALLOW_GUEST}, {@code ALLOW_JOIN_BEFORE_HOST}, {@code AUTO_CAPTION_ON_RECORDING}, {@code AUTO_START_LIVESTREAMING}, {@code AUTO_START_RECORDING}, {@code AUTO_START_TRANSCRIBE}, {@code BREAKOUT_ROOMS_ALLOWED}, {@code CHAT_PRESERVE}, {@code CHAT_RESTORE}, {@code CP_CONNECT}, {@code DISABLE_JOIN_LEAVE_NOTIFICATIONS}, {@code DISABLE_SCREEN_SHARING_FOR_GUEST}, {@code DONOR_BOX}, {@code ENABLE_BREAKOUT_ROOMS}, {@code ENABLE_EMBEED_MEETING}, {@code ENABLE_LIVESTREAM}, {@code ENABLE_LOBBY}, {@code ENABLE_RECORDING}, {@code ENABLE_TRANSCRIPTION_MODE}, {@code ENABLE_VISITORS_MODE}, {@code FOCUS_MODE}, {@code FORCE_MUTE_PARTICIPANTS}, {@code FORCE_VIDEO_MUTE_PARTICIPANTS}, {@code HIDE_PARTICIPANT_DETAILS_VISIBILITY_CALENDAR_INVITE}, {@code JOIN_ANYTIME}, {@code LIVEPAD}, {@code MUTE_PARTICIPANTS}, {@code RECORDING_CONSENT_DIALOG}, {@code TRANSCRIPTION_QUOTA_EXCEEDED}, {@code VIDEO_MUTE_PARTICIPANTS}, {@code VISITORS_AUTO_PROMOTE}, {@code VISITORS_TOGGLE_MODE}, {@code WHITE_BOARD}, {@code disabledSounds}.
     */
    public JsonObject moderatorOptions(Map<String, ?> params) {
        return call("moderatorOptions", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/moderatoroptions}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code ALLOW_GUEST}, {@code ALLOW_JOIN_BEFORE_HOST}, {@code AUTO_CAPTION_ON_RECORDING}, {@code AUTO_START_LIVESTREAMING}, {@code AUTO_START_RECORDING}, {@code AUTO_START_TRANSCRIBE}, {@code BREAKOUT_ROOMS_ALLOWED}, {@code CHAT_PRESERVE}, {@code CHAT_RESTORE}, {@code CP_CONNECT}, {@code DISABLE_JOIN_LEAVE_NOTIFICATIONS}, {@code DISABLE_SCREEN_SHARING_FOR_GUEST}, {@code DONOR_BOX}, {@code ENABLE_BREAKOUT_ROOMS}, {@code ENABLE_EMBEED_MEETING}, {@code ENABLE_LIVESTREAM}, {@code ENABLE_LOBBY}, {@code ENABLE_RECORDING}, {@code ENABLE_TRANSCRIPTION_MODE}, {@code ENABLE_VISITORS_MODE}, {@code FOCUS_MODE}, {@code FORCE_MUTE_PARTICIPANTS}, {@code FORCE_VIDEO_MUTE_PARTICIPANTS}, {@code HIDE_PARTICIPANT_DETAILS_VISIBILITY_CALENDAR_INVITE}, {@code JOIN_ANYTIME}, {@code LIVEPAD}, {@code MUTE_PARTICIPANTS}, {@code RECORDING_CONSENT_DIALOG}, {@code TRANSCRIPTION_QUOTA_EXCEEDED}, {@code VIDEO_MUTE_PARTICIPANTS}, {@code VISITORS_AUTO_PROMOTE}, {@code VISITORS_TOGGLE_MODE}, {@code WHITE_BOARD}, {@code disabledSounds}.
     */
    public JsonObject moderatorOptions(Object request) {
        return call("moderatorOptions", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/archivemeeting}.
     * <p>Required: {@code id}.<br>Optional: {@code meeting_id}, {@code send_calendar_invite}.
     */
    public JsonObject archiveMeeting(Map<String, ?> params) {
        return call("archiveMeeting", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/archivemeeting}.
     * <p>Required: {@code id}.<br>Optional: {@code meeting_id}, {@code send_calendar_invite}.
     */
    public JsonObject archiveMeeting(Object request) {
        return call("archiveMeeting", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/archivmeetinglist}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject archivedMeetings(Map<String, ?> params) {
        return call("archivedMeetings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/archivmeetinglist}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject archivedMeetings(Object request) {
        return call("archivedMeetings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/archivmeetinglist}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code page}, {@code show_all}.
     */
    public JsonObject archivedMeetings() {
        return call("archivedMeetings", null);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/editpersonal_meeting}.
     * <p>Required: {@code id}, {@code meeting_description}, {@code meeting_id}, {@code meeting_name}, {@code meeting_password}.<br>Optional: {@code ALLOW_JOIN_BEFORE_HOST}, {@code allow_join_before_host}, {@code click_pledge_connect}, {@code donor_box_donation}, {@code enable_breakout_rooms}, {@code enable_focus_mode}, {@code enable_livestream}, {@code enable_loby}, {@code enable_meeting_transcriptions}, {@code enable_recording}, {@code livepad}, {@code preserve_chat_in_meeting}, {@code restore_chat_in_meeting}, {@code white_board}.
     */
    public JsonObject editPersonalMeeting(Map<String, ?> params) {
        return call("editPersonalMeeting", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/editpersonal_meeting}.
     * <p>Required: {@code id}, {@code meeting_description}, {@code meeting_id}, {@code meeting_name}, {@code meeting_password}.<br>Optional: {@code ALLOW_JOIN_BEFORE_HOST}, {@code allow_join_before_host}, {@code click_pledge_connect}, {@code donor_box_donation}, {@code enable_breakout_rooms}, {@code enable_focus_mode}, {@code enable_livestream}, {@code enable_loby}, {@code enable_meeting_transcriptions}, {@code enable_recording}, {@code livepad}, {@code preserve_chat_in_meeting}, {@code restore_chat_in_meeting}, {@code white_board}.
     */
    public JsonObject editPersonalMeeting(Object request) {
        return call("editPersonalMeeting", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/cancelmeeting}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code occurrence_id}.
     */
    public JsonObject cancelMeeting(Map<String, ?> params) {
        return call("cancelMeeting", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/cancelmeeting}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code occurrence_id}.
     */
    public JsonObject cancelMeeting(Object request) {
        return call("cancelMeeting", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/update-occurrence}.
     * <p>Required: {@code meeting_date}, {@code meeting_id}, {@code meeting_meridiem}, {@code meeting_time}, {@code occurrence_id}, {@code timezone}.<br>Optional: {@code recipientUpdateChoice}.
     */
    public JsonObject updateOccurrence(Map<String, ?> params) {
        return call("updateOccurrence", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/update-occurrence}.
     * <p>Required: {@code meeting_date}, {@code meeting_id}, {@code meeting_meridiem}, {@code meeting_time}, {@code occurrence_id}, {@code timezone}.<br>Optional: {@code recipientUpdateChoice}.
     */
    public JsonObject updateOccurrence(Object request) {
        return call("updateOccurrence", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/delete-meeting-occurrence}.
     * <p>Required: none.<br>Optional: {@code meeting_id}, {@code occurrence_id}.
     */
    public JsonObject deleteOccurrence(Map<String, ?> params) {
        return call("deleteOccurrence", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/delete-meeting-occurrence}.
     * <p>Required: none.<br>Optional: {@code meeting_id}, {@code occurrence_id}.
     */
    public JsonObject deleteOccurrence(Object request) {
        return call("deleteOccurrence", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/delete-meeting-occurrence}.
     * <p>Required: none.<br>Optional: {@code meeting_id}, {@code occurrence_id}.
     */
    public JsonObject deleteOccurrence() {
        return call("deleteOccurrence", null);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/changeSubscription}.
     * <p>Required: {@code meeting_id}, {@code subscription_id}.<br>Optional: none.
     */
    public JsonObject changeMeetingSubscription(Map<String, ?> params) {
        return call("changeMeetingSubscription", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/changeSubscription}.
     * <p>Required: {@code meeting_id}, {@code subscription_id}.<br>Optional: none.
     */
    public JsonObject changeMeetingSubscription(Object request) {
        return call("changeMeetingSubscription", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/add-participants-to-meeting}.
     * <p>Required: {@code meeting_id}, {@code participants}.<br>Optional: none.
     */
    public JsonObject addParticipants(Map<String, ?> params) {
        return call("addParticipants", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/add-participants-to-meeting}.
     * <p>Required: {@code meeting_id}, {@code participants}.<br>Optional: none.
     */
    public JsonObject addParticipants(Object request) {
        return call("addParticipants", request);
    }
}
