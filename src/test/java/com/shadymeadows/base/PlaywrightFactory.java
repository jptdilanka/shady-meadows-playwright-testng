package com.shadymeadows.base;

import com.microsoft.playwright.Playwright;
import com.shadymeadows.config.Config;

import java.util.Map;

public final class PlaywrightFactory {

    private PlaywrightFactory() {}

    public static Playwright create() {
        return Config.BROWSER.equals("chrome") ? createWithoutBrowserDownload() : Playwright.create();
    }

    public static Playwright createForApi() {
        return createWithoutBrowserDownload();
    }

    private static Playwright createWithoutBrowserDownload() {
        return Playwright.create(new Playwright.CreateOptions()
                .setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")));
    }
}