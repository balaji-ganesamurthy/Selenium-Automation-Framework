# Selenium Automation Framework

## Project Overview

This repository contains a Java and Maven browser automation framework for the SauceDemo application. It supports UI tests written with TestNG and BDD scenarios written with Cucumber. TestNG test data is read from an Excel workbook, while browser and environment settings are read from properties files.

## Architecture

- **Page Object Model:** Page classes keep locators and page actions separate from test logic. Shared page operations live in `BasePage`.
- **Driver lifecycle:** `BaseClass` starts and closes Chrome or Edge WebDriver instances.
- **TestNG flow:** `LaunchTest` runs data-driven login and checkout tests. `TestDataUtils` reads enabled records from the Excel workbook. `TestListener` records results and failure screenshots in Extent Reports. `RetryAnalyzer` retries a failed test up to two times.
- **Cucumber flow:** `TestRunner` discovers feature files, `LoginSteps` implements steps, and `Hooks` manages browser setup, teardown, and failure screenshot attachments.
- **Shared utilities:** `ConfigReader`, `ExcelUtils`, `WaitUtils`, `ScreenshotUtils`, and `ExtentReportUtils` provide configuration, data, waits, screenshots, and reporting.

## Technologies

Versions below are declared in `pom.xml`:

- Java and Maven
- Selenium WebDriver 4.47.0
- TestNG 7.12.0
- Cucumber 7.34.3
- Apache POI 5.5.1
- WebDriverManager 6.3.4
- ExtentReports 5.1.2
- Log4j 2.24.3

The project also uses Maven Surefire to run TestNG tests.

## Folder Structure

```text
src/
├── main/java/
│   ├── base/                 WebDriver setup and teardown
│   ├── pages/                Page Object classes and shared page behavior
│   └── utils/                Configuration, Excel, waits, screenshots, reports
└── test/
    ├── java/
    │   ├── hooks/             Cucumber setup and teardown hooks
    │   ├── listeners/         TestNG result and Extent reporting listener
    │   ├── retry/             TestNG retry analyzer
    │   ├── runner/            Cucumber TestNG runner
    │   ├── stepDefinitions/   Cucumber step implementations
    │   └── tests/             TestNG tests
    └── resources/
        ├── config/            Environment selector and environment properties
        ├── features/          Cucumber feature files
        ├── testData/          Excel test data workbook
        └── log4j2.xml         Logging configuration

reports/                      HTML and JSON report output
target/screenshots/            Saved TestNG failure screenshots
logs/                          Automation log output
testng.xml                     Chrome and Edge TestNG suite
testng-parallel.xml            Parallel TestNG suite
Jenkinsfile                    Jenkins build, test, report, and archive pipeline
```

## Prerequisites

- JDK installed and available to Maven
- Maven 3.9 or later
- Chrome or Microsoft Edge installed for the selected browser
- Network access on the first run so Maven and WebDriverManager can download dependencies and drivers

Run the following commands from the repository root.

## Execution Commands

Build the project without running tests:

```shell
mvn clean package -DskipTests
```

Run the TestNG `LaunchTest` class:

```shell
mvn test
```

Run the standard TestNG XML suite:

```shell
mvn test -Dsurefire.suiteXmlFiles=testng.xml
```

Run the parallel TestNG XML suite:

```shell
mvn test -Dsurefire.suiteXmlFiles=testng-parallel.xml
```

Run the Cucumber TestNG runner:

```shell
mvn test -Dtest=runner.TestRunner
```

The Cucumber runner currently selects scenarios tagged `@smoke`.

## Browser and Environment Configuration

### Environment selection

`ConfigReader` loads `config/config.properties` from the classpath. Set its `environment` property to select the corresponding environment file:

```properties
environment=qa
```

Supported values currently have matching files:

- `qa` → `config-qa.properties`
- `uat` → `config-uat.properties`
- `prod` → `config-prod.properties`

Each environment file can define:

```properties
browser=chrome
url=https://www.saucedemo.com
timeout=10
headless=false
```

`browser` supports `chrome` and `edge`. `timeout` is in seconds. `headless` accepts `true` or `false`. Keep the config files under `src/test/resources/config/` so they are available on the test classpath.

### TestNG browser selection

`LaunchTest.browserSetUp()` uses this order:

1. The `browser` parameter for the matching `<test>` in `testng.xml`, when provided.
2. A nonblank `@Optional` value on `browserSetUp()`, if configured.
3. The browser value in the selected environment properties file when the TestNG parameter and optional value are blank or absent.
4. Chrome if none of those sources provides a value.

For example, `testng.xml` defines separate `<test>` entries for Edge and Chrome. Those XML values take precedence over the optional value and properties file. The method’s current blank `@Optional` value allows direct IDE launches to fall back to the selected environment config; setting a nonblank optional value provides a direct-run default.

### Cucumber browser selection

Cucumber’s `Hooks` reads the browser directly from the selected environment properties file through `ConfigReader`; it does not use the TestNG XML browser parameter.

## Test Data

TestNG login data is stored in `src/test/resources/testData/TestData.xlsx`, in the `LoginData` sheet. Required headers are `RunMode`, `Username`, `Password`, `Product`, `FirstName`, `LastName`, and `ZipCode`. Rows marked `Y` in `RunMode` are executed. Missing headers or no enabled rows produce an error.

## Reports and Screenshots

- **Extent report:** `reports/AutomationReport.html`
- **Cucumber HTML report:** `reports/cucumber-report.html`
- **Cucumber JSON report:** `reports/cucumber.json`
- **Saved TestNG failure screenshots:** `target/screenshots/`
- **Log file:** `logs/automation.log`

Cucumber failure screenshots are attached to the Cucumber report. The Jenkins pipeline publishes the reports and archives files from `reports/` and `target/screenshots/` in its `post { always { ... } }` section.
