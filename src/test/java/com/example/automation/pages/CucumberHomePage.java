package com.example.automation.pages;

import com.example.automation.config.FrameworkConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class CucumberHomePage extends BasePage {
    private static final By HEADING = By.tagName("h1");

    public CucumberHomePage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        driver.get(FrameworkConfig.get("baseUrl"));
    }

    public String heading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(HEADING)).getText();
    }
}
