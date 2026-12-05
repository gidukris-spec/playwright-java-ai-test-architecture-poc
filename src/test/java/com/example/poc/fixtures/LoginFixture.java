package com.example.poc.fixtures;

import com.example.poc.pages.LoginPage;
import com.example.poc.testdata.DemoTestUser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/** Reusable scenario setup for tests that need an authenticated demo session. */
public final class LoginFixture {
    private final Page page;
    private final String baseUrl;
    private final LoginPage loginPage;

    public LoginFixture(Page page, String baseUrl) {
        this.page = page;
        this.baseUrl = baseUrl;
        this.loginPage = new LoginPage(page);
    }

    public void signInAs(DemoTestUser user) {
        loginPage.open(baseUrl);
        loginPage.signIn(user);
        loginPage.dashboardHeading().waitFor();
    }

    public void openTransferPage() {
        page.getByRole(AriaRole.LINK,
                new Page.GetByRoleOptions().setName("Open transfer demo")).click();
        page.getByRole(AriaRole.HEADING,
                new Page.GetByRoleOptions().setName("Demo transfer")).waitFor();
    }

    public void signInAndOpenTransfer(DemoTestUser user) {
        signInAs(user);
        openTransferPage();
    }
}
