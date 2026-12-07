# Selenium + Cucumber automation framework

Java 17 UI automation starter built with Selenium WebDriver, Cucumber-JVM, Maven, JUnit Platform and Allure. It includes a runnable example feature against the configurable `baseUrl` and is intended to be extended with application-specific page objects, features and step definitions.

## Prerequisites

- JDK 17 or newer
- Maven 3.9 or newer
- Chrome, Firefox or Edge for local runs (Selenium Manager resolves the matching driver)
- Network access to the configured application and Maven Central on first dependency resolution

## Run scenarios

```shell
./mvnw clean test
```

On Windows PowerShell or Command Prompt, use `.\mvnw.cmd clean test` (or `mvnw.cmd clean test`). On Unix, use `sh mvnw clean test`, or make the script executable once with `chmod +x mvnw` and use `./mvnw clean test`. The wrapper downloads the pinned Maven distribution on first use and caches it in the user's Maven wrapper directory. You need a JDK 17 or newer, but do not need a separate Maven installation.

Select tags, browser, headless mode and target URL with Maven properties:

```shell
./mvnw clean test -Dcucumber.filter.tags="@smoke and not @wip" -Dbrowser=firefox -Dheadless=false -DbaseUrl=https://cucumber.io/
```

Available browser values are `chrome`, `firefox` and `edge`. Local runs default to headless Chrome. Headed browser windows are maximized on startup. Environment variables can override framework config using the `TEST_` prefix, for example `TEST_BROWSER=firefox`, `TEST_BASE_URL=https://test.example.org` and `TEST_HEADLESS=false`. JVM system properties take precedence over environment variables, which take precedence over `src/test/resources/config/framework.properties`.

### Use a locally downloaded ChromeDriver

Selenium Manager remains the default for other users. If Windows Smart App Control blocks Selenium Manager on your machine, download the ChromeDriver build matching your installed Chrome release from [Chrome for Testing](https://googlechromelabs.github.io/chrome-for-testing/), then place `chromedriver.exe` here:

```text
tools/webdriver/chrome/chromedriver.exe
```

The `/tools/webdriver/` directory is ignored by Git, so the executable stays local and is not committed. Run the suite with an explicit path:

```powershell
New-Item -ItemType Directory -Force tools\webdriver\chrome
.\mvnw.cmd clean test -DchromeDriverPath=tools/webdriver/chrome/chromedriver.exe
```

You can also set `TEST_CHROME_DRIVER_PATH` to that path for the current machine. Keep the driver version compatible with Chrome; when Chrome updates, update the local driver too. If `chromeDriverPath` is blank, Selenium Manager continues to resolve the driver automatically.

### Selenium Grid

Set `remote=true` and provide `remoteUrl`, either as Maven properties or environment variables:

```shell
./mvnw clean test -Dremote=true -DremoteUrl=http://localhost:4444/wd/hub -Dbrowser=chrome
```

The Grid node must have a browser matching the requested capability. Do not put Grid credentials or other secrets in committed properties; supply them from the CI secret store.

## Allure reports

Raw results are written to `target/allure-results`. A screenshot is attached at the end of every scenario; failed scenarios also include the current URL and page title.

```shell
./mvnw clean test
./mvnw allure:serve
```

The report can also be generated as files with `./mvnw allure:report`; Maven plugin runtime requirements and any platform-specific tooling are documented by the [Allure Maven integration](https://allurereport.org/docs/integrations-maven/). Each clean run removes old results to avoid mixing executions. Preserve `target/allure-results` as a CI artifact before cleaning if reports are generated in a later job.

## Project layout

```text
src/test/java/com/example/automation/
  config/       Configuration resolution
  driver/       Thread-local local and RemoteWebDriver factory
  hooks/        Scenario lifecycle and failure diagnostics
  pages/        Page objects and explicit waits
  runner/       JUnit Platform Cucumber suite
  steps/        Cucumber glue
src/test/resources/
  config/       Framework defaults
  features/     Gherkin scenarios
  allure.properties
  junit-platform.properties
```

Use PicoContainer constructor injection to share scenario-scoped collaborators. Keep browser calls and selectors in page objects, assertions in steps, and waits explicit. Avoid static mutable state, fixed sleeps, credentials in source control, and tests that depend on execution order. Parallel Cucumber execution is disabled by default; the thread-local driver is ready for parallel runs after the application and test data are made concurrency-safe.

## Quality gates and CI

`./mvnw verify` enforces Java/Maven versions. `./mvnw checkstyle:check` applies the repository Checkstyle rules to Java test sources. The wrapper pins Maven 3.10.2 for local and CI runs. Pin the JDK toolchain in CI, run the same Maven goals, and publish `target/allure-results` even when tests fail. Browser and Grid endpoint should be controlled by CI variables; application credentials should come from a secret manager.

## Adapting the starter

1. Set `baseUrl` to the application under test.
2. Add feature files under `src/test/resources/features` with tags such as `@smoke`, `@regression` and `@wip`.
3. Add page objects under `pages` and step glue under `steps`.
4. Add stable accessible selectors and explicit condition-based waits for application behavior.
5. Configure Allure issue and test management URL templates in `allure.properties` for your organization.

The included feature checks the official Cucumber homepage by default; it is a connectivity smoke example, not an application-specific acceptance suite.
