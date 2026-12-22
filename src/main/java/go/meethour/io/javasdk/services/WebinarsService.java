package go.meethour.io.javasdk.services;

import java.util.Map;

import com.google.gson.JsonObject;

import go.meethour.io.javasdk.MeetHourClient;

/** Endpoints of the {@code webinars} module. Obtain it with {@code client.webinars()}. */
public final class WebinarsService extends BaseService {

    public WebinarsService(MeetHourClient client) {
        super(client);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/schedule}.
     * <p>Required: {@code startAt}, {@code endAt}.<br>Optional: {@code room}, {@code meeting_id}, {@code topic}, {@code title}, {@code agenda}, {@code passcode}, {@code timezone}, {@code options}, {@code people}, {@code setup}, {@code visitorsToggleMode}, {@code videoSource}, {@code videoUrl}, {@code videoSecureId}, {@code durationSec}, {@code loop}, {@code waitingText}, {@code waitingVideoUrl}, {@code breakText}, {@code breakVideoUrl}.
     */
    public JsonObject scheduleWebinar(Map<String, ?> params) {
        return call("scheduleWebinar", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/schedule}.
     * <p>Required: {@code startAt}, {@code endAt}.<br>Optional: {@code room}, {@code meeting_id}, {@code topic}, {@code title}, {@code agenda}, {@code passcode}, {@code timezone}, {@code options}, {@code people}, {@code setup}, {@code visitorsToggleMode}, {@code videoSource}, {@code videoUrl}, {@code videoSecureId}, {@code durationSec}, {@code loop}, {@code waitingText}, {@code waitingVideoUrl}, {@code breakText}, {@code breakVideoUrl}.
     */
    public JsonObject scheduleWebinar(Object request) {
        return call("scheduleWebinar", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/view}.
     * <p>Required: {@code room}.<br>Optional: none.
     */
    public JsonObject viewWebinar(Map<String, ?> params) {
        return call("viewWebinar", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/view}.
     * <p>Required: {@code room}.<br>Optional: none.
     */
    public JsonObject viewWebinar(Object request) {
        return call("viewWebinar", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/list}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listWebinars(Map<String, ?> params) {
        return call("listWebinars", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/list}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listWebinars(Object request) {
        return call("listWebinars", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/list}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listWebinars() {
        return call("listWebinars", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/delete}.
     * <p>Required: {@code room}.<br>Optional: none.
     */
    public JsonObject deleteWebinar(Map<String, ?> params) {
        return call("deleteWebinar", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/delete}.
     * <p>Required: {@code room}.<br>Optional: none.
     */
    public JsonObject deleteWebinar(Object request) {
        return call("deleteWebinar", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/token}.
     * <p>Required: {@code room}.<br>Optional: {@code role}, {@code name}, {@code email}, {@code user_id}, {@code initial_destination}.
     */
    public JsonObject webinarToken(Map<String, ?> params) {
        return call("webinarToken", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/token}.
     * <p>Required: {@code room}.<br>Optional: {@code role}, {@code name}, {@code email}, {@code user_id}, {@code initial_destination}.
     */
    public JsonObject webinarToken(Object request) {
        return call("webinarToken", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/create}.
     * <p>Required: {@code room}, {@code email}, {@code first_name}.<br>Optional: {@code last_name}, {@code phone}, {@code org}, {@code job_title}, {@code country}, {@code answers}.
     */
    public JsonObject createRegistrant(Map<String, ?> params) {
        return call("createRegistrant", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/create}.
     * <p>Required: {@code room}, {@code email}, {@code first_name}.<br>Optional: {@code last_name}, {@code phone}, {@code org}, {@code job_title}, {@code country}, {@code answers}.
     */
    public JsonObject createRegistrant(Object request) {
        return call("createRegistrant", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/list}.
     * <p>Required: {@code room}.<br>Optional: {@code search}, {@code limit}, {@code offset}.
     */
    public JsonObject listRegistrants(Map<String, ?> params) {
        return call("listRegistrants", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/list}.
     * <p>Required: {@code room}.<br>Optional: {@code search}, {@code limit}, {@code offset}.
     */
    public JsonObject listRegistrants(Object request) {
        return call("listRegistrants", request);
    }
}
