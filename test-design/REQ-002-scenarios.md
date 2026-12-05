# REQ-002 scenario set

| Test case | Requirement / acceptance | Scenario | Expected result | Tags |
|---|---|---|---|---|
| TC_OTP_001 | REQ-002 / AC_OTP_01 | Verify the documented synthetic OTP using the GraphQL mutation | `valid` is true; WireMock records one verification request | `@REQ_002 @AC_OTP_01 @TC_OTP_001 @API @smoke` |
| TC_OTP_002 | REQ-002 / AC_OTP_02 | Verify an incorrect synthetic OTP using the GraphQL mutation | `valid` is false; WireMock records one verification request | `@REQ_002 @AC_OTP_02 @TC_OTP_002 @API` |
