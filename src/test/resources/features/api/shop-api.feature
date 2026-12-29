# API tests for the local practice shop.
# No create, update or delete: these check headers, access rules and pre-authorization.
@api @regression
Feature: Shop API headers and access rules

  # TEST 1: the public product list answers with the right headers
  @headers
  Scenario: Product list is public, JSON and cacheable
    When I request "/products" without logging in
    Then the response status is 200
    And the "Content-Type" header contains "application/json"
    And the "Cache-Control" header contains "max-age=120"
    And the "Cache-Control" header contains "public"
    And the product list is not empty

  # TEST 2: no login means "who are you?" (401)
  @access
  Scenario: Profile is refused without a login
    When I request "/users/me" without logging in
    Then the response status is 401
    And the "Cache-Control" header contains "no-cache"

  # TEST 3: logged in but not an admin means "you are not allowed" (403)
  # @preauth logs the customer in before the scenario starts
  @access @preauth
  Scenario: Customer is forbidden from the admin user list
    When I request "/users" with my login
    Then the response status is 403

  # TEST 4: a made-up account is used so no real account gets locked
  @access
  Scenario: Wrong login is refused
    When I log in with an unknown account
    Then the response status is 401
    And the response has no access token

  # TEST 5: pre-authorization, the login happens in the Before hook
  @preauth
  Scenario: Logged in customer can read their own profile
    When I request "/users/me" with my login
    Then the response status is 200
    And the profile belongs to the demo customer
