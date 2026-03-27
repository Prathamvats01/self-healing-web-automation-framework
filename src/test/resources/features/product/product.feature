@products
Feature: SauceDemo Product Catalogue
  As a logged-in user I want to browse and sort products

  Background:
    Given the user is logged in and on the products page

  @smoke @regression
  Scenario: Products page displays all 6 products
    Then the products page should display 6 products

  @regression
  Scenario: Sort products alphabetically A to Z
    When the user sorts products by "Name (A to Z)"
    Then the products should be sorted by name ascending

  @regression
  Scenario: Sort products by price low to high
    When the user sorts products by "Price (low to high)"
    Then the products should be sorted by price low to high

  @smoke @regression
  Scenario: Add single product to cart
    When the user adds "Sauce Labs Backpack" to the cart
    Then the cart badge should show 1 items

  @regression
  Scenario: Add multiple products to cart
    When the user adds the following products to the cart
      | Sauce Labs Backpack    |
      | Sauce Labs Bike Light  |
      | Sauce Labs Bolt T-Shirt|
    Then the cart badge should show 3 items

  @smoke @regression
  Scenario: View cart after adding product
    When the user adds "Sauce Labs Fleece Jacket" to the cart
    And the user opens the shopping cart
    Then the cart should contain 1 items
    And the cart should contain "Sauce Labs Fleece Jacket"
