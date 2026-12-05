# REQ-001 — Fictional local transfer demo

**Scope:** Local POC only. These rules are synthetic and do not represent any bank's product behavior.

## AC-01 — Successful demo transfer

Given a non-empty demo beneficiary and an amount of at least 0.01, when the user submits the form, the local demo API accepts one transfer. The page displays a successful status and the transfer reference. The API state reports one accepted transfer and the same reference.

## AC-02 — Reject a zero amount

Given the demo transfer form, when the user enters 0.00, the page must reject the amount and must not display a successful transfer. The API must report zero accepted transfers.

## Test data

Use only:
- Beneficiary alias: Demo Payee
- Valid amount: 25.00
- Invalid amount: 0.00

No production credentials, real OTPs, account numbers, real customer data, or real payment rails are part of this transfer demo.

## Out of scope

Actual banking rules, limits, account balances, beneficiary validation, transaction settlement, authentication, approvals, and regulatory requirements.
