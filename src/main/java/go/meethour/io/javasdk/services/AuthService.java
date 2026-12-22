package go.meethour.io.javasdk.services;

import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.JsonObject;

import go.meethour.io.javasdk.MeetHourClient;

/** Endpoints of the {@code auth} module. Obtain it with {@code client.auth()}. */
public final class AuthService extends BaseService {

    public AuthService(MeetHourClient client) {
        super(client);
    }

    /** Password-grant login with the client credentials from the builder; stores the tokens. */
    public JsonObject login(String username, String password) {
        Map<String, Object> p = new LinkedHashMap<>();
        p.put("username", username);
        p.put("password", password);
        return call("login", p);
    }

    /** Refreshes the access token with the stored refresh token and stores the new tokens. */
    public JsonObject refreshToken() {
        return call("refreshToken", null);
    }

    /** Sends the password reset e-mail, using the client credentials from the builder. */
    public JsonObject forgotPassword(String email) {
        Map<String, Object> p = new LinkedHashMap<>();
        p.put("email", email);
        return call("forgotPassword", p);
    }

    /**
     * POST {@code /oauth/token} (no access token needed).
     * <p>Required: {@code client_id}, {@code client_secret}, {@code username}, {@code password}.<br>Optional: {@code grant_type}, {@code scope}.
     */
    public JsonObject login(Map<String, ?> params) {
        return call("login", params);
    }

    /**
     * POST {@code /oauth/token} (no access token needed).
     * <p>Required: {@code client_id}, {@code client_secret}, {@code username}, {@code password}.<br>Optional: {@code grant_type}, {@code scope}.
     */
    public JsonObject login(Object request) {
        return call("login", request);
    }

    /**
     * POST {@code /oauth/token} (no access token needed).
     * <p>Required: {@code client_id}, {@code client_secret}, {@code refresh_token}.<br>Optional: {@code grant_type}, {@code scope}.
     */
    public JsonObject refreshToken(Map<String, ?> params) {
        return call("refreshToken", params);
    }

    /**
     * POST {@code /oauth/token} (no access token needed).
     * <p>Required: {@code client_id}, {@code client_secret}, {@code refresh_token}.<br>Optional: {@code grant_type}, {@code scope}.
     */
    public JsonObject refreshToken(Object request) {
        return call("refreshToken", request);
    }

    /**
     * POST {@code /api/{apiVersion}/register} (no access token needed).
     * <p>Required: {@code country}, {@code country_code}, {@code email}, {@code mobile}, {@code name}, {@code password}, {@code timezone}.<br>Optional: {@code data}, {@code device_token}, {@code device_type}, {@code strip_details}, {@code subscription}.
     */
    public JsonObject register(Map<String, ?> params) {
        return call("register", params);
    }

    /**
     * POST {@code /api/{apiVersion}/register} (no access token needed).
     * <p>Required: {@code country}, {@code country_code}, {@code email}, {@code mobile}, {@code name}, {@code password}, {@code timezone}.<br>Optional: {@code data}, {@code device_token}, {@code device_type}, {@code strip_details}, {@code subscription}.
     */
    public JsonObject register(Object request) {
        return call("register", request);
    }

    /**
     * POST {@code /api/{apiVersion}/social_login} (no access token needed).
     * <p>Required: {@code device_token}, {@code device_type}, {@code email}, {@code login_by}, {@code name}, {@code social_unique_id}.<br>Optional: {@code country}, {@code country_code}, {@code data}, {@code mobile}, {@code strip_details}, {@code subscription}, {@code timezone}.
     */
    public JsonObject socialLogin(Map<String, ?> params) {
        return call("socialLogin", params);
    }

    /**
     * POST {@code /api/{apiVersion}/social_login} (no access token needed).
     * <p>Required: {@code device_token}, {@code device_type}, {@code email}, {@code login_by}, {@code name}, {@code social_unique_id}.<br>Optional: {@code country}, {@code country_code}, {@code data}, {@code mobile}, {@code strip_details}, {@code subscription}, {@code timezone}.
     */
    public JsonObject socialLogin(Object request) {
        return call("socialLogin", request);
    }

    /**
     * POST {@code /api/{apiVersion}/forgotpassword} (no access token needed).
     * <p>Required: {@code client_id}, {@code client_secret}, {@code email}.<br>Optional: none.
     */
    public JsonObject forgotPassword(Map<String, ?> params) {
        return call("forgotPassword", params);
    }

    /**
     * POST {@code /api/{apiVersion}/forgotpassword} (no access token needed).
     * <p>Required: {@code client_id}, {@code client_secret}, {@code email}.<br>Optional: none.
     */
    public JsonObject forgotPassword(Object request) {
        return call("forgotPassword", request);
    }
}
