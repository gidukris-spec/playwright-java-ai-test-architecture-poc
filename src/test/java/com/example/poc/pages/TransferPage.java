package com.example.poc.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class TransferPage {
    private final Page page;
    private final Locator beneficiary;
    private final Locator amount;
    private final Locator status;

    public TransferPage(Page page) {
        this.page = page;
        this.beneficiary = page.getByLabel("Beneficiary");
        this.amount = page.getByLabel("Amount");
        this.status = page.getByRole(AriaRole.STATUS);
    }

    public void submitTransfer(String beneficiaryName, String amountValue) {
        beneficiary.fill(beneficiaryName);
        amount.fill(amountValue);
        boolean formIsValid = (Boolean) amount.evaluate("input => input.validity.valid");
        page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Submit transfer")).click();
        if (formIsValid) {
            page.waitForFunction("() => document.querySelector('#status').textContent.length > 0");
        }
    }

    public String statusText() {
        return status.textContent().trim();
    }

    public boolean amountIsInvalid() {
        return (Boolean) amount.evaluate("input => !input.validity.valid");
    }
}
