package go.meethour.io.javasdk.types;

import java.util.HashMap;
import java.util.Map;

import com.google.gson.Gson;

public class GenerateJwt {
    private String meetingId;
    private Integer contactId;
    private Object uiConfig;
    /**
     * Optional conference config. customResolution: 720, 480, 360 or 240 lock the quality; 1080 (Full HD) or
     * 2160 (Ultra HD) set the starting quality and ceiling and need the meeting owner's plan (code 1151).
     * Any other value answers code 1150.
     */
    private Object config;

    public GenerateJwt(String meetingId, Integer contactId, Object uiConfig, Object config) {
        this.meetingId = meetingId;
        this.contactId = contactId;
        this.uiConfig = uiConfig;
        this.config = config;
    }

    public GenerateJwt(String meetingId) {
        this(meetingId, null, null, null);
    }

    public String prepare() {
        Map<String, Object> generateJwt = new HashMap<String, Object>();
        generateJwt.put("meeting_id", meetingId);
        generateJwt.put("contact_id", contactId);

        if (config != null) {
            generateJwt.put("config", config);
        }
        if (uiConfig != null) {
            generateJwt.put("ui_config", uiConfig);
        }
        Gson gson = new Gson();
        return gson.toJson(generateJwt);
    }
}
