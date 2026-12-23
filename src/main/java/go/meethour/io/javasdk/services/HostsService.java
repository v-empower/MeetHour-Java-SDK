package go.meethour.io.javasdk.services;

import java.util.Map;

import com.google.gson.JsonObject;

import go.meethour.io.javasdk.MeetHourClient;

/** Endpoints of the {@code hosts} module. Obtain it with {@code client.hosts()}. */
public final class HostsService extends BaseService {

    public HostsService(MeetHourClient client) {
        super(client);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addhost}.
     * <p>Required: {@code subscription_id}, {@code usercontact_id}.<br>Optional: none.
     */
    public JsonObject addHost(Map<String, ?> params) {
        return call("addHost", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addhost}.
     * <p>Required: {@code subscription_id}, {@code usercontact_id}.<br>Optional: none.
     */
    public JsonObject addHost(Object request) {
        return call("addHost", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/edithost}.
     * <p>Required: {@code host_id}, {@code usercontact_id}.<br>Optional: none.
     */
    public JsonObject editHost(Map<String, ?> params) {
        return call("editHost", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/edithost}.
     * <p>Required: {@code host_id}, {@code usercontact_id}.<br>Optional: none.
     */
    public JsonObject editHost(Object request) {
        return call("editHost", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/deletehost}.
     * <p>Required: {@code host_id}.<br>Optional: none.
     */
    public JsonObject deleteHost(Map<String, ?> params) {
        return call("deleteHost", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/deletehost}.
     * <p>Required: {@code host_id}.<br>Optional: none.
     */
    public JsonObject deleteHost(Object request) {
        return call("deleteHost", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/hosts}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listHosts(Map<String, ?> params) {
        return call("listHosts", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/hosts}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listHosts(Object request) {
        return call("listHosts", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/hosts}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listHosts() {
        return call("listHosts", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/hostpermissions}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listHostPermissions(Map<String, ?> params) {
        return call("listHostPermissions", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/hostpermissions}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listHostPermissions(Object request) {
        return call("listHostPermissions", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/hostpermissions}.
     * <p>Required: none.<br>Optional: none.
     */
    public JsonObject listHostPermissions() {
        return call("listHostPermissions", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/savehostpermissions}.
     * <p>Required: {@code host_id}.<br>Optional: {@code config_settings}, {@code create_contact}, {@code developer_settings}, {@code get_all_analytics}, {@code get_all_contacts}, {@code get_all_invoices}, {@code get_all_recordings}, {@code get_own_analytics}, {@code get_own_contacts}, {@code get_own_invoice}, {@code get_own_recordings}, {@code theme_settings}, {@code ui_settings}.
     */
    public JsonObject saveHostPermissions(Map<String, ?> params) {
        return call("saveHostPermissions", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/savehostpermissions}.
     * <p>Required: {@code host_id}.<br>Optional: {@code config_settings}, {@code create_contact}, {@code developer_settings}, {@code get_all_analytics}, {@code get_all_contacts}, {@code get_all_invoices}, {@code get_all_recordings}, {@code get_own_analytics}, {@code get_own_contacts}, {@code get_own_invoice}, {@code get_own_recordings}, {@code theme_settings}, {@code ui_settings}.
     */
    public JsonObject saveHostPermissions(Object request) {
        return call("saveHostPermissions", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/gethostpermissions}.
     * <p>Required: {@code host_id}.<br>Optional: none.
     */
    public JsonObject getHostPermissions(Map<String, ?> params) {
        return call("getHostPermissions", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/gethostpermissions}.
     * <p>Required: {@code host_id}.<br>Optional: none.
     */
    public JsonObject getHostPermissions(Object request) {
        return call("getHostPermissions", request);
    }
}
