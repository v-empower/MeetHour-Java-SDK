package go.meethour.io.javasdk.services;

import com.google.gson.JsonObject;

import go.meethour.io.javasdk.MeetHourClient;

/** Shared base of the per-module services: every method delegates to {@link MeetHourClient#call}. */
public abstract class BaseService {

    protected final MeetHourClient client;

    protected BaseService(MeetHourClient client) {
        this.client = client;
    }

    protected JsonObject call(String name, Object params) {
        return client.call(name, params);
    }

    protected String callText(String name, Object params) {
        return client.callText(name, params);
    }
}
