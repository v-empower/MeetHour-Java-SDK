package go.meethour.io.javasdk.services;

import java.util.Map;

import com.google.gson.JsonObject;

import go.meethour.io.javasdk.MeetHourClient;

/** Endpoints of the {@code subscriptions} module. Obtain it with {@code client.subscriptions()}. */
public final class SubscriptionsService extends BaseService {

    public SubscriptionsService(MeetHourClient client) {
        super(client);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/mysubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject mySubscription(Map<String, ?> params) {
        return call("mySubscription", params);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/mysubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject mySubscription(Object request) {
        return call("mySubscription", request);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/mysubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject mySubscription() {
        return call("mySubscription", null);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/cancelSubscription}.
     * <p>Required: none.<br>Optional: {@code cancel_type}.
     */
    public JsonObject cancelSubscription(Map<String, ?> params) {
        return call("cancelSubscription", params);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/cancelSubscription}.
     * <p>Required: none.<br>Optional: {@code cancel_type}.
     */
    public JsonObject cancelSubscription(Object request) {
        return call("cancelSubscription", request);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/cancelSubscription}.
     * <p>Required: none.<br>Optional: {@code cancel_type}.
     */
    public JsonObject cancelSubscription() {
        return call("cancelSubscription", null);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/resumeSubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject resumeSubscription(Map<String, ?> params) {
        return call("resumeSubscription", params);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/resumeSubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject resumeSubscription(Object request) {
        return call("resumeSubscription", request);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/resumeSubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject resumeSubscription() {
        return call("resumeSubscription", null);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/refundPreview}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject refundPreview(Map<String, ?> params) {
        return call("refundPreview", params);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/refundPreview}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject refundPreview(Object request) {
        return call("refundPreview", request);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/refundPreview}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject refundPreview() {
        return call("refundPreview", null);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/pauseSubscription}.
     * <p>Required: {@code months}.<br>Optional: none.
     */
    public JsonObject pauseSubscription(Map<String, ?> params) {
        return call("pauseSubscription", params);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/pauseSubscription}.
     * <p>Required: {@code months}.<br>Optional: none.
     */
    public JsonObject pauseSubscription(Object request) {
        return call("pauseSubscription", request);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/cancelScheduledChange}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject cancelScheduledChange(Map<String, ?> params) {
        return call("cancelScheduledChange", params);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/cancelScheduledChange}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject cancelScheduledChange(Object request) {
        return call("cancelScheduledChange", request);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/cancelScheduledChange}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject cancelScheduledChange() {
        return call("cancelScheduledChange", null);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/updateLicenceQty}.
     * <p>Required: none.<br>Optional: {@code qty}.
     */
    public JsonObject updateLicenceQuantity(Map<String, ?> params) {
        return call("updateLicenceQuantity", params);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/updateLicenceQty}.
     * <p>Required: none.<br>Optional: {@code qty}.
     */
    public JsonObject updateLicenceQuantity(Object request) {
        return call("updateLicenceQuantity", request);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/updateLicenceQty}.
     * <p>Required: none.<br>Optional: {@code qty}.
     */
    public JsonObject updateLicenceQuantity() {
        return call("updateLicenceQuantity", null);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/updateSubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject updateSubscription(Map<String, ?> params) {
        return call("updateSubscription", params);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/updateSubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject updateSubscription(Object request) {
        return call("updateSubscription", request);
    }

    /**
     * POST {@code /api/{apiVersion}/subscription/updateSubscription}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject updateSubscription() {
        return call("updateSubscription", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/list_user_subcriptions}.
     * <p>Required: none.<br>Optional: {@code client_subscription_id}, {@code current_client_id}.
     */
    public JsonObject listUserSubscriptions(Map<String, ?> params) {
        return call("listUserSubscriptions", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/list_user_subcriptions}.
     * <p>Required: none.<br>Optional: {@code client_subscription_id}, {@code current_client_id}.
     */
    public JsonObject listUserSubscriptions(Object request) {
        return call("listUserSubscriptions", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/list_user_subcriptions}.
     * <p>Required: none.<br>Optional: {@code client_subscription_id}, {@code current_client_id}.
     */
    public JsonObject listUserSubscriptions() {
        return call("listUserSubscriptions", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/switch-subscription}.
     * <p>Required: {@code subscription_id}.<br>Optional: none.
     */
    public JsonObject switchSubscription(Map<String, ?> params) {
        return call("switchSubscription", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/switch-subscription}.
     * <p>Required: {@code subscription_id}.<br>Optional: none.
     */
    public JsonObject switchSubscription(Object request) {
        return call("switchSubscription", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/default-subscription-meeting-invitation}.
     * <p>Required: {@code subscription_id}.<br>Optional: none.
     */
    public JsonObject defaultSubscriptionMeetingInvitation(Map<String, ?> params) {
        return call("defaultSubscriptionMeetingInvitation", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/default-subscription-meeting-invitation}.
     * <p>Required: {@code subscription_id}.<br>Optional: none.
     */
    public JsonObject defaultSubscriptionMeetingInvitation(Object request) {
        return call("defaultSubscriptionMeetingInvitation", request);
    }
}
