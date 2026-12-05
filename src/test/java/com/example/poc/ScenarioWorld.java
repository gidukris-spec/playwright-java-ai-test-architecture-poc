package com.example.poc;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.APIRequestContext;
import com.example.poc.api.OtpGraphqlClient;
import com.example.poc.fixtures.LoginFixture;

public class ScenarioWorld {
    public Playwright playwright;
    public Browser browser;
    public BrowserContext context;
    public Page page;
    public APIRequestContext apiRequest;
    public boolean ownsApiRequest;
    public DemoBankServer demoServer;
    public OtpMockService otpMockService;
    public String baseUrl;
    public String transferReference;
    public OtpGraphqlClient.OtpResult otpResult;
    public LoginFixture loginFixture;
}
