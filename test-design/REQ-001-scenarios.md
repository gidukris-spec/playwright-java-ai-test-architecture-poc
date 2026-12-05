# REQ-001 scenarios — local POC example

**approval_status:** APPROVED_FOR_POC  
**Source:** test-design/REQ-001-analysis.md

| TC ID | Requirement / AC | Data | Scenario | Expected result | Risk |
|---|---|---|---|---|---|
| TC-001 | REQ-001 / AC-01 | DATA-001 | Submit a valid demo transfer | Success is shown; a reference is visible; API count is 1 and its reference matches | High within this demo |
| TC-002 | REQ-001 / AC-02 | DATA-002 | Submit zero amount | Amount is rejected; success is not shown; API count remains 0 | High within this demo |

No unsupported banking assertions are included.
