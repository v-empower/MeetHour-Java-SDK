package go.meethour.io.javasdk.services;

import java.util.Map;

import com.google.gson.JsonObject;

import go.meethour.io.javasdk.MeetHourClient;

/** Endpoints of the {@code recordings} module. Obtain it with {@code client.recordings()}. */
public final class RecordingsService extends BaseService {

    public RecordingsService(MeetHourClient client) {
        super(client);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/recordsettings}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code filter_by}.
     */
    public JsonObject getRecordingSettings(Map<String, ?> params) {
        return call("getRecordingSettings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/recordsettings}.
     * <p>Required: {@code meeting_id}.<br>Optional: {@code filter_by}.
     */
    public JsonObject getRecordingSettings(Object request) {
        return call("getRecordingSettings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/videorecordinglist}.
     * <p>Required: none.<br>Optional: {@code filter_by}, {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listRecordings(Map<String, ?> params) {
        return call("listRecordings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/videorecordinglist}.
     * <p>Required: none.<br>Optional: {@code filter_by}, {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listRecordings(Object request) {
        return call("listRecordings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/videorecordinglist}.
     * <p>Required: none.<br>Optional: {@code filter_by}, {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listRecordings() {
        return call("listRecordings", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/deleterecording}.
     * <p>Required: {@code recording_id}.<br>Optional: none.
     */
    public JsonObject deleteRecording(Map<String, ?> params) {
        return call("deleteRecording", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/deleterecording}.
     * <p>Required: {@code recording_id}.<br>Optional: none.
     */
    public JsonObject deleteRecording(Object request) {
        return call("deleteRecording", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/getsinglerecording}.
     * <p>Required: {@code recording_id}.<br>Optional: none.
     */
    public JsonObject getRecording(Map<String, ?> params) {
        return call("getRecording", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/getsinglerecording}.
     * <p>Required: {@code recording_id}.<br>Optional: none.
     */
    public JsonObject getRecording(Object request) {
        return call("getRecording", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/transcriptionslist}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listTranscriptions(Map<String, ?> params) {
        return call("listTranscriptions", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/transcriptionslist}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listTranscriptions(Object request) {
        return call("listTranscriptions", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/transcriptionslist}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code limit}, {@code meeting_id}, {@code page}.
     */
    public JsonObject listTranscriptions() {
        return call("listTranscriptions", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/viewtranscription}.
     * <p>Required: {@code transcription_id}.<br>Optional: none.
     */
    public JsonObject viewTranscription(Map<String, ?> params) {
        return call("viewTranscription", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/viewtranscription}.
     * <p>Required: {@code transcription_id}.<br>Optional: none.
     */
    public JsonObject viewTranscription(Object request) {
        return call("viewTranscription", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/transcriptionquota}.
     * <p>Required: none.<br>Optional: {@code current_subcription_plan}, {@code price}, {@code total_host_accounts}.
     */
    public JsonObject getTranscriptionQuota(Map<String, ?> params) {
        return call("getTranscriptionQuota", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/transcriptionquota}.
     * <p>Required: none.<br>Optional: {@code current_subcription_plan}, {@code price}, {@code total_host_accounts}.
     */
    public JsonObject getTranscriptionQuota(Object request) {
        return call("getTranscriptionQuota", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/transcriptionquota}.
     * <p>Required: none.<br>Optional: {@code current_subcription_plan}, {@code price}, {@code total_host_accounts}.
     */
    public JsonObject getTranscriptionQuota() {
        return call("getTranscriptionQuota", null);
    }
}
