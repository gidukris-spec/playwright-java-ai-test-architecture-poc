---
name: triage-ci-failure
description: Diagnose a CI automation failure from sanitized logs and reports, with evidence and a minimal next action.
---

1. Read the workflow log, Cucumber result, and failure artifacts supplied.
2. Find the first causal error rather than summarizing only the final Maven failure.
3. Classify as application, automation, environment/dependency, or test-data issue.
4. Cite file, scenario, step, error, and artifact evidence when available.
5. Recommend the smallest safe diagnostic/fix. Preserve the test's intended assertion.
6. Do not add sleeps, blanket retries, broad skips, or weaken expected results.
7. Do not edit files unless the user explicitly asks after seeing the diagnosis.
8. Redact secrets and customer data from the response.
