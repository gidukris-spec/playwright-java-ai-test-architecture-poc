# REQ-002 — Synthetic OTP verification POC

## Scope

This is a local, fictional test contract for demonstrating a mocked OTP dependency and a GraphQL API test. It does not describe any bank's production OTP policy.

## Demo contract

- The GraphQL mutation `verifyOtp` accepts a `customerId` and a `code`.
- WireMock returns `valid: true` only for customer `DEMO-CUSTOMER-001` with synthetic code `246810`.
- WireMock returns `valid: false` for other customer/code combinations.
- The GraphQL response includes the validity, a demo message, and the label `DEMO-CHANNEL`.
- Test data is synthetic and must not be replaced by real OTPs, customer identifiers, phone numbers, or credentials.

## Traceability

- `AC_OTP_01`: the documented synthetic OTP for the demo customer is accepted.
- `AC_OTP_02`: an incorrect OTP is rejected.
