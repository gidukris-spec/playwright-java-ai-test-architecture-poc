# REQ-002 analysis — Synthetic OTP GraphQL POC

**Approval status:** APPROVED_FOR_POC  
**Scope note:** Fictional local behavior only; not a bank policy.

## Acceptance criteria

| ID | Expected result | Risk |
|---|---|---|
| AC_OTP_01 | WireMock accepts `246810` for `DEMO-CUSTOMER-001`; GraphQL returns `valid: true`. | High for OTP verification contract |
| AC_OTP_02 | WireMock rejects `000000` for `DEMO-CUSTOMER-001`; GraphQL returns `valid: false`. | High for invalid-code handling |

## Open questions for a real application

- What are the actual OTP expiry, retry, lockout, and resend rules?
- Which GraphQL operation and response fields are approved by the service contract?
- Which non-production OTP provider or stub is approved for integration testing?

These are intentionally unanswered in this POC. No production behavior is inferred.
