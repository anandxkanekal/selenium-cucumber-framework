package com.example.automation.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.automation.driver.DriverFactory;
import com.example.automation.pages.CucumberHomePage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

public class CucumberHomeSteps {
    private CucumberHomePage page;

    @Given("I open the configured application")
    public void openConfiguredApplication() {
        page().open();
    }

    @Then("the page heading should be {string}")
    public void verifyHeading(String expectedHeading) {
        assertThat(page().heading()).isEqualTo(expectedHeading);
    }

    private CucumberHomePage page() {
        if (page == null) {
            page = new CucumberHomePage(DriverFactory.getDriver());
        }
        return page;
    }
}
