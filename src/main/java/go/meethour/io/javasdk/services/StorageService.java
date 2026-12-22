package go.meethour.io.javasdk.services;

import java.util.Map;

import com.google.gson.JsonObject;

import go.meethour.io.javasdk.MeetHourClient;

/** Endpoints of the {@code storage} module. Obtain it with {@code client.storage()}. */
public final class StorageService extends BaseService {

    public StorageService(MeetHourClient client) {
        super(client);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/livestreamsettings}.
     * <p>Required: {@code meeting_id}.<br>Optional: none.
     */
    public JsonObject getLiveStreamSettings(Map<String, ?> params) {
        return call("getLiveStreamSettings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/livestreamsettings}.
     * <p>Required: {@code meeting_id}.<br>Optional: none.
     */
    public JsonObject getLiveStreamSettings(Object request) {
        return call("getLiveStreamSettings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/savelivestreamsettings}.
     * <p>Required: none.<br>Optional: {@code customrtmp_stream_key}, {@code customrtmps_stream_key}, {@code facebook_stream_key}, {@code instagram_stream_key}, {@code linkedin_stream_key}, {@code meethour_recording}, {@code twich_stream_key}, {@code vimeo_stream_key}, {@code youtube_stream_key}.
     */
    public JsonObject saveLiveStreamSettings(Map<String, ?> params) {
        return call("saveLiveStreamSettings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/savelivestreamsettings}.
     * <p>Required: none.<br>Optional: {@code customrtmp_stream_key}, {@code customrtmps_stream_key}, {@code facebook_stream_key}, {@code instagram_stream_key}, {@code linkedin_stream_key}, {@code meethour_recording}, {@code twich_stream_key}, {@code vimeo_stream_key}, {@code youtube_stream_key}.
     */
    public JsonObject saveLiveStreamSettings(Object request) {
        return call("saveLiveStreamSettings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/savelivestreamsettings}.
     * <p>Required: none.<br>Optional: {@code customrtmp_stream_key}, {@code customrtmps_stream_key}, {@code facebook_stream_key}, {@code instagram_stream_key}, {@code linkedin_stream_key}, {@code meethour_recording}, {@code twich_stream_key}, {@code vimeo_stream_key}, {@code youtube_stream_key}.
     */
    public JsonObject saveLiveStreamSettings() {
        return call("saveLiveStreamSettings", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/default_livestream_settings}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject saveDefaultLiveStreamSettings(Map<String, ?> params) {
        return call("saveDefaultLiveStreamSettings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/default_livestream_settings}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject saveDefaultLiveStreamSettings(Object request) {
        return call("saveDefaultLiveStreamSettings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/default_livestream_settings}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject saveDefaultLiveStreamSettings() {
        return call("saveDefaultLiveStreamSettings", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/savedropboxtoken}.
     * <p>Required: {@code dropbox_token}, {@code expires}, {@code meeting_id}, {@code refresh_token}.<br>Optional: none.
     */
    public JsonObject saveDropboxToken(Map<String, ?> params) {
        return call("saveDropboxToken", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/savedropboxtoken}.
     * <p>Required: {@code dropbox_token}, {@code expires}, {@code meeting_id}, {@code refresh_token}.<br>Optional: none.
     */
    public JsonObject saveDropboxToken(Object request) {
        return call("saveDropboxToken", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/saveonedrivetoken}.
     * <p>Required: {@code expires_in}, {@code meeting_id}, {@code onedrive_token}, {@code refresh_token}.<br>Optional: none.
     */
    public JsonObject saveOneDriveToken(Map<String, ?> params) {
        return call("saveOneDriveToken", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/saveonedrivetoken}.
     * <p>Required: {@code expires_in}, {@code meeting_id}, {@code onedrive_token}, {@code refresh_token}.<br>Optional: none.
     */
    public JsonObject saveOneDriveToken(Object request) {
        return call("saveOneDriveToken", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/save_default_storage}.
     * <p>Required: {@code default_recording_storage}.<br>Optional: none.
     */
    public JsonObject saveDefaultStorage(Map<String, ?> params) {
        return call("saveDefaultStorage", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/save_default_storage}.
     * <p>Required: {@code default_recording_storage}.<br>Optional: none.
     */
    public JsonObject saveDefaultStorage(Object request) {
        return call("saveDefaultStorage", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/onedriveauth}.
     * <p>Required: {@code code}, {@code code_verifier}, {@code grant_type}, {@code redirect_uri}, {@code refresh_token}.<br>Optional: {@code scope}.
     */
    public JsonObject oneDriveAuth(Map<String, ?> params) {
        return call("oneDriveAuth", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/onedriveauth}.
     * <p>Required: {@code code}, {@code code_verifier}, {@code grant_type}, {@code redirect_uri}, {@code refresh_token}.<br>Optional: {@code scope}.
     */
    public JsonObject oneDriveAuth(Object request) {
        return call("oneDriveAuth", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/logoutCloudProviders}.
     * <p>Required: {@code provider}.<br>Optional: none.
     */
    public JsonObject logoutCloudProviders(Map<String, ?> params) {
        return call("logoutCloudProviders", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/logoutCloudProviders}.
     * <p>Required: {@code provider}.<br>Optional: none.
     */
    public JsonObject logoutCloudProviders(Object request) {
        return call("logoutCloudProviders", request);
    }
}
