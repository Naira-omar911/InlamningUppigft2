Feature:Register a member account at Basketball England.
As a new user
I want to register an account on Basketball England
So that I can access member services and information
  Scenario Outline: Successful user registration across browsers
Given I open the registration page in "<browser>"
When I fill in valid registration details with last name "Omar"
And I set password "nora@2026" and confirm password "nora@2026"
And I accept terms and conditions
And I submit the registration form
Then the user account should be created successfully
Examples:
| browser |
| chrome  |
| firefox   |
    Scenario Outline:Registration fails when passwords do not match
      Given I open the registration page in "<browser>"
      When I fill in valid registration details with last name "Omar"
      And I set password "nora@2026" and confirm password "Adel@2026"
      And I accept terms and conditions
      And I submit the registration form
      Then an error message for mismatched passwords should be displayed
      Examples:
        | browser |
        | chrome  |
        | firefox  |
    Scenario Outline: Registration fails when last name is missing
    Given I open the registration page in "<browser>"
    When I Leave the last name empty ""
    And I set password "nora@2026" and confirm password "nora@2026"
    And I accept terms and conditions
    And I submit the registration form
    Then an error message for missing last name should be displayed

    Examples:
      | browser |
      | chrome  |
      | firefox   |
   Scenario Outline: Registration fails when terms and conditions are not accepted
    Given I open the registration page in "<browser>"
    When I fill in valid registration details with last name "Omar"
    And I set password "nora@2026" and confirm password "nora@2026"
    And I do not accept terms and conditions
    And I submit the registration form
    Then an error message for terms and conditions should be displayed

    Examples:
      | browser |
      | chrome  |
      | firefox   |
