package com.example.poc.steps;

import com.example.poc.OtpMockService;
import com.example.poc.ScenarioWorld;
import com.example.poc.api.OtpGraphqlClient;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class OtpSteps {
    private final ScenarioWorld world;

    public OtpSteps(ScenarioWorld world) {
        this.world = world;
    }

    @When("I verify OTP {string} for demo customer {string} through GraphQL")
    public void iVerifyOtpThroughGraphql(String code, String customerId) throws IOException {
        world.otpResult = new OtpGraphqlClient(world.apiRequest, world.baseUrl)
                .verifyOtp(customerId, code);
    }

    @Then("the GraphQL OTP result is valid")
    public void theGraphqlOtpResultIsValid() {
        assertNotNull(world.otpResult);
        assertTrue(world.otpResult.message(), world.otpResult.valid());
        assertEquals("DEMO-CHANNEL", world.otpResult.destinationLabel());
    }

    @Then("the GraphQL OTP result is rejected")
    public void theGraphqlOtpResultIsRejected() {
        assertNotNull(world.otpResult);
        assertFalse(world.otpResult.message(), world.otpResult.valid());
        assertEquals("DEMO-CHANNEL", world.otpResult.destinationLabel());
    }

    @Then("WireMock records one OTP verification request")
    public void wiremockRecordsOneOtpVerificationRequest() {
        assertEquals(1, world.otpMockService.verificationRequestCount());
    }

    @Then("the GraphQL OTP message is {string}")
    public void theGraphqlOtpMessageIs(String expectedMessage) {
        assertNotNull(world.otpResult);
        assertEquals(expectedMessage, world.otpResult.message());
    }
}
