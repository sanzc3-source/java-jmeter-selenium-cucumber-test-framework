# UI journeys through the local practice shop, in a real browser.
# @preauth logs in through the API first, so only the login test uses the login screen.
@ui @regression
Feature: Shop UI main journeys

  @search
  Scenario: Search finds matching products
    Given I am on the shop home page
    When I search for "Pliers"
    Then every product in the results contains "Pliers"

  @cart
  Scenario: Add a product to the cart
    Given I am on the shop home page
    When I add "Combination Pliers" to the cart
    Then the cart badge shows 1
    And the cart lists "Combination Pliers"

  @checkout @e2e @preauth
  Scenario: Logged in customer buys a product from cart to confirmation
    Given I am logged in
    And I add "Combination Pliers" to the cart
    When I check out with cash on delivery
    Then I see an order confirmation with an invoice number

  @login
  Scenario: Customer logs in through the login screen
    Given I am on the login page
    When I log in as the demo customer
    Then I land on my account page

  @access @preauth
  Scenario: Customer is kept out of the admin dashboard
    Given I am logged in
    When I open the admin dashboard
    Then I am sent to the login page
