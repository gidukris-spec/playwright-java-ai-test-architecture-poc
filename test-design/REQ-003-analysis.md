# REQ-003 analysis — Local login and reusable fixture

**Approval status:** APPROVED_FOR_POC  
**Scope:** Fictional local test user and session only.

## Acceptance criteria

| ID | Expected result | Test approach |
|---|---|---|
| AC_LOGIN_01 | Synthetic demo user reaches the dashboard after login | Cucumber UI scenario with Playwright Java page object |
| AC_LOGIN_02 | Authenticated transfer cases sign in through a shared component | `@Authenticated` hook invokes `LoginFixture` before scenario steps |

## Constraints

- Use only `DemoTestUsers.validUser()` from test code.
- The `LoginFixture` runs inside the scenario's fresh BrowserContext and Page.
- Reuse the browser process for the suite; do not share cookies or context state between scenarios.
- Do not treat the local demo credentials or session cookie as production security.
