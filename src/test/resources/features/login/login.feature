@login
Feature: Login to CRM Application
  As a user of the CRM application
  I want to log in with valid credentials
  So that I can access my dashboard

  Background:
    Given I am on the login page

  @smoke @regression
  Scenario: Successful login with valid credentials
    When I login with valid admin credentials
    Then I should be redirected to the dashboard
    And the page title should contain "Dashboard"

  @regression
  Scenario Outline: Login is rejected for invalid credentials - <case>
    When I login with email "<email>" and password "<password>"
    Then I should see a login error message

    Examples:
      | case                         | email                 | password      |
      | unregistered email           | wronguser@example.com | 123456        |
      | wrong password               | admin@example.com     | wrongpassword |
      | unregistered email and pass  | wronguser@example.com | wrongpassword |

  @regression
  Scenario Outline: Login is blocked when required fields are empty - <case>
    When I login with email "<email>" and password "<password>"
    Then I should stay on the login page

    Examples:
      | case           | email             | password |
      | empty email    |                   | 123456   |
      | empty password | admin@example.com |          |
      | both empty     |                   |          |
