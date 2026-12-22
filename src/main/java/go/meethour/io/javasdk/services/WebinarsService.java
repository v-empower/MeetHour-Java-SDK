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
     * <p>Required: {@code startAt}, {@code endAt}.<br>Optional: {@code room}, {@code meeting_id}, {@code topic}, {@code title}, {@code agenda}, {@code passcode}, {@code timezone}, {@code options}, {@code people}, {@code setup}, {@code visitorsToggleMode}, {@code videoSource}, {@code videoUrl}, {@code videoSecureId}, {@code durationSec}, {@code loop}, {@code waitingText}, {@code waitingVideoUrl}, {@code breakText}, {@code breakVideoUrl}, {@code registration}, {@code notify}.
     */
    public JsonObject scheduleWebinar(Map<String, ?> params) {
        return call("scheduleWebinar", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/schedule}.
     * <p>Required: {@code startAt}, {@code endAt}.<br>Optional: {@code room}, {@code meeting_id}, {@code topic}, {@code title}, {@code agenda}, {@code passcode}, {@code timezone}, {@code options}, {@code people}, {@code setup}, {@code visitorsToggleMode}, {@code videoSource}, {@code videoUrl}, {@code videoSecureId}, {@code durationSec}, {@code loop}, {@code waitingText}, {@code waitingVideoUrl}, {@code breakText}, {@code breakVideoUrl}, {@code registration}, {@code notify}.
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

    /**
     * POST {@code /api/{apiVersion}/webinar/registration/view}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     */
    public JsonObject viewRegistration(Map<String, ?> params) {
        return call("viewRegistration", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registration/view}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     */
    public JsonObject viewRegistration(Object request) {
        return call("viewRegistration", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registration/view}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     */
    public JsonObject viewRegistration() {
        return call("viewRegistration", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registration/update}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code mode}, {@code open}, {@code external_url}, {@code capacity}, {@code closes_at}, {@code fields}, {@code questions}, {@code highlights}, {@code show_speakers}, {@code show_host}, {@code show_seats_left}, {@code landing}, {@code price}, {@code reminders}, {@code remove_banner}, {@code banner}.
     * <p>File field(s) {@code banner}: pass a {@link go.meethour.io.javasdk.MeetHourFile}, {@code Path}, {@code File}, {@code byte[]} or {@code InputStream} in a Map; the request is then sent as {@code multipart/form-data}.
     */
    public JsonObject updateRegistration(Map<String, ?> params) {
        return call("updateRegistration", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registration/update}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code mode}, {@code open}, {@code external_url}, {@code capacity}, {@code closes_at}, {@code fields}, {@code questions}, {@code highlights}, {@code show_speakers}, {@code show_host}, {@code show_seats_left}, {@code landing}, {@code price}, {@code reminders}, {@code remove_banner}, {@code banner}.
     * <p>File field(s) {@code banner}: pass a {@link go.meethour.io.javasdk.MeetHourFile}, {@code Path}, {@code File}, {@code byte[]} or {@code InputStream} in a Map; the request is then sent as {@code multipart/form-data}.
     */
    public JsonObject updateRegistration(Object request) {
        return call("updateRegistration", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registration/update}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code mode}, {@code open}, {@code external_url}, {@code capacity}, {@code closes_at}, {@code fields}, {@code questions}, {@code highlights}, {@code show_speakers}, {@code show_host}, {@code show_seats_left}, {@code landing}, {@code price}, {@code reminders}, {@code remove_banner}, {@code banner}.
     * <p>File field(s) {@code banner}: pass a {@link go.meethour.io.javasdk.MeetHourFile}, {@code Path}, {@code File}, {@code byte[]} or {@code InputStream} in a Map; the request is then sent as {@code multipart/form-data}.
     */
    public JsonObject updateRegistration() {
        return call("updateRegistration", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registration/media}.
     * <p>Required: {@code kind}, {@code file}.<br>Optional: {@code room}, {@code meeting_id}.
     * <p>File field(s) {@code file}: pass a {@link go.meethour.io.javasdk.MeetHourFile}, {@code Path}, {@code File}, {@code byte[]} or {@code InputStream} in a Map; the request is then sent as {@code multipart/form-data}.
     */
    public JsonObject uploadRegistrationMedia(Map<String, ?> params) {
        return call("uploadRegistrationMedia", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registration/media}.
     * <p>Required: {@code kind}, {@code file}.<br>Optional: {@code room}, {@code meeting_id}.
     * <p>File field(s) {@code file}: pass a {@link go.meethour.io.javasdk.MeetHourFile}, {@code Path}, {@code File}, {@code byte[]} or {@code InputStream} in a Map; the request is then sent as {@code multipart/form-data}.
     */
    public JsonObject uploadRegistrationMedia(Object request) {
        return call("uploadRegistrationMedia", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/view}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}.
     */
    public JsonObject viewRegistrant(Map<String, ?> params) {
        return call("viewRegistrant", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/view}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}.
     */
    public JsonObject viewRegistrant(Object request) {
        return call("viewRegistrant", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/view}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}.
     */
    public JsonObject viewRegistrant() {
        return call("viewRegistrant", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/delete}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}, {@code registrant_ids}.
     */
    public JsonObject deleteRegistrants(Map<String, ?> params) {
        return call("deleteRegistrants", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/delete}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}, {@code registrant_ids}.
     */
    public JsonObject deleteRegistrants(Object request) {
        return call("deleteRegistrants", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/delete}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}, {@code registrant_ids}.
     */
    public JsonObject deleteRegistrants() {
        return call("deleteRegistrants", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/resend}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}.
     */
    public JsonObject resendRegistrantEmail(Map<String, ?> params) {
        return call("resendRegistrantEmail", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/resend}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}.
     */
    public JsonObject resendRegistrantEmail(Object request) {
        return call("resendRegistrantEmail", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/resend}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrant_id}, {@code email}.
     */
    public JsonObject resendRegistrantEmail() {
        return call("resendRegistrantEmail", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/import}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrants}, {@code contact_group_id}.
     */
    public JsonObject importRegistrants(Map<String, ?> params) {
        return call("importRegistrants", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/import}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrants}, {@code contact_group_id}.
     */
    public JsonObject importRegistrants(Object request) {
        return call("importRegistrants", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/import}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code registrants}, {@code contact_group_id}.
     */
    public JsonObject importRegistrants() {
        return call("importRegistrants", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/export}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     * <p>Returns the response body as text (CSV), not JSON.
     */
    public String exportRegistrants(Map<String, ?> params) {
        return callText("exportRegistrants", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/export}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     * <p>Returns the response body as text (CSV), not JSON.
     */
    public String exportRegistrants(Object request) {
        return callText("exportRegistrants", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/registrants/export}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     * <p>Returns the response body as text (CSV), not JSON.
     */
    public String exportRegistrants() {
        return callText("exportRegistrants", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/payments/list}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     */
    public JsonObject listWebinarPayments(Map<String, ?> params) {
        return call("listWebinarPayments", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/payments/list}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     */
    public JsonObject listWebinarPayments(Object request) {
        return call("listWebinarPayments", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/payments/list}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     */
    public JsonObject listWebinarPayments() {
        return call("listWebinarPayments", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/list}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject listParticipants(Map<String, ?> params) {
        return call("listParticipants", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/list}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject listParticipants(Object request) {
        return call("listParticipants", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/list}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject listParticipants() {
        return call("listParticipants", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/add}.
     * <p>Required: {@code name}, {@code role}.<br>Optional: {@code room}, {@code meeting_id}, {@code email}, {@code initial_destination}, {@code id}, {@code notify}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject addParticipant(Map<String, ?> params) {
        return call("addParticipant", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/add}.
     * <p>Required: {@code name}, {@code role}.<br>Optional: {@code room}, {@code meeting_id}, {@code email}, {@code initial_destination}, {@code id}, {@code notify}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject addParticipant(Object request) {
        return call("addParticipant", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/update}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code participant_id}, {@code email}, {@code role}, {@code initial_destination}, {@code name}, {@code notify}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject updateParticipant(Map<String, ?> params) {
        return call("updateParticipant", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/update}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code participant_id}, {@code email}, {@code role}, {@code initial_destination}, {@code name}, {@code notify}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject updateParticipant(Object request) {
        return call("updateParticipant", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/update}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code participant_id}, {@code email}, {@code role}, {@code initial_destination}, {@code name}, {@code notify}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject updateParticipant() {
        return call("updateParticipant", null);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/remove}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code participant_id}, {@code email}, {@code notify}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject removeParticipant(Map<String, ?> params) {
        return call("removeParticipant", params);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/remove}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code participant_id}, {@code email}, {@code notify}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject removeParticipant(Object request) {
        return call("removeParticipant", request);
    }

    /**
     * POST {@code /api/{apiVersion}/webinar/participants/remove}.
     * <p>Required: none.<br>Optional: {@code room}, {@code meeting_id}, {@code participant_id}, {@code email}, {@code notify}.
     * <p>Available once portal PR #1581 is deployed; older servers answer 404.
     */
    public JsonObject removeParticipant() {
        return call("removeParticipant", null);
    }
}
