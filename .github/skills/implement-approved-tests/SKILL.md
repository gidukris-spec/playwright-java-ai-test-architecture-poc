---
name: implement-approved-tests
description: Implement approved Cucumber scenarios with Playwright Java using the existing framework conventions.
---

1. Read the approved analysis, scenario table, feature, and current framework before editing.
2. Confirm approval status and exact TC IDs. If approval or expected results are missing, stop and report the blocker.
3. Implement the smallest vertical slice using existing hooks, scenario-scoped state, page objects, workflows, API helpers, and test-data conventions.
4. Keep Gherkin business-readable, step definitions thin, and assertions tied to the approved expected results.
5. Use stable accessible locators, Playwright auto-waiting, isolated BrowserContext/Page per UI scenario, isolated APIRequestContext per API scenario, and synthetic test data.
6. Never introduce fixed sleeps, arbitrary banking rules, production URLs, credentials, real OTPs, or client data. For this POC, use only synthetic OTP values documented in its requirement.
7. Run the targeted Maven test if the environment has Maven and browser dependencies. Report the command/result and any environmental limitation accurately.
