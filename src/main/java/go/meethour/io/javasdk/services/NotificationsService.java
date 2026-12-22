package go.meethour.io.javasdk.services;

import java.util.Map;

import com.google.gson.JsonObject;

import go.meethour.io.javasdk.MeetHourClient;

/** Endpoints of the {@code notifications} module. Obtain it with {@code client.notifications()}. */
public final class NotificationsService extends BaseService {

    public NotificationsService(MeetHourClient client) {
        super(client);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notifications}.
     * <p>Required: {@code email_notification}, {@code participant_notify_email}, {@code push_notification}, {@code sms_notification}.<br>Optional: none.
     */
    public JsonObject saveNotificationSettings(Map<String, ?> params) {
        return call("saveNotificationSettings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notifications}.
     * <p>Required: {@code email_notification}, {@code participant_notify_email}, {@code push_notification}, {@code sms_notification}.<br>Optional: none.
     */
    public JsonObject saveNotificationSettings(Object request) {
        return call("saveNotificationSettings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notification_centre}.
     * <p>Required: none.<br>Optional: {@code limit}, {@code page}, {@code unread_only}.
     */
    public JsonObject notificationCentre(Map<String, ?> params) {
        return call("notificationCentre", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notification_centre}.
     * <p>Required: none.<br>Optional: {@code limit}, {@code page}, {@code unread_only}.
     */
    public JsonObject notificationCentre(Object request) {
        return call("notificationCentre", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notification_centre}.
     * <p>Required: none.<br>Optional: {@code limit}, {@code page}, {@code unread_only}.
     */
    public JsonObject notificationCentre() {
        return call("notificationCentre", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notification_centre/read}.
     * <p>Required: {@code ids}.<br>Optional: {@code all}.
     */
    public JsonObject markNotificationsRead(Map<String, ?> params) {
        return call("markNotificationsRead", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notification_centre/read}.
     * <p>Required: {@code ids}.<br>Optional: {@code all}.
     */
    public JsonObject markNotificationsRead(Object request) {
        return call("markNotificationsRead", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notification_centre/device}.
     * <p>Required: {@code token}.<br>Optional: {@code app_version}, {@code platform}.
     */
    public JsonObject registerDevice(Map<String, ?> params) {
        return call("registerDevice", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/notification_centre/device}.
     * <p>Required: {@code token}.<br>Optional: {@code app_version}, {@code platform}.
     */
    public JsonObject registerDevice(Object request) {
        return call("registerDevice", request);
    }
}
