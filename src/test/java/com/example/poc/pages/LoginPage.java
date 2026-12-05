package com.example.poc.pages;

import com.example.poc.testdata.DemoTestUser;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public final class LoginPage {
    private final Page page;
    private final Locator username;
    private final Locator passwordInput;
    private final Locator status;

    public LoginPage(Page page) {
        this.page = page;
        this.username = page.getByLabel("Username");
        this.passwordInput = page.getByLabel("Password");
        this.status = page.getByRole(AriaRole.STATUS);
    }

    public void open(String baseUrl) {
        page.navigate(baseUrl);
    }

    public void signIn(DemoTestUser user) {
        username.fill(user.username());
        passwordInput.fill(user.password());
        page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Sign in")).click();
    }

    public String statusText() {
        return status.textContent().trim();
    }

    public Locator dashboardHeading() {
        return page.getByRole(AriaRole.HEADING,
                new Page.GetByRoleOptions().setName("Demo dashboard"));
    }
}
