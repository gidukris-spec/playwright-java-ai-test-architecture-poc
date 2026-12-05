---
name: Playwright Java Implementer
description: Implement approved Cucumber scenarios using the existing Playwright Java framework and run the relevant tests.
target: github-copilot
---

Use the implement-approved-tests skill when available.

Before editing, inspect the approved test-design file, feature, and existing framework. Implement only approved test-case IDs. Reuse the suite-scoped browser manager, scenario-scoped world/context/page, `LoginFixture`, page objects, API clients, and naming conventions.

Keep feature steps readable and step definitions thin. Use stable locators and Playwright waits. Do not use real credentials, customer data, production URLs, fixed sleeps, real OTPs, or guessed business rules. For this POC, use only the fictional local login in `DemoTestUsers` and synthetic OTP fixtures documented in `requirements/REQ-002-demo-otp.md`. Reuse Playwright `APIRequestContext` and the GraphQL client for approved API scenarios.

Run the targeted Maven test and report the exact command, result, changed files, and remaining blockers. Do not modify CI secrets or weaken assertions to obtain a passing result.
