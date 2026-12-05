package com.shadymeadows.tests;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.BoundingBox;
import com.microsoft.playwright.options.WaitUntilState;
import com.shadymeadows.base.BaseTest;
import com.shadymeadows.pages.HomePage;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.testng.Assert.*;

public class BugContentUiTest extends BaseTest {

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }

    @Test(groups = "bug", description = "BUG-020: Wheelchair icon has an accessible label")
    public void wheelchairIconHasLabel() {
        new HomePage(page).open();
        Locator icon = page.locator("[class*='wheelchair']").first();
        try {
            icon.waitFor(new Locator.WaitForOptions().setTimeout(8000));
        } catch (PlaywrightException e) {
            throw new SkipException("No wheelchair icon found: update the locator");
        }
        String title = icon.getAttribute("title");
        String aria = icon.getAttribute("aria-label");
        String nearbyText = icon.locator("xpath=..").innerText().toLowerCase();

        assertTrue(notBlank(title) || notBlank(aria) || nearbyText.contains("access"),
                "BUG-020 reproduced: the wheelchair icon has no title, aria-label or nearby explanation");
    }

    @Test(groups = "bug", description = "BUG-022: The location name is spelled consistently")
    public void locationNameIsConsistent() {
        String text = new HomePage(page).open().getBodyText();
        Matcher m = Pattern.compile("\\bnew\\w*fordburyshire\\b", Pattern.CASE_INSENSITIVE).matcher(text);
        Set<String> spellings = new TreeSet<>();
        while (m.find()) {
            spellings.add(m.group().toLowerCase());
        }
        assertTrue(spellings.size() <= 1,
                "BUG-022 reproduced: different spellings of the location appear: " + spellings);
    }

    @Test(groups = "bug", description = "BUG-025a: The map fits a phone-sized screen")
    public void mapFitsSmallViewport() {
        page.setViewportSize(375, 667);
        new HomePage(page).open();
        Locator map = page.locator(".leaflet-container").first();
        try {
            map.waitFor(new Locator.WaitForOptions().setTimeout(8000));
        } catch (PlaywrightException e) {
            throw new SkipException("No Leaflet map (.leaflet-container) found: update the locator");
        }
        BoundingBox box = map.boundingBox();
        assertTrue(box.width <= 375,
                "BUG-025 reproduced: map is " + box.width + "px wide on a 375px screen");
    }

    @Test(groups = "bug", description = "BUG-025b: The zoom-in control zooms the map")
    public void zoomInControlWorks() {
        new HomePage(page).open();
        Locator zoomIn = page.locator(".leaflet-control-zoom-in").first();
        try {
            zoomIn.waitFor(new Locator.WaitForOptions().setTimeout(8000));
        } catch (PlaywrightException e) {
            throw new SkipException("No zoom control found: update the locator");
        }
        int before = maxTileZoom();
        if (before < 0) {
            throw new SkipException("Could not read the map tile zoom level");
        }
        zoomIn.click();
        page.waitForTimeout(1500);
        int after = maxTileZoom();

        assertTrue(after > before,
                "BUG-025 reproduced: zoom level stayed at " + before + " after clicking zoom in");
    }

    @SuppressWarnings("unchecked")
    private int maxTileZoom() {
        List<String> sources = (List<String>) page.locator("img.leaflet-tile")
                .evaluateAll("els => els.map(e => e.src)");
        Pattern p = Pattern.compile("/(\\d{1,2})/\\d+/\\d+\\.\\w+");
        int max = -1;
        for (String src : sources) {
            Matcher m = p.matcher(src);
            if (m.find()) {
                max = Math.max(max, Integer.parseInt(m.group(1)));
            }
        }
        return max;
    }

    @Test(groups = "bug", description = "UI-001: No error text flashes while the page reloads")
    public void noErrorFlashDuringReload() {
        new HomePage(page).open();
        page.reload(new Page.ReloadOptions().setWaitUntil(WaitUntilState.COMMIT));

        Pattern errorWords = Pattern.compile("error|failed|not found", Pattern.CASE_INSENSITIVE);
        List<String> seen = new ArrayList<>();
        long end = System.currentTimeMillis() + 3000;
        while (System.currentTimeMillis() < end && seen.isEmpty()) {
            try {
                String text = page.locator("body").innerText(new Locator.InnerTextOptions().setTimeout(500));
                if (errorWords.matcher(text).find()) {
                    seen.add(text.trim());
                }
            } catch (PlaywrightException ignored) {
                // page still loading: try again
            }
            page.waitForTimeout(50);
        }
        assertTrue(seen.isEmpty(),
                "UI-001 reproduced: error text visible during reload: " + (seen.isEmpty() ? "" : seen.get(0)));
    }
}