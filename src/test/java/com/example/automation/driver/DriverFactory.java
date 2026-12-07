package com.example.automation.driver;

import com.example.automation.config.FrameworkConfig;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Creates isolated browser sessions per executing thread. Selenium Manager resolves local drivers. */
public final class DriverFactory {
    private static final Logger LOGGER = LoggerFactory.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            WebDriver createdDriver = createDriver();
            try {
                createdDriver.manage().window().maximize();
                DRIVER.set(createdDriver);
                driver = createdDriver;
            } catch (RuntimeException exception) {
                try {
                    createdDriver.quit();
                } catch (RuntimeException quitException) {
                    exception.addSuppressed(quitException);
                }
                throw exception;
            }
        }
        return driver;
    }

    public static WebDriver peekDriver() {
        return DRIVER.get();
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            DRIVER.remove();
        }
    }

    private static WebDriver createDriver() {
        String browser = FrameworkConfig.get("browser").toLowerCase(Locale.ROOT);
        boolean headless = FrameworkConfig.getBoolean("headless");
        LOGGER.info("Starting {} browser (headless={})", browser, headless);

        if (FrameworkConfig.getBoolean("remote")) {
            return createRemoteDriver(browser, headless);
        }

        return switch (browser) {
            case "chrome" -> createChromeDriver(headless);
            case "firefox" -> new FirefoxDriver(firefoxOptions(headless));
            case "edge" -> new EdgeDriver(edgeOptions(headless));
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        };
    }

    private static WebDriver createChromeDriver(boolean headless) {
        ChromeOptions options = chromeOptions(headless);
        String configuredDriverPath = FrameworkConfig.get("chromeDriverPath");
        if (configuredDriverPath == null || configuredDriverPath.isBlank()) {
            return new ChromeDriver(options);
        }

        Path driverPath = Paths.get(configuredDriverPath).toAbsolutePath().normalize();
        if (!Files.isRegularFile(driverPath)) {
            throw new IllegalArgumentException("Configured ChromeDriver does not exist: " + driverPath);
        }

        LOGGER.info("Using explicitly configured ChromeDriver at {}", driverPath);
        ChromeDriverService service = new ChromeDriverService.Builder()
                .usingDriverExecutable(driverPath.toFile())
                .build();
        return new ChromeDriver(service, options);
    }

    private static WebDriver createRemoteDriver(String browser, boolean headless) {
        try {
            return new RemoteWebDriver(URI.create(FrameworkConfig.get("remoteUrl")).toURL(), options(browser, headless));
        } catch (MalformedURLException | IllegalArgumentException exception) {
            throw new IllegalStateException("Invalid remote WebDriver URL or browser: " + browser, exception);
        }
    }

    private static org.openqa.selenium.Capabilities options(String browser, boolean headless) {
        return switch (browser) {
            case "chrome" -> chromeOptions(headless);
            case "firefox" -> firefoxOptions(headless);
            case "edge" -> edgeOptions(headless);
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        };
    }

    private static ChromeOptions chromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        } else {
            options.addArguments("--start-maximized");
        }
        options.addArguments("--disable-dev-shm-usage");
        return options;
    }

    private static FirefoxOptions firefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless");
        }
        return options;
    }

    private static EdgeOptions edgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        } else {
            options.addArguments("--start-maximized");
        }
        return options;
    }
}
