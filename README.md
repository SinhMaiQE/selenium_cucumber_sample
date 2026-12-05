# CRM Automation Framework

UI automation for the CRM application ([crm.anhtester.com](https://crm.anhtester.com/admin/authentication)),
built with **Selenium 4 + TestNG + Cucumber + Allure**, using a layered (clean) architecture
designed to grow from one module (Login) to the whole application.

---

## Quick start

Requirements: **JDK 17+**, **Maven 3.8+**, Chrome/Firefox/Edge. Selenium Manager downloads drivers automatically.

```bash
mvn clean test                       # full regression (TestNG + Cucumber), headed Chrome
mvn clean test -Pci                  # headless, no screen recording (CI)
mvn clean test -Psmoke               # smoke only: TestNG group "smoke" + Cucumber @smoke
mvn clean test -Dsuite=testng        # TestNG tests only
mvn clean test -Dsuite=cucumber -Dcucumber.filter.tags="@login and not @wip"
mvn clean test -Dbrowser=firefox -Dthreads=6
mvn clean test -Denv=staging         # loads config/env/staging.properties
mvn allure:serve                     # open the Allure report
```

---

## Architecture

```
            ┌──────────────────────────────────────────────────────┐
  tests     │ testng/  (TestNG tests, listeners, data providers)   │   src/test/java
            │ bdd/     (features, steps, hooks, DI context)        │
            └───────────────┬──────────────────────────────────────┘
                            │ depends on
            ┌───────────────▼──────────────────────────────────────┐
  app       │ pages/  flows/  models/  data/  routes/              │   src/main/java
  (CRM)     │ "what the CRM looks like and how users do things"    │   com.crm.automation.app
            └───────────────┬──────────────────────────────────────┘
                            │ depends on
            ┌───────────────▼──────────────────────────────────────┐
  core      │ config/ driver/ ui/ data/ reporting/ lifecycle/      │   src/main/java
  (generic) │ knows nothing about the CRM — reusable for any app   │   com.crm.automation.core
            └──────────────────────────────────────────────────────┘
```

Dependencies point **downwards only**: `core` never imports `app` and `app` never imports TestNG or Cucumber.
This makes the core reusable (it could be extracted into its own Maven module) and lets
TestNG and Cucumber share all page objects, flows and data.

### Project layout

```text
src/main/java/com/crm/automation/
├── core/                              # app-agnostic framework
│   ├── config/   ConfigSource         # layered config: -D > ENV VAR > env file > defaults
│   │             FrameworkConfig      # typed accessors (browser(), explicitWait(), ...)
│   ├── driver/   BrowserType          # enum: options + local driver per browser
│   │             DriverFactory        # local or RemoteWebDriver (Grid)
│   │             DriverManager        # ThreadLocal owner, never auto-creates a browser
│   ├── ui/       BasePage             # base page: composition, not a god class
│   │             ElementActions       # By-based actions with waits + stale/intercept retry
│   │             Waiter               # all explicit waits (implicit wait = 0)
│   ├── data/     JsonDataReader       # JSON -> records/POJOs, cached, dot-paths
│   ├── reporting/ Attachments, VideoRecorder, AllureEnvironmentWriter
│   ├── lifecycle/ TestLifecycle       # start/finish shared by TestNG and Cucumber
│   └── exceptions/ FrameworkException
└── app/                               # CRM-specific
    ├── routes/   Routes               # URL paths, relative to base.url
    ├── pages/    LoginPage, DashboardPage
    ├── flows/    AuthFlow             # reusable preconditions (loginAsAdmin)
    ├── models/   Credentials, LoginScenario, LoginOutcome
    └── data/     TestData             # one entry point for accounts + JSON data

src/test/java/com/crm/automation/
├── testng/
│   ├── base/          BaseTest, TestGroups
│   ├── listeners/     ExecutionListener, ParallelismListener, RetryAnalyzer, RetryTransformer
│   ├── dataproviders/ LoginDataProvider
│   └── tests/login/   LoginTest
└── bdd/
    ├── context/  ScenarioContext      # per-scenario state, injected by PicoContainer
    ├── hooks/    Hooks
    ├── steps/    LoginSteps
    └── runners/  CucumberTestRunner

src/test/resources/
├── config/default.properties          # framework defaults
├── config/env/{dev,staging}.properties
├── testdata/login.json                # data-driven cases (add rows, no code changes)
├── features/login/login.feature
├── suites/{regression,smoke,testng,cucumber}.xml
├── cucumber.properties, allure.properties, log4j2.xml
```

### Key design decisions

| Decision | Why |
|---|---|
| Framework code in `src/main`, tests in `src/test` | Clear boundary; core can become a shared library |
| `By` locators instead of `@FindBy`/PageFactory | Each action re-locates the element → far fewer `StaleElementReferenceException`s |
| Implicit wait = 0, explicit waits only | Mixing both multiplies timeouts; negative checks use `timeout.short.seconds` |
| Pages return the next page (`loginAs()` → `DashboardPage`) | Tests read like user journeys |
| `TestLifecycle` shared by `BaseTest` and Cucumber `Hooks` | Both runners behave identically; evidence is captured **before** the browser quits |
| `DriverManager.getDriver()` throws if no driver | A late call (e.g. from a listener) can't silently open a new browser |
| Credentials in config, overridable by env vars | Secrets stay out of git (`USER_ADMIN_PASSWORD` in CI) |
| PicoContainer DI for Cucumber | No static state between step classes; parallel-safe |
| No page objects stored in TestNG fields | With `parallel="methods"` all threads share one test instance |

---

## Configuration

Resolution order (first match wins):

1. JVM system property — `-Dbrowser=firefox`
2. Environment variable — `BROWSER=firefox` (dots → underscores, upper-case: `USER_ADMIN_PASSWORD`)
3. `config/env/<env>.properties` (`env` defaults to `dev`)
4. `config/default.properties`

| Key | Default | Description |
|---|---|---|
| `env` | `dev` | Environment file to load |
| `base.url` | *(env file)* | Application root URL |
| `browser` | `chrome` | `chrome` / `firefox` / `edge` |
| `headless` | `false` | Headless browser |
| `execution` | `local` | `local` or `remote` (Selenium Grid / cloud) |
| `grid.url` | `http://localhost:4444` | Grid endpoint when `execution=remote` |
| `threads` | `3` (pom) | Parallel threads for methods, DDT rows and scenarios |
| `timeout.explicit.seconds` | `15` | Default explicit wait |
| `timeout.short.seconds` | `3` | Wait used for "should NOT appear" checks |
| `timeout.pageload.seconds` | `60` | Page-load timeout |
| `screenshot.on.fail` | `true` | Screenshot → Allure + `target/screenshots` |
| `pagesource.on.fail` | `false` | HTML source → Allure |
| `video.on.fail` | `false` | Desktop recording (local, headed, single thread only) |
| `retry.count` | `1` | Automatic re-runs of failed tests (`0` disables) |
| `user.admin.email` / `user.admin.password` | *(env file)* | Admin account |
| `log.level` | `info` | Framework log level (`-Dlog.level=debug`) |

---

## Scaling up

### Add a new module (e.g. Customers)
1. `app/routes/Routes` → add `CUSTOMERS = "/admin/clients"`.
2. `app/pages/CustomersPage extends BasePage` → private `By` locators, public business methods.
3. Optional `app/flows/CustomerFlow` for multi-page journeys; reuse `AuthFlow.loginAsAdmin()` as precondition.
4. `testdata/customers.json` + accessor in `TestData`.
5. Tests: `testng/tests/customers/CustomersTest extends BaseTest` and/or
   `features/customers/*.feature` + `bdd/steps/CustomerSteps` (inject `ScenarioContext`).

Suites pick up new packages (`com.crm.automation.testng.tests.*`) and feature folders automatically.

### Add a data-driven case
Append an object to `testdata/login.json` → `invalidLogins` or `securityPayloads`. No code change.

### Add an environment
Create `config/env/<name>.properties` with at least `base.url`; run with `-Denv=<name>`.
Provide secrets through env vars, never commit them.

### Add a browser
Add a constant to `core/driver/BrowserType` implementing `options()` and `createLocal()`.

### Run on Selenium Grid
```bash
docker compose up -d --scale chrome=2
mvn clean test -Pci -Dexecution=remote -Dgrid.url=http://localhost:4444 -Dthreads=6
```

### CI
`.github/workflows/ui-tests.yml` runs the suite headless on Chrome and Firefox (matrix), with
secrets from `USER_ADMIN_EMAIL` / `USER_ADMIN_PASSWORD`, and uploads Allure results, screenshots and logs.

---

## Test cases (Login)

| ID | Test | Type | Groups / tags |
|---|---|---|---|
| TC01 | Login with valid credentials | Positive | smoke, regression |
| TC02 | Dashboard title after login | Positive | regression |
| TC03–TC08 | Invalid / empty credentials (DDT from `login.json`) | Negative | regression |
| TC09 | Password field masked | UI | regression, ui |
| TC10 | Login button visible | UI | smoke, regression, ui |
| TC11 | Login page title | UI | regression, ui |
| TC12–TC13 | SQL injection / XSS payloads don't bypass login (DDT) | Security | regression, security |

Cucumber (`features/login/login.feature`) covers the same journeys in Gherkin (`@smoke`, `@regression`, `@login`).
Manual test case source: [docs/login_test_cases.txt](docs/login_test_cases.txt).

---

## Reports & evidence

| Output | Location |
|---|---|
| Allure results | `target/allure-results` → `mvn allure:serve` |
| Screenshots on failure | Allure (test's *Tear down* section) + `target/screenshots/` |
| Cucumber HTML / JSON | `target/cucumber-reports/` |
| Logs (with test name per line) | console + `target/logs/automation.log` |
| Videos (if enabled) | Allure + `target/videos/` |

---

## Tech stack

| Library | Version |
|---|---|
| Java | 17 |
| Selenium | 4.35.0 |
| TestNG | 7.11.0 |
| Cucumber (+ PicoContainer) | 7.26.0 |
| Allure | 2.29.1 |
| AssertJ | 3.27.4 |
| Log4j2 | 2.24.3 |
| Gson | 2.11.0 |
| Monte Screen Recorder | 0.7.7.0 |
