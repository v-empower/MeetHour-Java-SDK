package go.meethour.io.javasdk.types;

import java.util.HashMap;
import java.util.Map;

import com.google.gson.Gson;

/**
 * Body for the completed meetings API. All fields are optional: set them with the setters
 * (they return this) or the constructor.
 */
public class CompletedMeetings {
    private Integer limit;
    private Integer page;
    private Integer showAll;

    public CompletedMeetings() {
        this.limit = null;
        this.page = null;
        this.showAll = null;
    }

    public CompletedMeetings(Integer limit, Integer page, Integer showAll) {
        this.limit = limit;
        this.page = page;
        this.showAll = showAll;
    }

    /** Meetings per page. */
    public CompletedMeetings setLimit(Integer limit) { this.limit = limit; return this; }
    /** Page number, starting at 1. */
    public CompletedMeetings setPage(Integer page) { this.page = page; return this; }
    /** 1 to list every meeting of the account, 0 for only your own. */
    public CompletedMeetings setShowAll(Integer showAll) { this.showAll = showAll; return this; }

    public String prepare() {
        Map<String, Object> completeMeeting = new HashMap<String, Object>();
        if (this.showAll != null) {
            completeMeeting.put("show_all", this.showAll);
        }
        if (this.limit != null) {
            completeMeeting.put("limit", this.limit);
        }
        if (this.page != null) {
            completeMeeting.put("page", this.page);
        }
        Gson gson = new Gson();
        return gson.toJson(completeMeeting);

    }

}
