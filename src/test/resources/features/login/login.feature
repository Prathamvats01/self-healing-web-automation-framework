@login
Feature: SauceDemo Login
  As a SauceDemo user I want to authenticate so I can access the product catalogue

  Background:
    Given the user is on the SauceDemo login page

  @smoke @regression
  Scenario: Successful login with standard user
    When the user logs in with valid credentials
    Then the user should be redirected to the products page

  @smoke @regression
  Scenario Outline: Login with multiple valid user types
    When the user logs in with username "<username>" and password "<password>"
    Then the user should be redirected to the products page
    Examples:
      | username      | password     |
      | standard_user | secret_sauce |
      | problem_user  | secret_sauce |

  @regression @negative
  Scenario Outline: Login with invalid credentials shows error
    When the user attempts to login with username "<username>" and password "<password>"
    Then the login error message should contain "<error>"
    And the user remains on the login page
    Examples:
      | username      | password     | error                                  |
      | invalid_user  | secret_sauce | Username and password do not match     |
      | standard_user | wrong_pass   | Username and password do not match     |
      |               | secret_sauce | Username is required                   |
      | standard_user |              | Password is required                   |

  @regression @negative
  Scenario: Locked out user cannot login
    When the user attempts to login with username "locked_out_user" and password "secret_sauce"
    Then the login error message should contain "Sorry, this user has been locked out"
    And the user remains on the login page
