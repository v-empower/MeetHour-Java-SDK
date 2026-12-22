package go.meethour.io.javasdk;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Registry of every public API endpoint the SDK covers. It mirrors {@code spec/endpoints.json};
 * a unit test fails if the two drift apart.
 */
public final class Endpoints {

    private static final Map<String, Endpoint> BY_NAME = new LinkedHashMap<>();

    static {
        add(new Endpoint("auth", "login", "POST", "oauth/token", false, new String[] {"client_id", "client_secret", "username", "password"}, new String[] {"grant_type", "scope"}, false));
        add(new Endpoint("auth", "refreshToken", "POST", "oauth/token", false, new String[] {"client_id", "client_secret", "refresh_token"}, new String[] {"grant_type", "scope"}, false));
        add(new Endpoint("meetings", "generateJwt", "POST", "getjwt", true, new String[] {"meeting_id"}, new String[] {"app_user_email", "app_user_id", "app_user_name", "config", "contact_id", "is_host", "role", "ui_config"}, true));
        add(new Endpoint("auth", "forgotPassword", "POST", "forgotpassword", true, new String[] {"client_id", "client_secret", "email"}, new String[] {}, false));
        add(new Endpoint("account", "getUserDetailsFromToken", "GET", "userdetails", true, new String[] {}, new String[] {}, true));
        add(new Endpoint("utility", "getCountries", "POST", "getCountrylist", true, new String[] {}, new String[] {}, true));
        add(new Endpoint("utility", "getTimezones", "POST", "getTimezone", true, new String[] {}, new String[] {}, true));
        add(new Endpoint("account", "getDashboard", "POST", "customer/dashboard", true, new String[] {}, new String[] {"filter_by_subscription_id", "isEmailVerified", "isEnabledForEmailVerification", "isEnabledForSmsVerification", "isEnabledForVerification", "isSMSVerified", "isSkipEnabledForEmailVerification", "isSkipEnabledForSmsVerification", "isSkipEnabledForVerification", "max_livestreams_allowed", "notifications_count", "personal_meeting", "summary_report", "total_user_contacts", "total_user_recordings"}, true));
        add(new Endpoint("account", "changePassword", "POST", "customer/changepassword", true, new String[] {"connewpwd", "cpwd", "newpwd"}, new String[] {}, true));
        add(new Endpoint("account", "editProfile", "POST", "customer/editprofile", true, new String[] {"email", "mobile", "name"}, new String[] {"country", "country_code", "gender", "organization", "picture", "timezone"}, true));
        add(new Endpoint("contacts", "addContact", "POST", "customer/addcontact", true, new String[] {"email", "firstname"}, new String[] {"country_code", "image", "is_show_portal", "lastname", "phone", "subscription_id"}, true));
        add(new Endpoint("contacts", "editContact", "POST", "customer/editcontact", true, new String[] {"contact_id", "email", "firstname"}, new String[] {"country_code", "image", "is_show_portal", "lastname", "phone"}, true));
        add(new Endpoint("contacts", "deleteContact", "POST", "customer/deletecontact", true, new String[] {"contact_id"}, new String[] {"subscription_id"}, true));
        add(new Endpoint("contacts", "addGroup", "POST", "customer/addgroup", true, new String[] {"name"}, new String[] {"description", "image", "subscription_id"}, true));
        add(new Endpoint("contacts", "editGroup", "POST", "customer/editgroup", true, new String[] {"group_id", "name"}, new String[] {"description", "image"}, true));
        add(new Endpoint("contacts", "deleteGroup", "POST", "customer/deletegroup", true, new String[] {"group_id"}, new String[] {}, true));
        add(new Endpoint("contacts", "listGroups", "POST", "customer/groups", true, new String[] {}, new String[] {"filter_by_subscription_id"}, true));
        add(new Endpoint("contacts", "listContacts", "POST", "customer/contacts", true, new String[] {}, new String[] {"exclude_hosts", "filter_by_subscription_id", "from_user_id", "group_id", "limit", "page"}, true));
        add(new Endpoint("contacts", "addContactToGroup", "POST", "customer/addcontacttogroup", true, new String[] {"contact_id", "group_id"}, new String[] {}, true));
        add(new Endpoint("contacts", "listGroupContacts", "POST", "customer/groupcontacts", true, new String[] {"group_id"}, new String[] {"include_contacts", "limit", "page"}, true));
        add(new Endpoint("hosts", "addHost", "POST", "customer/addhost", true, new String[] {"subscription_id", "usercontact_id"}, new String[] {}, true));
        add(new Endpoint("hosts", "editHost", "POST", "customer/edithost", true, new String[] {"host_id", "usercontact_id"}, new String[] {}, true));
        add(new Endpoint("hosts", "deleteHost", "POST", "customer/deletehost", true, new String[] {"host_id"}, new String[] {}, true));
        add(new Endpoint("hosts", "listHosts", "POST", "customer/hosts", true, new String[] {}, new String[] {}, true));
        add(new Endpoint("hosts", "listHostPermissions", "POST", "customer/hostpermissions", true, new String[] {}, new String[] {}, true));
        add(new Endpoint("hosts", "saveHostPermissions", "POST", "customer/savehostpermissions", true, new String[] {"host_id"}, new String[] {"config_settings", "create_contact", "developer_settings", "get_all_analytics", "get_all_contacts", "get_all_invoices", "get_all_recordings", "get_own_analytics", "get_own_contacts", "get_own_invoice", "get_own_recordings", "theme_settings", "ui_settings"}, true));
        add(new Endpoint("hosts", "getHostPermissions", "POST", "customer/gethostpermissions", true, new String[] {"host_id"}, new String[] {}, true));
        add(new Endpoint("account", "getUserDetails", "POST", "customer/user_details", true, new String[] {}, new String[] {"client_subscription_id", "current_client_id", "meeting_id", "strip_details", "subscription"}, true));
        add(new Endpoint("account", "setThemeMode", "POST", "customer/theme_mode", true, new String[] {"theme_mode"}, new String[] {"data"}, true));
        add(new Endpoint("account", "getParallelMeetings", "POST", "customer/parallelmeeting", true, new String[] {}, new String[] {}, true));
        add(new Endpoint("meetings", "upcomingMeetings", "POST", "meeting/upcomingmeetings", true, new String[] {}, new String[] {"filter_by_subscription_id", "limit", "page", "show_all"}, true));
        add(new Endpoint("meetings", "completedMeetings", "POST", "meeting/completedmeetings", true, new String[] {}, new String[] {"filter_by_subscription_id", "limit", "page", "show_all"}, true));
        add(new Endpoint("meetings", "missedMeetings", "POST", "meeting/missedmeetings", true, new String[] {}, new String[] {"filter_by_subscription_id", "limit", "page", "show_all"}, true));
        add(new Endpoint("meetings", "personalRoom", "POST", "meeting/personalroom", true, new String[] {}, new String[] {}, true));
        add(new Endpoint("meetings", "deleteMeeting", "POST", "meeting/deletemeeting", true, new String[] {"meeting_id"}, new String[] {"occurrence_id"}, true));
        add(new Endpoint("contacts", "searchContacts", "POST", "meeting/getContactSearch", true, new String[] {"search_string"}, new String[] {"filter_by_subscription_id"}, true));
        add(new Endpoint("meetings", "removeAttendee", "POST", "meeting/removeAttendeeMeeting", true, new String[] {"id"}, new String[] {}, true));
        add(new Endpoint("meetings", "scheduleMeeting", "POST", "meeting/schedulemeeting", true, new String[] {"duration_hr", "duration_min", "meeting_date", "meeting_meridiem", "meeting_name", "meeting_time", "passcode", "timezone"}, new String[] {"additional_webinar_fields", "agenda", "allow_join_before", "attend", "client_app_meeting", "default_recording_storage", "enable_pre_registration", "endBy", "end_date_time", "end_times", "ghostusers", "groups", "hostusers", "instructions", "is_recurring", "is_show_portal", "live_stream_settings", "meeting_agenda", "meeting_id", "meeting_image", "meeting_settings", "meeting_topic", "monthlyBy", "monthlyByDay", "monthlyByWeekday", "monthlyByWeekdayIndex", "montlyByWeekday", "montlyByWeekdayIndex", "options", "presentation_mode", "recurring_type", "repeat_interval", "send_calendar_invite", "share_audio", "share_video", "show_in_portal", "subscription_id", "weeklyWeekDays"}, true));
        add(new Endpoint("meetings", "editMeeting", "POST", "meeting/editmeeting", true, new String[] {"duration_hr", "duration_min", "meeting_date", "meeting_id", "meeting_meridiem", "meeting_time", "timezone"}, new String[] {"additional_webinar_fields", "agenda", "allow_join_before", "allow_join_before_host", "attend", "default_recording_storage", "enable_pre_registration", "endBy", "end_date_time", "end_times", "ghostusers", "groups", "hostusers", "instructions", "is_recurring", "is_show_portal", "live_stream_settings", "meeting_agenda", "meeting_name", "meeting_settings", "meeting_topic", "monthlyBy", "monthlyByDay", "montlyByWeekday", "montlyByWeekdayIndex", "old_attend", "options", "passcode", "presentation_mode", "recipientUpdateChoice", "recurring_type", "repeat_interval", "send_calendar_invite", "share_audio", "share_video", "show_in_portal", "subscription_id", "weeklyWeekDays"}, true));
        add(new Endpoint("meetings", "viewMeeting", "POST", "meeting/viewmeeting", true, new String[] {"meeting_id"}, new String[] {}, true));
        add(new Endpoint("subscriptions", "mySubscription", "POST", "subscription/mysubscription", true, new String[] {}, new String[] {}, true));
        add(new Endpoint("subscriptions", "cancelSubscription", "POST", "subscription/cancelSubscription", true, new String[] {}, new String[] {"cancel_type"}, true));
        add(new Endpoint("subscriptions", "resumeSubscription", "POST", "subscription/resumeSubscription", true, new String[] {}, new String[] {}, true));
        add(new Endpoint("subscriptions", "refundPreview", "POST", "subscription/refundPreview", true, new String[] {}, new String[] {}, true));
        add(new Endpoint("subscriptions", "pauseSubscription", "POST", "subscription/pauseSubscription", true, new String[] {"months"}, new String[] {}, true));
        add(new Endpoint("subscriptions", "cancelScheduledChange", "POST", "subscription/cancelScheduledChange", true, new String[] {}, new String[] {}, true));
        add(new Endpoint("subscriptions", "updateLicenceQuantity", "POST", "subscription/updateLicenceQty", true, new String[] {}, new String[] {"qty"}, true));
        add(new Endpoint("subscriptions", "updateSubscription", "POST", "subscription/updateSubscription", true, new String[] {}, new String[] {}, true));
        add(new Endpoint("account", "getCurrentSubscriptionFeatures", "POST", "customer/currentSubscriptionFeatures", true, new String[] {}, new String[] {}, true));
        add(new Endpoint("notifications", "saveNotificationSettings", "POST", "customer/notifications", true, new String[] {"email_notification", "participant_notify_email", "push_notification", "sms_notification"}, new String[] {}, true));
        add(new Endpoint("storage", "saveLiveStreamSettings", "POST", "customer/savelivestreamsettings", true, new String[] {}, new String[] {"customrtmp_stream_key", "customrtmps_stream_key", "facebook_stream_key", "instagram_stream_key", "linkedin_stream_key", "meethour_recording", "twich_stream_key", "vimeo_stream_key", "youtube_stream_key"}, true));
        add(new Endpoint("storage", "saveDefaultLiveStreamSettings", "POST", "customer/default_livestream_settings", true, new String[] {}, new String[] {}, true));
        add(new Endpoint("storage", "saveDropboxToken", "POST", "customer/savedropboxtoken", true, new String[] {"dropbox_token", "expires", "meeting_id", "refresh_token"}, new String[] {}, true));
        add(new Endpoint("storage", "saveOneDriveToken", "POST", "customer/saveonedrivetoken", true, new String[] {"expires_in", "meeting_id", "onedrive_token", "refresh_token"}, new String[] {}, true));
        add(new Endpoint("meetings", "archiveMeeting", "POST", "meeting/archivemeeting", true, new String[] {"id"}, new String[] {"meeting_id", "send_calendar_invite"}, true));
        add(new Endpoint("meetings", "archivedMeetings", "POST", "meeting/archivmeetinglist", true, new String[] {}, new String[] {"filter_by_subscription_id", "limit", "page", "show_all"}, true));
        add(new Endpoint("meetings", "editPersonalMeeting", "POST", "meeting/editpersonal_meeting", true, new String[] {"id", "meeting_description", "meeting_id", "meeting_name", "meeting_password"}, new String[] {"ALLOW_JOIN_BEFORE_HOST", "allow_join_before_host", "click_pledge_connect", "donor_box_donation", "enable_breakout_rooms", "enable_focus_mode", "enable_livestream", "enable_loby", "enable_meeting_transcriptions", "enable_recording", "livepad", "presentation_mode", "preserve_chat_in_meeting", "restore_chat_in_meeting", "share_audio", "share_video", "white_board"}, true));
        add(new Endpoint("meetings", "cancelMeeting", "POST", "meeting/cancelmeeting", true, new String[] {"meeting_id"}, new String[] {"occurrence_id"}, true));
        add(new Endpoint("meetings", "updateOccurrence", "POST", "meeting/update-occurrence", true, new String[] {"meeting_date", "meeting_id", "meeting_meridiem", "meeting_time", "occurrence_id", "timezone"}, new String[] {"recipientUpdateChoice"}, true));
        add(new Endpoint("meetings", "deleteOccurrence", "POST", "meeting/delete-meeting-occurrence", true, new String[] {}, new String[] {"meeting_id", "occurrence_id"}, true));
        add(new Endpoint("recordings", "listRecordings", "POST", "customer/videorecordinglist", true, new String[] {}, new String[] {"filter_by", "filter_by_subscription_id", "limit", "meeting_id", "page"}, true));
        add(new Endpoint("recordings", "deleteRecording", "POST", "customer/deleterecording", true, new String[] {"recording_id"}, new String[] {}, true));
        add(new Endpoint("account", "convertToFreeAccount", "POST", "customer/convert_to_free_account", true, new String[] {}, new String[] {}, true));
        add(new Endpoint("storage", "saveDefaultStorage", "POST", "customer/save_default_storage", true, new String[] {"default_recording_storage"}, new String[] {}, true));
        add(new Endpoint("contacts", "addContactsToGroup", "POST", "customer/addmultiplecontactstogroup", true, new String[] {"contact_id", "group_id"}, new String[] {}, true));
        add(new Endpoint("contacts", "removeContactsFromGroup", "POST", "customer/removemultiplecontactsfromgroup", true, new String[] {"contact_id", "group_id"}, new String[] {}, true));
        add(new Endpoint("contacts", "importGroupContacts", "POST", "customer/importgroupcontacts", true, new String[] {"group_id"}, new String[] {"contacts", "csv", "subscription_id"}, true));
        add(new Endpoint("account", "getAvailableFeatures", "POST", "customer/available_features", true, new String[] {}, new String[] {"subscription_id"}, true));
        add(new Endpoint("account", "deleteAccount", "POST", "customer/delete_account", true, new String[] {"email"}, new String[] {}, true));
        add(new Endpoint("recordings", "getRecording", "POST", "customer/getsinglerecording", true, new String[] {"recording_id"}, new String[] {}, true));
        add(new Endpoint("analytics", "listAnalytics", "POST", "customer/analytics", true, new String[] {}, new String[] {"filter_by_subscription_id", "limit", "meeting_id", "page"}, true));
        add(new Endpoint("notifications", "notificationCentre", "POST", "customer/notification_centre", true, new String[] {}, new String[] {"limit", "page", "unread_only"}, true));
        add(new Endpoint("notifications", "markNotificationsRead", "POST", "customer/notification_centre/read", true, new String[] {"ids"}, new String[] {"all"}, true));
        add(new Endpoint("notifications", "registerDevice", "POST", "customer/notification_centre/device", true, new String[] {"token"}, new String[] {"app_version", "platform"}, true));
        add(new Endpoint("analytics", "usageAnalytics", "POST", "customer/usage_analytics", true, new String[] {}, new String[] {"from_date", "timezone", "to_date"}, true));
        add(new Endpoint("analytics", "meetingAnalytics", "POST", "customer/meeting_analytics", true, new String[] {"meeting_id"}, new String[] {"date"}, true));
        add(new Endpoint("analytics", "meetingFeedback", "POST", "customer/meeting_feedback", true, new String[] {}, new String[] {"comment", "comments_total", "data", "date", "dates", "from_date", "limit", "meeting_id", "origin", "page", "participants", "rating", "ratings", "summary", "to_date"}, true));
        add(new Endpoint("recordings", "listTranscriptions", "POST", "customer/transcriptionslist", true, new String[] {}, new String[] {"filter_by_subscription_id", "limit", "meeting_id", "page"}, true));
        add(new Endpoint("recordings", "viewTranscription", "POST", "customer/viewtranscription", true, new String[] {"transcription_id"}, new String[] {}, true));
        add(new Endpoint("recordings", "getTranscriptionQuota", "POST", "customer/transcriptionquota", true, new String[] {}, new String[] {"current_subcription_plan", "price", "total_host_accounts"}, true));
        add(new Endpoint("account", "saveLanguagePreference", "POST", "customer/save_language_preference", true, new String[] {"language"}, new String[] {}, true));
        add(new Endpoint("account", "getLanguages", "POST", "customer/getLanguages", true, new String[] {}, new String[] {}, true));
        add(new Endpoint("subscriptions", "listUserSubscriptions", "POST", "customer/list_user_subcriptions", true, new String[] {}, new String[] {"client_subscription_id", "current_client_id"}, true));
        add(new Endpoint("subscriptions", "switchSubscription", "POST", "customer/switch-subscription", true, new String[] {"subscription_id"}, new String[] {}, true));
        add(new Endpoint("meetings", "changeMeetingSubscription", "POST", "meeting/changeSubscription", true, new String[] {"meeting_id", "subscription_id"}, new String[] {}, true));
        add(new Endpoint("subscriptions", "defaultSubscriptionMeetingInvitation", "POST", "customer/default-subscription-meeting-invitation", true, new String[] {"subscription_id"}, new String[] {}, true));
        add(new Endpoint("meetings", "addParticipants", "POST", "meeting/add-participants-to-meeting", true, new String[] {"meeting_id", "participants"}, new String[] {}, true));
        add(new Endpoint("contacts", "copyContacts", "POST", "customer/copymultiplecontacts", true, new String[] {}, new String[] {"contact_list_copy", "copy_subscription_id"}, true));
        add(new Endpoint("contacts", "moveContacts", "POST", "customer/movemultiplecontacts", true, new String[] {}, new String[] {"contact_list_move", "move_subscription_id"}, true));
        add(new Endpoint("contacts", "assignContacts", "POST", "customer/assign_contacts", true, new String[] {}, new String[] {"all_contacts", "contact_list", "from_user_id", "to_user_id"}, true));
        add(new Endpoint("storage", "oneDriveAuth", "POST", "customer/onedriveauth", true, new String[] {"code", "code_verifier", "grant_type", "redirect_uri", "refresh_token"}, new String[] {"scope"}, true));
        add(new Endpoint("storage", "logoutCloudProviders", "POST", "customer/logoutCloudProviders", true, new String[] {"provider"}, new String[] {}, true));
        add(new Endpoint("account", "saveVoiceClonePreference", "POST", "customer/saveVoiceClonepreference", true, new String[] {"voiceClone"}, new String[] {}, true));
        add(new Endpoint("webinars", "scheduleWebinar", "POST", "webinar/schedule", true, new String[] {"startAt", "endAt"}, new String[] {"room", "meeting_id", "topic", "title", "agenda", "passcode", "timezone", "options", "people", "setup", "visitorsToggleMode", "videoSource", "videoUrl", "videoSecureId", "durationSec", "loop", "waitingText", "waitingVideoUrl", "breakText", "breakVideoUrl", "registration", "notify"}, true));
        add(new Endpoint("webinars", "viewWebinar", "POST", "webinar/view", true, new String[] {"room"}, new String[] {}, true));
        add(new Endpoint("webinars", "listWebinars", "POST", "webinar/list", true, new String[] {}, new String[] {}, true));
        add(new Endpoint("webinars", "deleteWebinar", "POST", "webinar/delete", true, new String[] {"room"}, new String[] {}, true));
        add(new Endpoint("webinars", "webinarToken", "POST", "webinar/token", true, new String[] {"room"}, new String[] {"role", "name", "email", "user_id", "initial_destination"}, true));
        add(new Endpoint("webinars", "createRegistrant", "POST", "webinar/registrants/create", true, new String[] {"room", "email", "first_name"}, new String[] {"last_name", "phone", "org", "job_title", "country", "answers"}, true));
        add(new Endpoint("webinars", "listRegistrants", "POST", "webinar/registrants/list", true, new String[] {"room"}, new String[] {"search", "limit", "offset"}, true));
        add(new Endpoint("webinars", "viewRegistration", "POST", "webinar/registration/view", true, new String[] {}, new String[] {"room", "meeting_id"}, true));
        add(new Endpoint("webinars", "updateRegistration", "POST", "webinar/registration/update", true, new String[] {}, new String[] {"room", "meeting_id", "mode", "open", "external_url", "capacity", "closes_at", "fields", "questions", "highlights", "show_speakers", "show_host", "show_seats_left", "landing", "price", "reminders", "remove_banner", "banner"}, true, new String[] {"banner"}, "json", null));
        add(new Endpoint("webinars", "uploadRegistrationMedia", "POST", "webinar/registration/media", true, new String[] {"kind", "file"}, new String[] {"room", "meeting_id"}, true, new String[] {"file"}, "json", null));
        add(new Endpoint("webinars", "viewRegistrant", "POST", "webinar/registrants/view", true, new String[] {}, new String[] {"room", "meeting_id", "registrant_id", "email"}, true));
        add(new Endpoint("webinars", "deleteRegistrants", "POST", "webinar/registrants/delete", true, new String[] {}, new String[] {"room", "meeting_id", "registrant_id", "email", "registrant_ids"}, true));
        add(new Endpoint("webinars", "resendRegistrantEmail", "POST", "webinar/registrants/resend", true, new String[] {}, new String[] {"room", "meeting_id", "registrant_id", "email"}, true));
        add(new Endpoint("webinars", "importRegistrants", "POST", "webinar/registrants/import", true, new String[] {}, new String[] {"room", "meeting_id", "registrants", "contact_group_id"}, true));
        add(new Endpoint("webinars", "exportRegistrants", "POST", "webinar/registrants/export", true, new String[] {}, new String[] {"room", "meeting_id"}, true, new String[] {}, "text", null));
        add(new Endpoint("webinars", "listWebinarPayments", "POST", "webinar/payments/list", true, new String[] {}, new String[] {"room", "meeting_id"}, true));
        add(new Endpoint("webinars", "listParticipants", "POST", "webinar/participants/list", true, new String[] {}, new String[] {"room", "meeting_id"}, true, new String[] {}, "json", "portal PR #1581"));
        add(new Endpoint("webinars", "addParticipant", "POST", "webinar/participants/add", true, new String[] {"name", "role"}, new String[] {"room", "meeting_id", "email", "initial_destination", "id", "notify"}, true, new String[] {}, "json", "portal PR #1581"));
        add(new Endpoint("webinars", "updateParticipant", "POST", "webinar/participants/update", true, new String[] {}, new String[] {"room", "meeting_id", "participant_id", "email", "role", "initial_destination", "name", "notify"}, true, new String[] {}, "json", "portal PR #1581"));
        add(new Endpoint("webinars", "removeParticipant", "POST", "webinar/participants/remove", true, new String[] {}, new String[] {"room", "meeting_id", "participant_id", "email", "notify"}, true, new String[] {}, "json", "portal PR #1581"));
        add(new Endpoint("analytics", "meetingAnalyticsV13", "POST", "api/v1.3/customer/meeting_analytics", false, new String[] {"meeting_id"}, new String[] {"date"}, true));
    }

    private Endpoints() {
    }

    private static void add(Endpoint endpoint) {
        BY_NAME.put(endpoint.getName(), endpoint);
    }

    /** The endpoint with this catalogue name, or {@code null}. */
    public static Endpoint get(String name) {
        return BY_NAME.get(name);
    }

    /** All endpoints, in catalogue order. */
    public static Collection<Endpoint> all() {
        return Collections.unmodifiableCollection(BY_NAME.values());
    }
}
