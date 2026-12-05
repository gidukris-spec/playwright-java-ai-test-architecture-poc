---
name: generate-scenarios
description: Convert an approved test analysis into traceable test cases and Cucumber feature scenarios.
---

1. Read test-design/<REQ-ID>-analysis.md and its source requirement.
2. Continue only if the analysis has approval_status: APPROVED or APPROVED_FOR_POC. Otherwise report the missing approval and stop.
3. For every scenario, include TC ID, REQ ID, AC ID, preconditions, synthetic data ID, steps, expected result, risk, and automation suitability.
4. Cover positive, negative, boundary, and relevant risk-based paths only when supported by the approved requirement.
5. Preserve unresolved rules as questions; mark affected assertions blocked.
6. Write test-design/<REQ-ID>-scenarios.md and a .feature file in src/test/resources/features.
7. Tag each scenario with requirement, AC, TC, and suite tags. Do not modify Java.
