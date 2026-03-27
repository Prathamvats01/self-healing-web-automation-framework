# Web Automation Framework — Self-Healing Locators + BDD

> **Hit `mvn clean test` and it runs. Zero config. Zero setup.**
> Targets [SauceDemo](https://www.saucedemo.com) — a live, always-available demo app.

[![CI](https://github.com/prathamvats/web-automation-framework/actions/workflows/ci.yml/badge.svg)](https://github.com/prathamvats/web-automation-framework/actions)
![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk)
![Selenium](https://img.shields.io/badge/Selenium-4.18-43B02A?logo=selenium)
![Cucumber](https://img.shields.io/badge/Cucumber-7.15-23D96C?logo=cucumber)
![TestNG](https://img.shields.io/badge/TestNG-7.9-orange)

---

## The Headline Feature — Self-Healing Locators

The `SmartElement` engine automatically heals broken locators at runtime:

```
⚠ Primary locator FAILED [By.id: login-btn] — attempting self-heal...
  ✗ Fallback [css] also failed
🔧 SELF-HEALED via [data-test] → By.cssSelector: [data-test='login-button']
   Consider updating your primary locator.
```

**How it works:** every element has a priority-ordered fallback chain —
`data-test → id → name → CSS → aria-label → XPath`. If the primary breaks
(stale element, locator changed after a UI update), the engine silently
tries each fallback, logs the heal, and continues. Tests don't fail because
a dev renamed a CSS class.

---

## Architecture

```
src/main/java/com/qa/
├── core/
│   ├── driver/       DriverManager       — ThreadLocal WebDriver factory
│   ├── element/      SmartElement        — Self-healing locator engine
│   │                 ElementFactory      — Pre-configured healing chains
│   └── wait/         WaitManager         — Centralised explicit waits
├── pages/
│   ├── BasePage      — All Selenium interactions live here only
│   ├── login/        LoginPage
│   ├── product/      ProductsPage
│   ├── cart/         CartPage
│   └── checkout/     CheckoutPage
├── stepdefs/         Cucumber step definitions (thin — logic in pages)
├── hooks/            Before/After scenario hooks
└── utils/
    ├── config/       ConfigManager       — Env-aware properties loader
    └── screenshot/   ScreenshotUtil      — Allure-attached captures

src/test/resources/
├── features/
│   ├── login/        login.feature       — 6 scenarios
│   ├── product/      product.feature     — 6 scenarios
│   └── checkout/     checkout.feature    — 4 scenarios
└── config/
    └── qa.properties                     — SauceDemo credentials
```

---

## Quick Start

```bash
# Prerequisites: Java 17, Maven 3.8+, Chrome installed

git clone https://github.com/prathamvats/web-automation-framework
cd web-automation-framework

# Run smoke suite (headed Chrome)
mvn clean test -P smoke

# Run full regression (headless)
mvn clean test -P regression -Dheadless=true

# Run specific feature tag
mvn clean test -Dcucumber.filter.tags="@login"

# Open Allure report
mvn allure:serve
```

---

## Test Coverage — 16 Scenarios

| Feature   | Scenarios | Tags              |
|-----------|-----------|-------------------|
| Login     | 6         | @smoke @regression @negative |
| Products  | 6         | @smoke @regression |
| Checkout  | 4         | @smoke @regression @negative |

---

## Reporting

After test run:
- **Allure**: `mvn allure:serve` → interactive dashboard with steps, screenshots, timeline
- **ExtentReports**: `target/extent-reports/SparkReport.html`
- **Cucumber HTML**: `target/cucumber-reports/cucumber.html`
- **Screenshots**: `target/screenshots/` (auto-captured on failure)
