Feature: Demo login

  @REQ_003 @AC_LOGIN_01 @TC_LOGIN_001 @UI @smoke
  Scenario: Sign in with the synthetic demo user
    Given the demo login page is open
    When I sign in with the synthetic demo user
    Then the demo dashboard is displayed
