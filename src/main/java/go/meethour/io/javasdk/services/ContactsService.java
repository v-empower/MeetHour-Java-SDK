package go.meethour.io.javasdk.services;

import java.util.Map;

import com.google.gson.JsonObject;

import go.meethour.io.javasdk.MeetHourClient;

/** Endpoints of the {@code contacts} module. Obtain it with {@code client.contacts()}. */
public final class ContactsService extends BaseService {

    public ContactsService(MeetHourClient client) {
        super(client);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addcontact}.
     * <p>Required: {@code email}, {@code firstname}.<br>Optional: {@code country_code}, {@code image}, {@code is_show_portal}, {@code lastname}, {@code phone}, {@code subscription_id}.
     */
    public JsonObject addContact(Map<String, ?> params) {
        return call("addContact", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addcontact}.
     * <p>Required: {@code email}, {@code firstname}.<br>Optional: {@code country_code}, {@code image}, {@code is_show_portal}, {@code lastname}, {@code phone}, {@code subscription_id}.
     */
    public JsonObject addContact(Object request) {
        return call("addContact", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/editcontact}.
     * <p>Required: {@code contact_id}, {@code email}, {@code firstname}.<br>Optional: {@code country_code}, {@code image}, {@code is_show_portal}, {@code lastname}, {@code phone}.
     */
    public JsonObject editContact(Map<String, ?> params) {
        return call("editContact", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/editcontact}.
     * <p>Required: {@code contact_id}, {@code email}, {@code firstname}.<br>Optional: {@code country_code}, {@code image}, {@code is_show_portal}, {@code lastname}, {@code phone}.
     */
    public JsonObject editContact(Object request) {
        return call("editContact", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/deletecontact}.
     * <p>Required: {@code contact_id}.<br>Optional: {@code subscription_id}.
     */
    public JsonObject deleteContact(Map<String, ?> params) {
        return call("deleteContact", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/deletecontact}.
     * <p>Required: {@code contact_id}.<br>Optional: {@code subscription_id}.
     */
    public JsonObject deleteContact(Object request) {
        return call("deleteContact", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addgroup}.
     * <p>Required: {@code name}.<br>Optional: {@code description}, {@code image}, {@code subscription_id}.
     */
    public JsonObject addGroup(Map<String, ?> params) {
        return call("addGroup", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addgroup}.
     * <p>Required: {@code name}.<br>Optional: {@code description}, {@code image}, {@code subscription_id}.
     */
    public JsonObject addGroup(Object request) {
        return call("addGroup", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/editgroup}.
     * <p>Required: {@code group_id}, {@code name}.<br>Optional: {@code description}, {@code image}.
     */
    public JsonObject editGroup(Map<String, ?> params) {
        return call("editGroup", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/editgroup}.
     * <p>Required: {@code group_id}, {@code name}.<br>Optional: {@code description}, {@code image}.
     */
    public JsonObject editGroup(Object request) {
        return call("editGroup", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/deletegroup}.
     * <p>Required: {@code group_id}.<br>Optional: none.
     */
    public JsonObject deleteGroup(Map<String, ?> params) {
        return call("deleteGroup", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/deletegroup}.
     * <p>Required: {@code group_id}.<br>Optional: none.
     */
    public JsonObject deleteGroup(Object request) {
        return call("deleteGroup", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/groups}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}.
     */
    public JsonObject listGroups(Map<String, ?> params) {
        return call("listGroups", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/groups}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}.
     */
    public JsonObject listGroups(Object request) {
        return call("listGroups", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/groups}.
     * <p>Required: none.<br>Optional: {@code filter_by_subscription_id}.
     */
    public JsonObject listGroups() {
        return call("listGroups", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/contacts}.
     * <p>Required: none.<br>Optional: {@code exclude_hosts}, {@code filter_by_subscription_id}, {@code from_user_id}, {@code group_id}, {@code limit}, {@code page}.
     */
    public JsonObject listContacts(Map<String, ?> params) {
        return call("listContacts", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/contacts}.
     * <p>Required: none.<br>Optional: {@code exclude_hosts}, {@code filter_by_subscription_id}, {@code from_user_id}, {@code group_id}, {@code limit}, {@code page}.
     */
    public JsonObject listContacts(Object request) {
        return call("listContacts", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/contacts}.
     * <p>Required: none.<br>Optional: {@code exclude_hosts}, {@code filter_by_subscription_id}, {@code from_user_id}, {@code group_id}, {@code limit}, {@code page}.
     */
    public JsonObject listContacts() {
        return call("listContacts", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addcontacttogroup}.
     * <p>Required: {@code contact_id}, {@code group_id}.<br>Optional: none.
     */
    public JsonObject addContactToGroup(Map<String, ?> params) {
        return call("addContactToGroup", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addcontacttogroup}.
     * <p>Required: {@code contact_id}, {@code group_id}.<br>Optional: none.
     */
    public JsonObject addContactToGroup(Object request) {
        return call("addContactToGroup", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/groupcontacts}.
     * <p>Required: {@code group_id}.<br>Optional: {@code include_contacts}, {@code limit}, {@code page}.
     */
    public JsonObject listGroupContacts(Map<String, ?> params) {
        return call("listGroupContacts", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/groupcontacts}.
     * <p>Required: {@code group_id}.<br>Optional: {@code include_contacts}, {@code limit}, {@code page}.
     */
    public JsonObject listGroupContacts(Object request) {
        return call("listGroupContacts", request);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/getContactSearch}.
     * <p>Required: {@code search_string}.<br>Optional: {@code filter_by_subscription_id}.
     */
    public JsonObject searchContacts(Map<String, ?> params) {
        return call("searchContacts", params);
    }

    /**
     * POST {@code /api/{apiVersion}/meeting/getContactSearch}.
     * <p>Required: {@code search_string}.<br>Optional: {@code filter_by_subscription_id}.
     */
    public JsonObject searchContacts(Object request) {
        return call("searchContacts", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addmultiplecontactstogroup}.
     * <p>Required: {@code contact_id}, {@code group_id}.<br>Optional: none.
     */
    public JsonObject addContactsToGroup(Map<String, ?> params) {
        return call("addContactsToGroup", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/addmultiplecontactstogroup}.
     * <p>Required: {@code contact_id}, {@code group_id}.<br>Optional: none.
     */
    public JsonObject addContactsToGroup(Object request) {
        return call("addContactsToGroup", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/removemultiplecontactsfromgroup}.
     * <p>Required: {@code contact_id}, {@code group_id}.<br>Optional: none.
     */
    public JsonObject removeContactsFromGroup(Map<String, ?> params) {
        return call("removeContactsFromGroup", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/removemultiplecontactsfromgroup}.
     * <p>Required: {@code contact_id}, {@code group_id}.<br>Optional: none.
     */
    public JsonObject removeContactsFromGroup(Object request) {
        return call("removeContactsFromGroup", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/importgroupcontacts}.
     * <p>Required: {@code group_id}.<br>Optional: {@code contacts}, {@code csv}, {@code subscription_id}.
     */
    public JsonObject importGroupContacts(Map<String, ?> params) {
        return call("importGroupContacts", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/importgroupcontacts}.
     * <p>Required: {@code group_id}.<br>Optional: {@code contacts}, {@code csv}, {@code subscription_id}.
     */
    public JsonObject importGroupContacts(Object request) {
        return call("importGroupContacts", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/copymultiplecontacts}.
     * <p>Required: none.<br>Optional: {@code contact_list_copy}, {@code copy_subscription_id}.
     */
    public JsonObject copyContacts(Map<String, ?> params) {
        return call("copyContacts", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/copymultiplecontacts}.
     * <p>Required: none.<br>Optional: {@code contact_list_copy}, {@code copy_subscription_id}.
     */
    public JsonObject copyContacts(Object request) {
        return call("copyContacts", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/copymultiplecontacts}.
     * <p>Required: none.<br>Optional: {@code contact_list_copy}, {@code copy_subscription_id}.
     */
    public JsonObject copyContacts() {
        return call("copyContacts", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/movemultiplecontacts}.
     * <p>Required: none.<br>Optional: {@code contact_list_move}, {@code move_subscription_id}.
     */
    public JsonObject moveContacts(Map<String, ?> params) {
        return call("moveContacts", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/movemultiplecontacts}.
     * <p>Required: none.<br>Optional: {@code contact_list_move}, {@code move_subscription_id}.
     */
    public JsonObject moveContacts(Object request) {
        return call("moveContacts", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/movemultiplecontacts}.
     * <p>Required: none.<br>Optional: {@code contact_list_move}, {@code move_subscription_id}.
     */
    public JsonObject moveContacts() {
        return call("moveContacts", null);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/assign_contacts}.
     * <p>Required: none.<br>Optional: {@code all_contacts}, {@code contact_list}, {@code from_user_id}, {@code to_user_id}.
     */
    public JsonObject assignContacts(Map<String, ?> params) {
        return call("assignContacts", params);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/assign_contacts}.
     * <p>Required: none.<br>Optional: {@code all_contacts}, {@code contact_list}, {@code from_user_id}, {@code to_user_id}.
     */
    public JsonObject assignContacts(Object request) {
        return call("assignContacts", request);
    }

    /**
     * POST {@code /api/{apiVersion}/customer/assign_contacts}.
     * <p>Required: none.<br>Optional: {@code all_contacts}, {@code contact_list}, {@code from_user_id}, {@code to_user_id}.
     */
    public JsonObject assignContacts() {
        return call("assignContacts", null);
    }
}
