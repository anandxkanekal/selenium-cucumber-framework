package com.example.automation.hooks;

import com.example.automation.driver.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ScenarioHooks {
    private static final Logger LOGGER = LoggerFactory.getLogger(ScenarioHooks.class);

    @Before
    public void startScenario(Scenario scenario) {
        LOGGER.info("Starting scenario: {}", scenario.getName());
        DriverFactory.getDriver();
    }

    @After
    public void finishScenario(Scenario scenario) {
        WebDriver driver = DriverFactory.peekDriver();
        try {
            if (driver instanceof TakesScreenshot screenshotDriver) {
                byte[] screenshot = screenshotDriver.getScreenshotAs(OutputType.BYTES);
                scenario.attach(screenshot, "image/png", "Final scenario screenshot");
                if (scenario.isFailed()) {
                    Allure.attachment("Browser URL", driver.getCurrentUrl());
                    Allure.attachment("Browser title", driver.getTitle());
                }
            }
        } catch (RuntimeException exception) {
            LOGGER.warn("Unable to capture scenario screenshot or failure diagnostics for '{}': {}",
                    scenario.getName(), exception.getMessage());
        } finally {
            DriverFactory.quitDriver();
            LOGGER.info("Finished scenario: {} (status={})", scenario.getName(), scenario.getStatus());
        }
    }
}
