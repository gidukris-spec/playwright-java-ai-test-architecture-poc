Feature: Synthetic OTP verification through GraphQL

  @REQ_002 @AC_OTP_01 @TC_OTP_001 @API @smoke @regression
  Scenario: Accept the documented synthetic OTP
    When I verify OTP "246810" for demo customer "DEMO-CUSTOMER-001" through GraphQL
    Then the GraphQL OTP result is valid
    And the GraphQL OTP message is "OTP verified for demo fixture"
    And WireMock records one OTP verification request

  @REQ_002 @AC_OTP_02 @TC_OTP_002 @API @regression
  Scenario: Reject an incorrect OTP
    When I verify OTP "000000" for demo customer "DEMO-CUSTOMER-001" through GraphQL
    Then the GraphQL OTP result is rejected
    And the GraphQL OTP message is "OTP rejected for demo fixture"
    And WireMock records one OTP verification request
