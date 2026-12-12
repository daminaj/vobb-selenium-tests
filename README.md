# Vobb OS — Selenium Java Cross-Browser Suite

![Selenium](https://github.com/daminaj/vobb-selenium-tests/actions/workflows/selenium.yml/badge.svg)

Cross-browser UI tests for **Vobb OS**, a SaaS operating system for travel agencies, run on Chrome, Firefox and Edge through **Selenium Grid in Docker**. Testing was done on Vobb's public staging site with their permission.

| | |
|---|---|
| **Stack** | Java 21, Selenium 4, TestNG, AssertJ, Allure, Maven, Selenium Grid 4 (Docker Compose) |
| **Coverage** | 21 regression tests × 3 browsers, plus 2 known-defect tests |
| **Found** | DEF-004 (password controls lack accessible names), DEF-005 (password hint omits a rule the form enforces) |
| **CI** | GitHub Actions starts the Grid, runs smoke on PRs and the full cross-browser suite on main and nightly; Jenkins pipeline mirrors it |

## What it tests
- Sign-in: page loads, required fields, email format, CAPTCHA blocks credential-only sign-in, password masking toggle, "stay signed in" default, navigation to reset and sign-up.
- Sign-up: data-driven validation (empty, bad email, short password, missing uppercase).
- Password reset: required, invalid email, back to sign-in.
- Supported screens: the app refuses widths under 1024px and renders at 1024px+ (data-driven boundary test: 390, 768, 1023, 1024, 1440).

## Framework design
- `DriverFactory` with **ThreadLocal** drivers, so TestNG runs browsers and data rows in parallel safely.
- Runs locally or on Grid with one flag: `-DrunMode=grid`.
- **Page Object Model** with explicit waits only (no `Thread.sleep`).
- Allure steps, severity, features and `@Issue` links; a listener attaches a screenshot and URL on failure.
- Suites: `testng-smoke.xml` (PR), `testng.xml` (3 browsers in parallel), `testng-known-defects.xml` (informational).

## Run it
```bash
docker compose up -d                                   # Grid: http://localhost:4444
mvn test -DrunMode=grid                                # Chrome + Firefox + Edge in parallel
mvn test -Dsuite=testng-smoke.xml                      # local Chrome
mvn allure:serve                                       # open the report
```

## Next step
Authenticated flows (bookings, customers, invoices) need a staging CAPTCHA bypass using Google's reCAPTCHA test keys, plus a seeded QA account. That request is in the [automation roadmap](https://github.com/daminaj/qa-leadership/blob/main/docs/09-quality-gates-and-roadmap.md).

Part of [Damilola Najeem's QA portfolio](https://daminaj.github.io).
