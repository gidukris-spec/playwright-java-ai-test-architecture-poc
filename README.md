# Playwright Java + AI QA POC

A small team POC showing the path from requirement intake to reviewed Cucumber scenarios, Playwright Java implementation, local execution, and GitHub Actions. It includes a transfer UI test plus OTP API tests using a GraphQL endpoint backed by a per-scenario WireMock service. See architecture.mmd for the workflow diagram.

```mermaid
flowchart TB
    R["Approved requirements"] --> AI["Copilot agents and skills"]
    AI --> H{"Human approves test design"}
    H --> C["Cucumber and Playwright Java"]
    C --> F["LoginFixture for authenticated scenarios"]
    F --> B["One browser, isolated context and page per UI scenario"]
    B --> APP["Local demo app"]
    C --> G["GraphQL OTP API"]
    G --> W["WireMock OTP service"]
    C --> CI["GitHub Actions and reports"]
```

The transfer app and its rules are fictional demo behavior only. They use local in-memory state and synthetic values. They do not represent OCBC, Maybank, or any real bank.

## Open and run in VS Code

### Requirements

- JDK 17 or newer
- Maven 3.9 or newer
- VS Code with GitHub Copilot Chat enabled
- Node.js only if you want optional Playwright MCP browser exploration

Open this folder in VS Code. Shared Copilot instructions, custom agents, and skills live under .github.

For clone, team workflow, API test commands, and contribution steps, see [CONTRIBUTING.md](CONTRIBUTING.md).

### Install Chromium and run the POC

In the VS Code terminal:

    mvn -B -Dexec.classpathScope=test exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"
    mvn -B test

Cucumber hooks start the local demo app and WireMock OTP service on free ports. Chromium launches once for the Cucumber run and is reused. Each UI scenario gets a fresh isolated `BrowserContext` and `Page`, then closes that context; API-only OTP scenarios do not launch Chromium. Transfer scenarios tagged `@Authenticated` use the reusable `LoginFixture` to sign in before opening the protected transfer page. OTP scenarios use a standalone Playwright API context and call the GraphQL `verifyOtp` mutation.

VS Code tasks are included. Open Terminal → Run Task and choose:

- POC: Install Playwright Chromium
- POC: Run login fixture check
- POC: Run OTP GraphQL checks
- POC: Run smoke
- POC: Run all

Reports are written to target/cucumber-report.html and target/cucumber-report.json. Parallel execution is not enabled by default. Each scenario gets an isolated in-memory app, WireMock OTP service, and API context; UI scenarios also get a browser context. If `APP_BASE_URL` points UI tests at a shared application, isolate mutable data or serialize tests that can affect one another. OTP GraphQL scenarios always use the local POC app and WireMock service.

## Use the AI workflow

Select the matching agent from Copilot Chat's agent dropdown, or invoke the skill by typing a slash and selecting its name.

1. **Analyze requirement:** Select Requirement Analyst and use analyze-requirement on requirements/REQ-001-demo-transfer.md. It writes a draft analysis and lists open questions. It must not invent rules or edit Java.
2. **Approve design:** A BA or test lead reviews the analysis and changes approval_status to APPROVED only after confirming the rules. The included analysis uses APPROVED_FOR_POC so the sample can run immediately.
3. **Generate scenarios:** Select Scenario Generator and use generate-scenarios on the approved analysis. It creates traceable cases and Gherkin.
4. **Generate code:** Select Playwright Java Implementer and use implement-approved-tests. It implements only approved case IDs, then runs the targeted Maven test when available.
5. **Review:** Select QA Reviewer and use review-test-change. It checks traceability, assertions, isolation, security, and scope without editing files.
6. **Run CI:** Open a pull request. GitHub Actions runs @smoke on pushes and pull requests; scheduled runs use @regression.
7. **Investigate failures:** Select CI Failure Triage and use triage-ci-failure with the failed job log and report. It returns evidence and a proposed fix, and must not weaken assertions to make CI pass.

Copilot performs most repetitive drafting and code generation. A human approves the requirement interpretation and reviews/merges the code.

## Optional: inspect the demo app through Playwright MCP

The repo-root .mcp.json registers Microsoft's Playwright MCP for Copilot. Start the standalone app in a terminal:

    mvn -Dexec.classpathScope=test exec:java -Dexec.mainClass=com.example.poc.DemoBankServer

Then ask Copilot Agent to inspect http://127.0.0.1:8080. Stop the process with Ctrl+C.

To run Java tests against that standalone server, set APP_BASE_URL=http://127.0.0.1:8080. Normally leave it unset; the test hooks start an isolated in-process server.

Playwright MCP is only for Copilot-assisted browser exploration. It does not execute or replace the Playwright Java suite. Review tool permissions before connecting it to any real system.

## OTP mock and GraphQL API sample

The `@API` scenarios in `src/test/resources/features/otp-graphql.feature` call `POST /graphql` with a `verifyOtp` mutation using Playwright `APIRequestContext`. The local GraphQL resolver forwards the input to WireMock at `/otp/verify`. The WireMock service accepts only `246810` for the synthetic customer `DEMO-CUSTOMER-001`; it rejects other inputs. Each API scenario starts a fresh local app and WireMock service, so the valid and invalid tests do not share OTP state.

Run only the OTP API scenarios with:

    mvn -B test -Dcucumber.filter.tags="@REQ_002"

The sample code and expected behavior are documented in `requirements/REQ-002-demo-otp.md`. This is a mock-only demonstration; it does not contact an SMS provider or a bank service.

For manual API checks, start the standalone app and use the printed WireMock URL or the GraphQL endpoint. Step-by-step PowerShell examples are in [CONTRIBUTING.md](CONTRIBUTING.md#test-the-otp-api).

## Reusable login fixture

The synthetic login scenario is in `src/test/resources/features/login.feature`. `LoginFixture` lives in `src/test/java/com/example/poc/fixtures/` and is invoked by the Cucumber setup hook for scenarios tagged `@Authenticated`; the transfer scenarios demonstrate reuse. The page object is `LoginPage`, and the fictional test user is held in `DemoTestUsers`.

Run the direct login scenario with **Terminal → Run Task → POC: Run login fixture check**. For any new authenticated scenario, add `@UI @Authenticated`; the hook signs in using that scenario's existing Page and navigates to the protected transfer page. The suite reuses one browser process, while each scenario gets its own context and cookies. Parallel Cucumber execution is not enabled because this POC uses one shared Playwright runtime/browser.

## Put the POC in GitHub and share it

1. Create an empty GitHub repository, for example `playwright-java-ai-qa-poc`. Leave “Add a README” unchecked because this folder already has one.
2. Open the extracted POC folder as the VS Code workspace and open Terminal at its root.
3. Review the files before publishing. This POC uses synthetic demo credentials only; replace them with no real credentials or client data. Choose a private repository first if you want to review access before making it public.
4. Run:

       git init -b main
       git add .
       git status --short
       git commit -m "Add Playwright Java QA architecture POC"
       git remote add origin https://github.com/<your-user>/playwright-java-ai-qa-poc.git
       git push -u origin main

5. Copy the repository URL from GitHub. The README and `architecture.mmd` describe the architecture; paste the repository link into your LinkedIn post. Make the repository public only if you are permitted to publish the sample.

## Team workflow in VS Code

Run Chat: Open Customizations from the Command Palette and confirm workspace agents and skills are discovered. The shared files are:

- .github/copilot-instructions.md
- .github/agents/*.agent.md
- .github/skills/*/SKILL.md

Commit these with the framework so the team gets the same instructions and workflows. Do not commit real credentials, customer data, browser state, or production screenshots.

## Preflight scan and accidental-data response

Before giving local files to Copilot or ChatGPT, run `python3 scripts/data_guard.py .` (Windows: `py -3 scripts/data_guard.py .`) or choose **POC: Scan files before using AI** from Terminal → Run Task. A `BLOCKED` result shows only file, line, and finding category; it hides the matched value and exits with a non-zero code. The same scan runs in CI. The scanner looks for common patterns such as email addresses, credential assignments, bearer tokens, OTPs, phone/account identifiers, government IDs, dates of birth, and payment-card numbers.

This is a local heuristic, not a complete DLP control. It cannot identify every client record, intercept text pasted directly into Copilot/ChatGPT, or guarantee that a clean scan is safe. GitHub Copilot content exclusion can limit access to selected files, but GitHub documents that it is not a filesystem security boundary; verify its coverage for your exact Copilot surface ([GitHub documentation](https://docs.github.com/en/copilot/concepts/security-governance-and-network-settings/content-exclusion)). If client data may already have been submitted, stop further AI use with that material, do not repeat the values in another prompt or report, and notify your organization’s security/privacy incident contact immediately. Include the AI product/workspace, time, and data category through the approved secure channel. Security/privacy owners should direct containment, provider deletion requests, credential rotation where relevant, and any required follow-up. NIST's incident-response guidance frames handling as detect, respond, and recover ([NIST SP 800-61 Rev. 3](https://csrc.nist.gov/pubs/sp/800/61/r3/final)).

## Adapt this POC

Replace the fictional requirement and local demo app with approved requirements and a non-production application. Keep the traceability tags, isolated scenario lifecycle, API checks, and reporting. Configure secrets through your CI secret store. Do not use actual customer data or production credentials in Copilot prompts, skills, test data, or artifacts.
