package go.meethour.io.javasdk.services;

import java.util.Map;

import com.google.gson.JsonObject;

import go.meethour.io.javasdk.MeetHourClient;

/** Endpoints of the {@code analytics} module. Obtain it with {@code client.analytics()}. */
public final class AnalyticsService extends BaseService {

    public AnalyticsService(MeetHourClient client) {
        super(client);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/analytics}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listAnalytics(Map<String, ?> params) {
        return call("listAnalytics", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/analytics}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listAnalytics(Object request) {
        return call("listAnalytics", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/analytics}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listAnalytics() {
        return call("listAnalytics", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/usage_analytics}.
     * <p>Required: none.<br>Optional: {@code from_date}, {@code timezone}, {@code to_date}.
     */
    public JsonObject usageAnalytics(Map<String, ?> params) {
        return call("usageAnalytics", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/usage_analytics}.
     * <p>Required: none.<br>Optional: {@code from_date}, {@code timezone}, {@code to_date}.
     */
    public JsonObject usageAnalytics(Object request) {
        return call("usageAnalytics", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/usage_analytics}.
     * <p>Required: none.<br>Optional: {@code from_date}, {@code timezone}, {@code to_date}.
     */
    public JsonObject usageAnalytics() {
        return call("usageAnalytics", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/meeting_analytics}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code date}.
     */
    public JsonObject meetingAnalytics(Map<String, ?> params) {
        return call("meetingAnalytics", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/meeting_analytics}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code date}.
     */
    public JsonObject meetingAnalytics(Object request) {
        return call("meetingAnalytics", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/meeting_feedback}.
     * <p>Required: none.<br>Optional: {@code comment}, {@code comments_total}, {@code data}, {@code date}, {@code dates}, {@code from_date}, {@code limit}, {@code meeting_id}, {@code origin}, {@code page}, {@code participants}, {@code rating}, {@code ratings}, {@code summary}, {@code to_date}.
     */
    public JsonObject meetingFeedback(Map<String, ?> params) {
        return call("meetingFeedback", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/meeting_feedback}.
     * <p>Required: none.<br>Optional: {@code comment}, {@code comments_total}, {@code data}, {@code date}, {@code dates}, {@code from_date}, {@code limit}, {@code meeting_id}, {@code origin}, {@code page}, {@code participants}, {@code rating}, {@code ratings}, {@code summary}, {@code to_date}.
     */
    public JsonObject meetingFeedback(Object request) {
        return call("meetingFeedback", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/meeting_feedback}.
     * <p>Required: none.<br>Optional: {@code comment}, {@code comments_total}, {@code data}, {@code date}, {@code dates}, {@code from_date}, {@code limit}, {@code meeting_id}, {@code origin}, {@code page}, {@code participants}, {@code rating}, {@code ratings}, {@code summary}, {@code to_date}.
     */
    public JsonObject meetingFeedback() {
        return call("meetingFeedback", null);
    }

    /**
     * POST {@code /api/v1.3/customer/meeting_analytics}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code date}.
     */
    public JsonObject meetingAnalyticsV13(Map<String, ?> params) {
        return call("meetingAnalyticsV13", params);
    }

    /**
     * POST {@code /api/v1.3/customer/meeting_analytics}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code date}.
     */
    public JsonObject meetingAnalyticsV13(Object request) {
        return call("meetingAnalyticsV13", request);
    }
}
