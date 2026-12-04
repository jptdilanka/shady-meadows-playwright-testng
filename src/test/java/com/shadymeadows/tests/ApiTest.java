package com.shadymeadows.tests;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import com.shadymeadows.config.Config;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import com.shadymeadows.base.PlaywrightFactory;

import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/** API tests - no browser needed, so this class does not extend BaseTest. */
public class ApiTest {

    private Playwright playwright;
    private APIRequestContext api;

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        playwright = PlaywrightFactory.createForApi();
        api = playwright.request().newContext(new APIRequest.NewContextOptions().setBaseURL(Config.BASE_URL));
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (api != null) api.dispose();
        if (playwright != null) playwright.close();
    }

    @Test(description = "TC-API01: GET /api/room returns rooms")
    public void getRooms() {
        APIResponse response = api.get("/api/room");
        assertEquals(response.status(), 200);

        JsonObject json = JsonParser.parseString(response.text()).getAsJsonObject();
        assertTrue(json.has("rooms"), "Response has no 'rooms' field");
        assertTrue(json.getAsJsonArray("rooms").size() > 0, "Room list is empty");
    }

    @Test(description = "TC-API02: Login with valid credentials")
    public void loginValid() {
        APIResponse response = api.post("/api/auth/login", RequestOptions.create()
                .setData(Map.of("username", Config.ADMIN_USER, "password", Config.ADMIN_PASSWORD)));
        assertEquals(response.status(), 200);
    }

    @Test(description = "TC-API03: Login with wrong password is rejected")
    public void loginInvalid() {
        APIResponse response = api.post("/api/auth/login", RequestOptions.create()
                .setData(Map.of("username", Config.ADMIN_USER, "password", "wrong-password")));
        assertEquals(response.status(), 403);
    }

    @Test(description = "TC-API04: POST /api/message accepts a valid message")
    public void postValidMessage() {
        APIResponse response = api.post("/api/message", RequestOptions.create().setData(Map.of(
                "name", "API Tester",
                "email", "api@example.com",
                "phone", "07712345678901",
                "subject", "API test subject",
                "description", "This message was created by an automated API test.")));
        int status = response.status();
        assertTrue(status == 200 || status == 201, "Unexpected status: " + status);
    }

    @Test(description = "TC-API05: POST /api/message rejects an empty payload")
    public void postInvalidMessage() {
        APIResponse response = api.post("/api/message", RequestOptions.create().setData(Map.of()));
        assertEquals(response.status(), 400);
    }
}
