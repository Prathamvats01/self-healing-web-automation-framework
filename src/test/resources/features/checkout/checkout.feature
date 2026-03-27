@checkout
Feature: SauceDemo End-to-End Checkout
  As a logged-in user with items in my cart I want to complete the checkout process

  Background:
    Given the user is logged in and on the products page

  @smoke @regression
  Scenario: Complete end-to-end purchase flow
    When the user adds "Sauce Labs Backpack" to the cart
    And the user opens the shopping cart
    Then the cart should contain 1 items
    When the user proceeds to checkout
    Then the checkout step 1 page should be displayed
    When the user fills in checkout info with first name "John" last name "Doe" postal code "12345"
    Then the checkout overview page should be displayed
    When the user completes the order
    Then the order confirmation page should be displayed

  @regression
  Scenario: Checkout with multiple items
    When the user adds the following products to the cart
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    And the user opens the shopping cart
    Then the cart should contain 2 items
    When the user proceeds to checkout
    And the user fills in checkout info with first name "Jane" last name "Smith" postal code "SW1A1AA"
    Then the checkout overview page should be displayed
    When the user completes the order
    Then the order confirmation page should be displayed

  @regression @negative
  Scenario: Checkout without first name shows error
    When the user adds "Sauce Labs Backpack" to the cart
    And the user opens the shopping cart
    When the user proceeds to checkout
    Then the checkout step 1 page should be displayed
    When the user fills in checkout info with first name "" last name "Doe" postal code "12345"
    Then the checkout error should contain "First Name is required"

  @regression @negative
  Scenario: Checkout without postal code shows error
    When the user adds "Sauce Labs Backpack" to the cart
    And the user opens the shopping cart
    When the user proceeds to checkout
    When the user fills in checkout info with first name "John" last name "Doe" postal code ""
    Then the checkout error should contain "Postal Code is required"
