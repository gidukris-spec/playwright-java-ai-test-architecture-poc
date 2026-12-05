package com.example.poc.steps;

import com.example.poc.ScenarioWorld;
import com.example.poc.api.TransferApiClient;
import com.example.poc.pages.TransferPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class TransferSteps {
    private static final Pattern REFERENCE_PATTERN = Pattern.compile("Reference: (TRF-\\d+)");
    private final ScenarioWorld world;

    public TransferSteps(ScenarioWorld world) {
        this.world = world;
    }

    @Given("the demo transfer page is open")
    public void theDemoTransferPageIsOpen() {
        assertTrue(world.page.title().contains("Demo transfer"));
    }

    @When("I submit a transfer for {string} to {string}")
    public void iSubmitATransferForTo(String amount, String beneficiary) {
        new TransferPage(world.page).submitTransfer(beneficiary, amount);
    }

    @Then("a successful receipt with a reference is displayed")
    public void aSuccessfulReceiptWithAReferenceIsDisplayed() {
        String text = new TransferPage(world.page).statusText();
        assertTrue("Expected success text but got: " + text, text.contains("Transfer successful"));
        Matcher matcher = REFERENCE_PATTERN.matcher(text);
        assertTrue("Expected a transfer reference in: " + text, matcher.find());
        world.transferReference = matcher.group(1);
    }

    @Then("the API reports {int} accepted transfer(s)")
    public void theApiReportsAcceptedTransfers(int expectedCount) throws IOException {
        TransferApiClient api = new TransferApiClient(world.apiRequest, world.baseUrl);
        assertEquals(expectedCount, api.successfulTransferCount());
        if (expectedCount == 1) {
            assertNotNull(world.transferReference);
            assertEquals(world.transferReference, api.lastReference());
        } else {
            assertFalse(new TransferPage(world.page).statusText().contains("Transfer successful"));
            assertEquals(null, api.lastReference());
        }
    }

    @Then("the amount field is rejected by browser validation")
    public void theAmountFieldIsRejectedByBrowserValidation() {
        assertTrue("Expected the amount field to be invalid",
                new TransferPage(world.page).amountIsInvalid());
    }
}
