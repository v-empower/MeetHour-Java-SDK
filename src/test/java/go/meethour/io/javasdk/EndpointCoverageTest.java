package go.meethour.io.javasdk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Fails when any endpoint in spec/endpoints.json has no SDK method, or when the SDK's
 * registry disagrees with the catalogue.
 */
class EndpointCoverageTest {

    private static JsonArray catalogue;

    @BeforeAll
    static void load() throws IOException {
        String json = Files.readString(Path.of("spec", "endpoints.json"), StandardCharsets.UTF_8);
        catalogue = JsonParser.parseString(json).getAsJsonObject().getAsJsonArray("endpoints");
    }

    @Test
    void catalogueHasEveryPublicEndpoint() {
        assertEquals(114, catalogue.size(), "spec/endpoints.json should list 114 endpoints");
        assertEquals(catalogue.size(), Endpoints.all().size(), "registry size differs from the catalogue");
    }

    @Test
    void everyCatalogueNameHasAModuleMethodAndAFlatMethod() {
        List<String> missing = new ArrayList<>();
        MeetHourClient client = MeetHourClient.builder().build();
        for (JsonElement el : catalogue) {
            JsonObject e = el.getAsJsonObject();
            String module = e.get("module").getAsString();
            String name = e.get("name").getAsString();
            try {
                Object service = MeetHourClient.class.getMethod(module).invoke(client);
                service.getClass().getMethod(name, Map.class);
                service.getClass().getMethod(name, Object.class);
            } catch (ReflectiveOperationException ex) {
                missing.add(module + "." + name);
            }
            try {
                MeetHourClient.class.getMethod(name, Map.class);
                MeetHourClient.class.getMethod(name, Object.class);
            } catch (NoSuchMethodException ex) {
                missing.add("client." + name);
            }
        }
        assertTrue(missing.isEmpty(), "No SDK method for: " + missing);
    }

    @Test
    void registryMatchesCatalogue() {
        Set<String> names = new HashSet<>();
        for (JsonElement el : catalogue) {
            JsonObject e = el.getAsJsonObject();
            String name = e.get("name").getAsString();
            assertTrue(names.add(name), "duplicate name in catalogue: " + name);
            Endpoint ep = Endpoints.get(name);
            assertNotNull(ep, "registry has no endpoint " + name);
            assertEquals(e.get("module").getAsString(), ep.getModule(), name + " module");
            assertEquals(e.get("http").getAsString(), ep.getHttp(), name + " http");
            assertEquals(e.get("path").getAsString(), ep.getPath(), name + " path");
            assertEquals(e.get("versioned").getAsBoolean(), ep.isVersioned(), name + " versioned");
            assertEquals(e.get("auth").getAsBoolean(), ep.isAuth(), name + " auth");
            assertEquals(strings(e.getAsJsonArray("required")), ep.getRequired(), name + " required");
            assertEquals(strings(e.getAsJsonArray("optional")), ep.getOptional(), name + " optional");
            assertEquals(e.has("multipart") ? strings(e.getAsJsonArray("multipart")) : List.of(), ep.getMultipart(),
                    name + " multipart");
            assertEquals(e.has("response") ? e.get("response").getAsString() : "json", ep.getResponse(),
                    name + " response");
            assertEquals(e.has("pending") ? e.get("pending").getAsString() : null, ep.getPending(), name + " pending");
        }
    }

    @Test
    void noArgOverloadExistsOnlyWhenNothingIsRequired() throws Exception {
        for (Endpoint ep : Endpoints.all()) {
            boolean hasNoArg;
            try {
                Method m = MeetHourClient.class.getMethod(ep.getName());
                hasNoArg = m != null;
            } catch (NoSuchMethodException e) {
                hasNoArg = false;
            }
            if (ep.getRequired().isEmpty()) {
                assertTrue(hasNoArg, ep.getName() + " should have a no-argument overload");
            }
        }
    }

    @Test
    void privateEndpointsAreNotExposed() {
        String[] privateNames = {"register", "socialLogin", "getAllFeatures", "getRecordingSettings",
                "getLiveStreamSettings", "sendEmailVerification", "sendSmsVerificationCode",
                "verifySmsVerificationCode", "moderatorOptions", "totalParticipants"};
        List<String> exposed = new ArrayList<>();
        for (String name : privateNames) {
            if (Endpoints.get(name) != null) {
                exposed.add("registry:" + name);
            }
            for (Method m : MeetHourClient.class.getMethods()) {
                if (m.getName().equals(name)) {
                    exposed.add("client." + name);
                }
            }
            for (Endpoint ep : Endpoints.all()) {
                try {
                    Object service = MeetHourClient.class.getMethod(ep.getModule())
                            .invoke(MeetHourClient.builder().build());
                    for (Method m : service.getClass().getMethods()) {
                        if (m.getName().equals(name)) {
                            exposed.add(ep.getModule() + "." + name);
                        }
                    }
                } catch (ReflectiveOperationException e) {
                    throw new AssertionError(e);
                }
            }
        }
        assertTrue(exposed.isEmpty(), "Private endpoints exposed: " + new HashSet<>(exposed));
    }

    @Test
    void meetingsNoLongerOfferVisitorsMode() {
        for (String name : new String[] {"scheduleMeeting", "editMeeting"}) {
            Endpoint ep = Endpoints.get(name);
            for (String field : new String[] {"enable_visitors_mode", "visitors_toggle_mode", "visitors_auto_promote"}) {
                assertTrue(!ep.accepts(field), name + " still lists " + field);
            }
            assertTrue(ep.getName().equals("scheduleMeeting") || ep.accepts("allow_join_before_host"),
                    "editMeeting keeps allow_join_before_host");
        }
    }

    private static List<String> strings(JsonArray a) {
        List<String> out = new ArrayList<>();
        a.forEach(x -> out.add(x.getAsString()));
        return out;
    }
}
