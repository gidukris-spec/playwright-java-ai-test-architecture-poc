# Team quick-start and contribution guide

## Requirements

- JDK 17 or newer
- Maven 3.9 or newer
- VS Code
- GitHub Copilot Chat only if you want to use the shared AI agents; tests run without Copilot
- Node.js only for optional Playwright MCP exploration

## Get the project

Clone the repository and open its root folder in VS Code:

```bash
git clone https://github.com/<owner>/playwright-java-ai-qa-poc.git
cd playwright-java-ai-qa-poc
```

Install Chromium for UI scenarios and run the suite:

```bash
mvn -B -Dexec.classpathScope=test exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"
mvn -B test
```

You can also use **Terminal → Run Task** in VS Code. Available tasks include the local data scan, login fixture check, OTP GraphQL checks, smoke suite, and full suite.

## Add a test from a requirement

1. Put sanitized requirements in `requirements/` and scan before giving them to an AI tool: `python3 scripts/data_guard.py requirements` (Windows: `py -3 scripts/data_guard.py requirements`). If it prints `BLOCKED`, do not submit those files.
2. Ask the Requirement Analyst to draft traceability, acceptance criteria, and open questions. A human reviews and approves the test design.
3. Ask Scenario Generator for cases and Gherkin using the approved criteria.
4. Ask Playwright Java Implementer to implement approved case IDs. The QA Reviewer checks the result.
5. Add tags such as `@REQ_003 @TC_LOGIN_001 @UI` to keep tests traceable. For a scenario requiring login, add `@Authenticated`; the existing fixture signs in using the scenario's current Page.
6. Run the narrowest VS Code task or Maven tag filter. Review the HTML/JSON report and CI result before opening a pull request.

## Browser and test isolation

The Cucumber run reuses one Playwright runtime and Chromium process. Each UI scenario gets a new `BrowserContext` and `Page`, and its context is closed after the scenario. This keeps cookies and login sessions isolated. Parallel Cucumber execution is intentionally disabled because a single Playwright runtime is shared.

## Test the OTP API

Automated test: run **POC: Run OTP GraphQL checks** or:

```bash
mvn -B test -Dcucumber.filter.tags="@REQ_002"
```

For manual checks, start the standalone local app in one VS Code terminal:

```bash
mvn -Dexec.classpathScope=test exec:java -Dexec.mainClass=com.example.poc.DemoBankServer
```

The terminal prints the GraphQL app URL (`http://127.0.0.1:8080`) and the dynamic WireMock base URL. In a second PowerShell terminal, paste the printed WireMock URL in place of `<WIREMOCK_URL>` and call the mock directly:

```powershell
$otpMockUrl = '<WIREMOCK_URL>'
$body = @{ customerId = 'DEMO-CUSTOMER-001'; code = '246810' } | ConvertTo-Json
Invoke-RestMethod -Uri "$otpMockUrl/otp/verify" -Method Post -ContentType 'application/json' -Body $body
```

Expected result: `valid` is `true`. Change the code to `000000`; the mock should return `valid` as `false`.

To verify the full GraphQL-to-WireMock flow, use:

```powershell
$body = @{
  query = 'mutation VerifyOtp($input: OtpVerificationInput!) { verifyOtp(input: $input) { valid message destinationLabel } }'
  variables = @{ input = @{ customerId = 'DEMO-CUSTOMER-001'; code = '246810' } }
} | ConvertTo-Json -Depth 6
Invoke-RestMethod -Uri 'http://127.0.0.1:8080/graphql' -Method Post -ContentType 'application/json' -Body $body
```

Expected result: `data.verifyOtp.valid` is `true`; replacing `246810` with `000000` should return `false`. Stop the standalone app with Ctrl+C.

## Safety and pull requests

- Use only synthetic data. The demo credentials and OTP are fictional and local to this POC.
- Never commit client records, production credentials, OTPs, screenshots, `.env` files, or browser state.
- Run `python3 scripts/data_guard.py .` before sharing files with AI or committing changes. It is a heuristic scanner; it cannot inspect text pasted directly into an AI chat.
- Create a branch, commit the implementation and tests, then open a pull request. CI runs smoke scenarios for pull requests and regression scenarios on schedule.
