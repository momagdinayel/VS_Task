# VS Task: Selenium UI and REST Assured API automation

[![Tests](https://github.com/momagdinayel/VS_Task/actions/workflows/tests.yml/badge.svg)](https://github.com/momagdinayel/VS_Task/actions/workflows/tests.yml)
![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Selenium](https://img.shields.io/badge/Selenium-4.55-43B02A?logo=selenium&logoColor=white)
![Cucumber](https://img.shields.io/badge/Cucumber-8.1-23D96C?logo=cucumber&logoColor=white)
![REST Assured](https://img.shields.io/badge/REST%20Assured-7.0-5A9E3A)
![TestNG](https://img.shields.io/badge/TestNG-7.13-FF7F00)

Two independent Maven projects in one repository. **AutomationPractice** is a BDD UI suite for the PrestaShop demo store at automationpractice.com: it registers an account, logs in, and places an order. **RestassuredTask** is an API suite for the public [JSONPlaceholder](https://jsonplaceholder.typicode.com/) REST API: it reads users and posts and creates a post.

## What it covers

### AutomationPractice (Selenium + Cucumber)

| # | Feature | Scenario | Checks |
|---|---------|----------|--------|
| 1 | [`F01_Register`](AutomationPractice/src/main/resources/features/F01_Register.feature) | Register with valid data | Sign-out link is shown, the account name matches, and "Welcome to your account." is displayed |
| 2 | [`F02_Authenticate`](AutomationPractice/src/main/resources/features/F02_Authenticate.feature) | Log in with valid credentials | Sign-out link and the welcome message are shown |
| 3 | [`F03_MakeOder`](AutomationPractice/src/main/resources/features/F03_MakeOder.feature) | Order a blouse (Women → Blouses) and pay by bank wire | The order reference and product SKU in the order history match the placed order |

### RestassuredTask (REST Assured + TestNG)

| # | Test | Request | Checks |
|---|------|---------|--------|
| 1 | `getUserId` | `GET /users?id=4` | Status 200; reads the user's email |
| 2 | `userassociatedPost` | `GET /posts?userId=2` | Status 200; every post `id` is between 1 and 100 |
| 3 | `putUser` | `POST /posts` with a JSON body | Status 201 |

## Tech stack

- **Java 21** and **Maven**
- AutomationPractice: **Selenium 4** with **Selenium Manager** (no driver binaries or WebDriverManager), **Cucumber 8** run through **TestNG** (`AbstractTestNGCucumberTests`), the **Page Object Model**, and **masterthought cucumber-reporting**
- RestassuredTask: **REST Assured 7** with the GPath `json-path-gpath` engine, **TestNG**, and **json-simple** for request bodies
- **GitHub Actions** CI with one job per project

## Project structure

```
.
├── .github/workflows/tests.yml          # CI: one job per subproject
├── AutomationPractice
│   ├── docs/                             # Cucumber report screenshot from a 2022 run
│   ├── pom.xml
│   └── src
│       ├── main/resources/features/      # Gherkin feature files
│       └── test/java/org/example
│           ├── Pages/                    # Page objects (register, authenticate, make order)
│           ├── Runner/Runner.java        # Cucumber + TestNG runner and report plugins
│           └── StepDefinition/           # Step definitions and browser hooks
└── RestassuredTask
    ├── pom.xml
    └── src/test/java/APITest.java        # REST Assured tests
```

## Run it

You need JDK 21+ and Maven 3.9+. AutomationPractice also needs Google Chrome.

```bash
# API tests
cd RestassuredTask
mvn clean test

# UI tests: headed (opens Chrome), then headless
cd AutomationPractice
mvn clean verify
mvn clean verify -Dheadless=true

# UI tests against another host of the same demo shop
mvn clean verify -Dheadless=true -DbaseUrl=https://example-mirror/index.php

# UI tests without a browser: checks that every Gherkin step has a step definition
mvn clean verify -Dcucumber.execution.dry-run=true
```

## Reports

| Project | Report | Location |
|---------|--------|----------|
| AutomationPractice | Cucumber HTML (masterthought) | `AutomationPractice/target/cucumberReports/reports/cucumber-html-reports/overview-features.html` |
| AutomationPractice | Cucumber built-in HTML / JSON / JUnit | `AutomationPractice/target/cucumberReports/` |
| RestassuredTask | Surefire / TestNG | `RestassuredTask/target/surefire-reports/` |

On CI the reports are uploaded as the **ui-test-reports** and **api-test-reports** artifacts.

![Cucumber report from a 2022 run, all 3 scenarios passing](AutomationPractice/docs/cucumber-report-screenshot.png)

## Notes

- **automationpractice.com is offline.** The domain now serves a hosting placeholder page, so the UI scenarios can't pass against it. The often-cited mirror `automationpractice.pl` is not a replacement either: it is a parked domain that redirects to unrelated ad pages. The tests are kept unchanged. CI compiles the UI suite and runs Cucumber in dry-run mode, which checks that every step is wired to a step definition, without opening a browser.
- Other hosts serve the same PrestaShop demo theme and can be targeted with `-DbaseUrl=...`. Their test data differs, though: the accounts in the feature files don't exist there, and the registration email is fixed, so the scenarios don't pass as written.
- The registration scenario uses a fixed email address, so on a live shop it can only succeed once per account.
- JSONPlaceholder is a fake API: `POST /posts` returns 201 but doesn't store anything.
- The original screen recording (45 MB) is above the repository's 10 MB media limit and is no longer tracked.

## Changelog

- **2026-12**: modernized both projects to Java 21. AutomationPractice: Selenium 4.1 → 4.55, Cucumber 7.2 → 8.1, TestNG 7.5 → 7.13, cucumber-reporting 5.7 → 5.12 and Surefire 2.12 → 3.7. The committed `chromedriver.exe`/`msedgedriver.exe` and WebDriverManager were replaced by Selenium Manager. Added `-Dheadless=true` and `-DbaseUrl=` options, replaced the `TimeUnit` waits with `Duration`, and removed a fixed sleep. Unused dependencies (old ExtentReports, devtools-v102) were dropped. RestassuredTask: REST Assured 4.5 → 7.0 (with `json-path-gpath`), TestNG 7.5 → 7.13 and SLF4J 1.7 → 2.0. Added GitHub Actions CI, a `.gitignore`, and this README. Stopped tracking IDE files, build output, TestNG reports and the large video.
- **2022-07**: first version.
