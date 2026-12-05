---
name: review-test-change
description: Review automation changes for traceability, correctness, stability, isolation, and sensitive-data exposure.
---

Review the diff against the approved requirement and test design. Do not edit files.

Return:
- Blockers
- Major findings
- Minor findings
- Traceability gaps
- Security/data-handling findings
- CI/reporting findings
- Recommendation: ready for human approval / changes required

Check that the feature's REQ/AC/TC tags match the approved design, expected results are observable, data is synthetic, scenarios are isolated, and the implementation does not mask failures. Never approve a business rule or claim the code has passed tests without execution evidence.
