package go.meethour.io.javasdk.services;

import java.util.Map;

import com.google.gson.JsonObject;

import go.meethour.io.javasdk.MeetHourClient;

/** Endpoints of the {@code utility} module. Obtain it with {@code client.utility()}. */
public final class UtilityService extends BaseService {

    public UtilityService(MeetHourClient client) {
        super(client);
    }

    /**
     * POST {@code /api/{apiVersion}/getCountrylist} (no access token needed).
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getCountries(Map<String, ?> params) {
        return call("getCountries", params);
    }

    /**
     * POST {@code /api/{apiVersion}/getCountrylist} (no access token needed).
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getCountries(Object request) {
        return call("getCountries", request);
    }

    /**
     * POST {@code /api/{apiVersion}/getCountrylist} (no access token needed).
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getCountries() {
        return call("getCountries", null);
    }

    /**
     * POST {@code /api/{apiVersion}/getTimezone} (no access token needed).
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getTimezones(Map<String, ?> params) {
        return call("getTimezones", params);
    }

    /**
     * POST {@code /api/{apiVersion}/getTimezone} (no access token needed).
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getTimezones(Object request) {
        return call("getTimezones", request);
    }

    /**
     * POST {@code /api/{apiVersion}/getTimezone} (no access token needed).
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getTimezones() {
        return call("getTimezones", null);
    }

    /**
     * POST {@code /api/{apiVersion}/all-features} (no access token needed).
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getAllFeatures(Map<String, ?> params) {
        return call("getAllFeatures", params);
    }

    /**
     * POST {@code /api/{apiVersion}/all-features} (no access token needed).
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getAllFeatures(Object request) {
        return call("getAllFeatures", request);
    }

    /**
     * POST {@code /api/{apiVersion}/all-features} (no access token needed).
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getAllFeatures() {
        return call("getAllFeatures", null);
    }
}
