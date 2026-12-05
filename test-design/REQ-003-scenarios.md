# REQ-003 scenario set

| Test case | Requirement / acceptance | Scenario | Expected result | Tags |
|---|---|---|---|---|
| TC_LOGIN_001 | REQ-003 / AC_LOGIN_01 | Sign in with the synthetic demo user | Demo dashboard is displayed | `@REQ_003 @AC_LOGIN_01 @TC_LOGIN_001 @UI @smoke` |
| Existing transfer cases | REQ-003 / AC_LOGIN_02 | Run transfer scenarios with `@Authenticated` | The shared `LoginFixture` authenticates and opens the protected transfer page before steps run | `@Authenticated` |
