package com.example.poc.browser;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;

/** Reuses one Playwright runtime and browser process for the Cucumber test run. */
public final class BrowserSessionManager {
    private static Playwright playwright;
    private static Browser browser;

    private BrowserSessionManager() { }

    public static synchronized Playwright playwright() {
        if (playwright == null) {
            playwright = Playwright.create();
        }
        return playwright;
    }

    public static synchronized Browser browser() {
        if (browser == null) {
            String headlessValue = System.getenv("HEADLESS");
            boolean headless = headlessValue == null || Boolean.parseBoolean(headlessValue);
            browser = playwright().chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(headless));
        }
        return browser;
    }

    public static synchronized void close() {
        if (browser != null) {
            browser.close();
            browser = null;
        }
        if (playwright != null) {
            playwright.close();
            playwright = null;
        }
    }
}
