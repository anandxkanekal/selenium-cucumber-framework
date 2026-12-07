@smoke @ui
Feature: Official Cucumber homepage
  As a visitor
  I want to open the Cucumber website
  So that I can verify the browser session is working

  Scenario: Cucumber homepage content is displayed
    Given I open the configured application
    Then the page heading should be "Cucumber lets you write automated tests in plain language"
