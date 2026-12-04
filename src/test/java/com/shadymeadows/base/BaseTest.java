package com.shadymeadows.base;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.shadymeadows.config.Config;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Parent class for all UI tests.
 *  - one browser per test class (fast)
 *  - a fresh context + page per test method (isolated: no shared cookies/login)
 *  - a screenshot is saved to target/screenshots when a test fails
 */
public abstract class BaseTest {

    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;

    @BeforeClass(alwaysRun = true)
    public void launchBrowser() {
        playwright = PlaywrightFactory.create();

        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
                .setHeadless(Config.HEADLESS)
                .setSlowMo(Config.SLOW_MO);

        switch (Config.BROWSER) {
            case "firefox" -> browser = playwright.firefox().launch(options);
            case "webkit" -> browser = playwright.webkit().launch(options);
            case "chromium" -> browser = playwright.chromium().launch(options);
            // default: use the Google Chrome already installed on this computer
            default -> browser = playwright.chromium().launch(options.setChannel("chrome"));
        }
    }

    @BeforeMethod(alwaysRun = true)
    public void createContextAndPage() {
        context = browser.newContext(new Browser.NewContextOptions().setViewportSize(1366, 768));
        context.setDefaultTimeout(Config.TIMEOUT_MS);
        page = context.newPage();
    }

    @AfterMethod(alwaysRun = true)
    public void closeContext(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE && page != null) {
            try {
                Path dir = Paths.get("target", "screenshots");
                Files.createDirectories(dir);
                page.screenshot(new Page.ScreenshotOptions()
                        .setPath(dir.resolve(result.getMethod().getMethodName() + ".png"))
                        .setFullPage(true));
            } catch (IOException | RuntimeException e) {
                System.err.println("Could not take screenshot: " + e.getMessage());
            }
        }
        if (context != null) {
            context.close();
        }
    }

    @AfterClass(alwaysRun = true)
    public void closeBrowser() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }
}
