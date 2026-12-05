# REQ-001 analysis — local POC example

**Source:** requirements/REQ-001-demo-transfer.md  
**Revision:** POC 1  
**approval_status:** APPROVED_FOR_POC  
**Approval boundary:** This approval applies only to the fictional local demo described in REQ-001.

## Scope

Validate the local demo form's positive and zero-amount behavior. Do not treat this file as a real banking specification.

## Traceability

| Requirement | Acceptance criterion | Test case | Expected result | Status |
|---|---|---|---|---|
| REQ-001 | AC-01 | TC-001 | One accepted transfer; success status and reference displayed; API reference matches UI | Approved for POC |
| REQ-001 | AC-02 | TC-002 | Zero amount rejected; no success status; API accepted-transfer count remains zero | Approved for POC |

## Synthetic data

| Data ID | Beneficiary | Amount | Use |
|---|---|---:|---|
| DATA-001 | Demo Payee | 25.00 | AC-01 |
| DATA-002 | Demo Payee | 0.00 | AC-02 |

## Preconditions

- The local demo server is available.
- No external bank services are called.
- API state is reset before each scenario.

## Risks and constraints

- This is an in-memory demo. It does not prove persistence, authentication, authorization, settlement, or ledger correctness.
- No bank-specific transaction rule may be inferred from this POC.
