# Payment failures, which the real local shop cannot produce on demand.
# WireMock stands in for the payment check only. The rest of the shop is real.
@ui @regression @mock @preauth
Feature: Payment failures with a mocked payment service

  Scenario Outline: A failed payment is shown and no order is placed
    Given the payment service answers <status> "<message>"
    And I am logged in
    And I add "Combination Pliers" to the cart
    When I try to pay with cash on delivery
    Then the payment error says "<message>"
    And no order is placed
    And the payment service was called once

    Examples:
      | status | message             |
      | 402    | Card declined       |
      | 503    | Service unavailable |
