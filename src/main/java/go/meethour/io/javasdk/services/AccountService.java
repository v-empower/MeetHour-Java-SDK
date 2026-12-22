package go.meethour.io.javasdk.services;

import java.util.Map;

import com.google.gson.JsonObject;

import go.meethour.io.javasdk.MeetHourClient;

/** Endpoints of the {@code account} module. Obtain it with {@code client.account()}. */
public final class AccountService extends BaseService {

    public AccountService(MeetHourClient client) {
        super(client);
    }

    /**
     * GET {@code /api/{apiVersion}/userdetails}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getUserDetailsFromToken(Map<String, ?> params) {
        return call("getUserDetailsFromToken", params);
    }

    /**
     * GET {@code /api/{apiVersion}/userdetails}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getUserDetailsFromToken(Object request) {
        return call("getUserDetailsFromToken", request);
    }

    /**
     * GET {@code /api/{apiVersion}/userdetails}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getUserDetailsFromToken() {
        return call("getUserDetailsFromToken", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/dashboard}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code isEmailVerified}, {@code isEnabledForEmailVerification}, {@code isEnabledForSmsVerification}, {@code isEnabledForVerification}, {@code isSMSVerified}, {@code isSkipEnabledForEmailVerification}, {@code isSkipEnabledForSmsVerification}, {@code isSkipEnabledForVerification}, {@code max_livestreams_allowed}, {@code notifications_count}, {@code personal_meeting}, {@code summary_report}, {@code total_user_contacts}, {@code total_user_recordings}.
     */
    public JsonObject getDashboard(Map<String, ?> params) {
        return call("getDashboard", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/dashboard}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code isEmailVerified}, {@code isEnabledForEmailVerification}, {@code isEnabledForSmsVerification}, {@code isEnabledForVerification}, {@code isSMSVerified}, {@code isSkipEnabledForEmailVerification}, {@code isSkipEnabledForSmsVerification}, {@code isSkipEnabledForVerification}, {@code max_livestreams_allowed}, {@code notifications_count}, {@code personal_meeting}, {@code summary_report}, {@code total_user_contacts}, {@code total_user_recordings}.
     */
    public JsonObject getDashboard(Object request) {
        return call("getDashboard", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/dashboard}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}, {@code isEmailVerified}, {@code isEnabledForEmailVerification}, {@code isEnabledForSmsVerification}, {@code isEnabledForVerification}, {@code isSMSVerified}, {@code isSkipEnabledForEmailVerification}, {@code isSkipEnabledForSmsVerification}, {@code isSkipEnabledForVerification}, {@code max_livestreams_allowed}, {@code notifications_count}, {@code personal_meeting}, {@code summary_report}, {@code total_user_contacts}, {@code total_user_recordings}.
     */
    public JsonObject getDashboard() {
        return call("getDashboard", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/changepassword}.
     * <p>Required: {@code connewpwd}, {@code cpwd}, {@code newpwd}.<br>Optional: none.
     */
    public JsonObject changePassword(Map<String, ?> params) {
        return call("changePassword", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/changepassword}.
     * <p>Required: {@code connewpwd}, {@code cpwd}, {@code newpwd}.<br>Optional: none.
     */
    public JsonObject changePassword(Object request) {
        return call("changePassword", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/editprofile}.
     * <p>Required: {@code email}, {@code mobile}, {@code name}.<br>Optional: {@code country}, {@code country_code}, {@code gender}, {@code organization}, {@code picture}, {@code timezone}.
     */
    public JsonObject editProfile(Map<String, ?> params) {
        return call("editProfile", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/editprofile}.
     * <p>Required: {@code email}, {@code mobile}, {@code name}.<br>Optional: {@code country}, {@code country_code}, {@code gender}, {@code organization}, {@code picture}, {@code timezone}.
     */
    public JsonObject editProfile(Object request) {
        return call("editProfile", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/user_details}.
     * <p>Required: none.<br>Optional: {@code client_subscription_id}, {@code current_client_id}, {@code meeting_id}, {@code strip_details}, {@code subscription}.
     */
    public JsonObject getUserDetails(Map<String, ?> params) {
        return call("getUserDetails", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/user_details}.
     * <p>Required: none.<br>Optional: {@code client_subscription_id}, {@code current_client_id}, {@code meeting_id}, {@code strip_details}, {@code subscription}.
     */
    public JsonObject getUserDetails(Object request) {
        return call("getUserDetails", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/user_details}.
     * <p>Required: none.<br>Optional: {@code client_subscription_id}, {@code current_client_id}, {@code meeting_id}, {@code strip_details}, {@code subscription}.
     */
    public JsonObject getUserDetails() {
        return call("getUserDetails", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/theme_mode}.
     * <p>Required: {@code theme_mode}.<br>Optional: {@code data}.
     */
    public JsonObject setThemeMode(Map<String, ?> params) {
        return call("setThemeMode", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/theme_mode}.
     * <p>Required: {@code theme_mode}.<br>Optional: {@code data}.
     */
    public JsonObject setThemeMode(Object request) {
        return call("setThemeMode", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/parallelmeeting}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getParallelMeetings(Map<String, ?> params) {
        return call("getParallelMeetings", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/parallelmeeting}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getParallelMeetings(Object request) {
        return call("getParallelMeetings", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/parallelmeeting}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getParallelMeetings() {
        return call("getParallelMeetings", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/currentSubscriptionFeatures}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getCurrentSubscriptionFeatures(Map<String, ?> params) {
        return call("getCurrentSubscriptionFeatures", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/currentSubscriptionFeatures}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getCurrentSubscriptionFeatures(Object request) {
        return call("getCurrentSubscriptionFeatures", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/currentSubscriptionFeatures}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getCurrentSubscriptionFeatures() {
        return call("getCurrentSubscriptionFeatures", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/convert_to_free_account}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject convertToFreeAccount(Map<String, ?> params) {
        return call("convertToFreeAccount", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/convert_to_free_account}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject convertToFreeAccount(Object request) {
        return call("convertToFreeAccount", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/convert_to_free_account}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject convertToFreeAccount() {
        return call("convertToFreeAccount", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/available_features}.
     * <p>Required: none.<br>Optional: {@code subscription_id}.
     */
    public JsonObject getAvailableFeatures(Map<String, ?> params) {
        return call("getAvailableFeatures", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/available_features}.
     * <p>Required: none.<br>Optional: {@code subscription_id}.
     */
    public JsonObject getAvailableFeatures(Object request) {
        return call("getAvailableFeatures", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/available_features}.
     * <p>Required: none.<br>Optional: {@code subscription_id}.
     */
    public JsonObject getAvailableFeatures() {
        return call("getAvailableFeatures", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/delete_account}.
     * <p>Required: {@code email}.<br>Optional: none.
     */
    public JsonObject deleteAccount(Map<String, ?> params) {
        return call("deleteAccount", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/delete_account}.
     * <p>Required: {@code email}.<br>Optional: none.
     */
    public JsonObject deleteAccount(Object request) {
        return call("deleteAccount", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/sendemailverification}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject sendEmailVerification(Map<String, ?> params) {
        return call("sendEmailVerification", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/sendemailverification}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject sendEmailVerification(Object request) {
        return call("sendEmailVerification", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/sendemailverification}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject sendEmailVerification() {
        return call("sendEmailVerification", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/sendsmsverificationcode}.
     * <p>Required: {@code country_code}, {@code mobile}.<br>Optional: none.
     */
    public JsonObject sendSmsVerificationCode(Map<String, ?> params) {
        return call("sendSmsVerificationCode", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/sendsmsverificationcode}.
     * <p>Required: {@code country_code}, {@code mobile}.<br>Optional: none.
     */
    public JsonObject sendSmsVerificationCode(Object request) {
        return call("sendSmsVerificationCode", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/verifysmsverificationcode}.
     * <p>Required: {@code verification_code}.<br>Optional: none.
     */
    public JsonObject verifySmsVerificationCode(Map<String, ?> params) {
        return call("verifySmsVerificationCode", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/verifysmsverificationcode}.
     * <p>Required: {@code verification_code}.<br>Optional: none.
     */
    public JsonObject verifySmsVerificationCode(Object request) {
        return call("verifySmsVerificationCode", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/save_language_preference}.
     * <p>Required: {@code language}.<br>Optional: none.
     */
    public JsonObject saveLanguagePreference(Map<String, ?> params) {
        return call("saveLanguagePreference", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/save_language_preference}.
     * <p>Required: {@code language}.<br>Optional: none.
     */
    public JsonObject saveLanguagePreference(Object request) {
        return call("saveLanguagePreference", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/getLanguages}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getLanguages(Map<String, ?> params) {
        return call("getLanguages", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/getLanguages}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getLanguages(Object request) {
        return call("getLanguages", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/getLanguages}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject getLanguages() {
        return call("getLanguages", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/saveVoiceClonepreference}.
     * <p>Required: {@code voiceClone}.<br>Optional: none.
     */
    public JsonObject saveVoiceClonePreference(Map<String, ?> params) {
        return call("saveVoiceClonePreference", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/saveVoiceClonepreference}.
     * <p>Required: {@code voiceClone}.<br>Optional: none.
     */
    public JsonObject saveVoiceClonePreference(Object request) {
        return call("saveVoiceClonePreference", request);
    }
}
