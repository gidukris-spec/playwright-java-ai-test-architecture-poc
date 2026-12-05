Feature: Demo transfer

  @REQ_001 @AC_01 @TC_001 @UI @Authenticated @smoke @regression
  Scenario: Submit a valid demo transfer
    Given the demo transfer page is open
    When I submit a transfer for "25.00" to "Demo Payee"
    Then a successful receipt with a reference is displayed
    And the API reports 1 accepted transfers

  @REQ_001 @AC_02 @TC_002 @UI @Authenticated @regression
  Scenario: Reject a zero amount without accepting a transfer
    Given the demo transfer page is open
    When I submit a transfer for "0.00" to "Demo Payee"
    Then the amount field is rejected by browser validation
    And the API reports 0 accepted transfers
