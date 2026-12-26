package com.example.poc.hooks;

import com.example.poc.DemoBankServer;
import com.example.poc.OtpMockService;
import com.example.poc.ScenarioWorld;
import com.example.poc.browser.BrowserSessionManager;
import com.example.poc.api.TransferApiClient;
import com.example.poc.fixtures.LoginFixture;
import com.example.poc.testdata.DemoTestUsers;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

import java.io.IOException;

public class BrowserHooks {
        private final ScenarioWorld world;

    public BrowserHooks(ScenarioWorld world) {
        this.world = world;
    }
    @Before
    public void startScenarioServices(Scenario scenario) throws IOException {
        world.otpMockService = new OtpMockService();
        world.otpMockService.start();
        String configuredBaseUrl = System.getenv("APP_BASE_URL");
        boolean uiScenario = scenario.getSourceTagNames().contains("@UI");
        if (!uiScenario || configuredBaseUrl == null || configuredBaseUrl.isBlank()) {
            world.demoServer = new DemoBankServer(world.otpMockService.baseUrl());
            world.demoServer.start(0);
            world.baseUrl = world.demoServer.baseUrl() + "/";
        } else {
            world.baseUrl = configuredBaseUrl.endsWith("/")
                    ? configuredBaseUrl
                    : configuredBaseUrl + "/";
        }

        world.playwright = BrowserSessionManager.playwright();
        if (uiScenario) {
            world.browser = BrowserSessionManager.browser();
            world.context = world.browser.newContext();
            world.page = world.context.newPage();
            world.page.setDefaultTimeout(5_000);
            world.page.navigate(world.baseUrl);
            world.apiRequest = world.context.request();
            new TransferApiClient(world.apiRequest, world.baseUrl).resetState();
            if (scenario.getSourceTagNames().contains("@Authenticated")) {
                world.loginFixture = new LoginFixture(world.page, world.baseUrl);
                world.loginFixture.signInAndOpenTransfer(DemoTestUsers.validUser());
            }
        } else {
            world.apiRequest = world.playwright.request().newContext();
            world.ownsApiRequest = true;
        }

    }

    @After
    public void closeScenarioResources(Scenario scenario) {
        try {
            if (scenario.isFailed() && world.page != null) {
                scenario.attach(world.page.screenshot(), "image/png", "failure-screenshot");
            }
        } finally {
            if (world.context != null) {
                world.context.close();
            }
            if (world.ownsApiRequest && world.apiRequest != null) {
                world.apiRequest.dispose();
            }
            if (world.demoServer != null) {
                world.demoServer.stop();
            }
            if (world.otpMockService != null) {
                world.otpMockService.stop();
            }
        }
    }

    @AfterAll
    public static void closeSharedBrowserAfterRun() {
        BrowserSessionManager.close();
    }
}
