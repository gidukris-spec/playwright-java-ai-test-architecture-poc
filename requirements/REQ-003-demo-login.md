# REQ-003 — Fictional local demo login

## Scope

This is a test-only login for the local POC. It is not a real authentication implementation and must not use real users or credentials.

## Acceptance criteria

- `AC_LOGIN_01`: the documented synthetic test user can sign in and reach the demo dashboard.
- `AC_LOGIN_02`: transfer scenarios tagged `@Authenticated` use the reusable `LoginFixture` to sign in before opening the protected transfer page.
- The local server issues a synthetic session cookie; `/dashboard` and `/transfer` redirect to the login page when no valid demo session is present.
