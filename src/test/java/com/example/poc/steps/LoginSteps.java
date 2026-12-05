package com.example.poc.steps;

import com.example.poc.ScenarioWorld;
import com.example.poc.pages.LoginPage;
import com.example.poc.testdata.DemoTestUsers;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public final class LoginSteps {
    private final ScenarioWorld world;

    public LoginSteps(ScenarioWorld world) {
        this.world = world;
    }

    @Given("the demo login page is open")
    public void theDemoLoginPageIsOpen() {
        assertEquals("Demo login", world.page.title());
    }

    @When("I sign in with the synthetic demo user")
    public void iSignInWithTheSyntheticDemoUser() {
        new LoginPage(world.page).signIn(DemoTestUsers.validUser());
    }

    @Then("the demo dashboard is displayed")
    public void theDemoDashboardIsDisplayed() {
        var dashboardHeading = new LoginPage(world.page).dashboardHeading();
        dashboardHeading.waitFor();
        assertTrue(dashboardHeading.isVisible());
    }
}
