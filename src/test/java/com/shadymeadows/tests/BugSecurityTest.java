package com.shadymeadows.tests;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import com.shadymeadows.base.BaseTest;
import com.shadymeadows.base.PlaywrightFactory;
import com.shadymeadows.config.Config;
import com.shadymeadows.pages.HomePage;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;

import static org.testng.Assert.*;

public class BugSecurityTest extends BaseTest {

    private static final String[] DB_ERROR_WORDS = {"sql", "jdbc", "hibernate", "exception", "stack trace"};

    private Playwright apiPlaywright;
    private APIRequestContext api;

    @BeforeClass(alwaysRun = true)
    public void setUpApi() {
        apiPlaywright = PlaywrightFactory.createForApi();
        api = apiPlaywright.request().newContext(new APIRequest.NewContextOptions().setBaseURL(Config.BASE_URL));
    }

    @AfterClass(alwaysRun = true)
    public void tearDownApi() {
        if (api != null) api.dispose();
        if (apiPlaywright != null) apiPlaywright.close();
    }

    @DataProvider(name = "payloads")
    public Object[][] payloads() {
        return new Object[][]{{"' OR '1'='1"}, {"admin'--"}};
    }

    @Test(dataProvider = "payloads", groups = {"bug", "security"},
            description = "SEC-001: Contact form handles SQL-injection text safely")
    public void contactFormHandlesSqlPayload(String payload) {
        HomePage home = new HomePage(page).open();
        home.fillContactForm(
                payload,                              // name
                "thanuji@example.com",
                "07712345678901",
                payload + " subject",                 // subject
                payload + " padding text to pass the minimum message length");
        home.submitContactForm();

        // wait for the page to react (confirmation or validation errors), then inspect it
        if (!home.isSuccessDisplayed(5000)) {
            home.isErrorDisplayed(3000);
        }
        String body = home.getBodyText().toLowerCase();
        for (String word : DB_ERROR_WORDS) {
            assertFalse(body.contains(word),
                    "SEC-001: page shows '" + word + "' after payload " + payload);
        }
    }

    @DataProvider(name = "sqlLogins")
    public Object[][] sqlLogins() {
        return new Object[][]{
                {"admin'--", "anything"},
                {"' OR '1'='1", "' OR '1'='1"},
                {"admin", "' OR '1'='1"}
        };
    }

    @Test(dataProvider = "sqlLogins", groups = {"bug", "security"},
            description = "SEC-001: Login cannot be bypassed with SQL-injection text")
    public void loginIsNotBypassed(String username, String password) {
        APIResponse response = api.post("/api/auth/login",
                RequestOptions.create().setData(Map.of("username", username, "password", password)));

        assertNotEquals(response.status(), 200, "SEC-001 reproduced: login succeeded with " + username);
        assertTrue(response.status() < 500, "SEC-001: server error " + response.status() + " for " + username);
        String body = response.text().toLowerCase();
        for (String word : DB_ERROR_WORDS) {
            assertFalse(body.contains(word), "SEC-001: response exposes '" + word + "'");
        }
    }
}