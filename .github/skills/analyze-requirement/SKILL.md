---
name: analyze-requirement
description: Turn a sanitized requirement into a traceable test-analysis draft, ambiguity list, and approval-ready test scope.
---

1. Read the supplied requirement file or sanitized issue export. Confirm its key, title, revision, and acceptance-criterion IDs.
2. Separate facts from assumptions. Do not infer limits, status transitions, account behavior, or security rules.
3. Create test-design/<REQ-ID>-analysis.md.
4. Include:
   - approval_status: NEEDS_HUMAN_APPROVAL
   - source/revision and scope
   - an AC-to-test coverage table
   - preconditions, synthetic data needs, and test-environment dependencies
   - positive, negative, boundary, and risk-based test candidates
   - open questions, blocked assertions, and risks
5. Do not create or edit automation code or Gherkin. Never change approval status. A human BA/test lead owns approval.
6. If the requirement contains real customer data or secrets, do not repeat them; ask for a sanitized input.
