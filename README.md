# Shady Meadows B&B: UI and API Test Automation

![Java](https://img.shields.io/badge/Java-17-orange) ![Playwright](https://img.shields.io/badge/Playwright-Java-green) ![TestNG](https://img.shields.io/badge/TestNG-7.10-red) ![Maven](https://img.shields.io/badge/Maven-build-blue)

End-to-end test automation framework for the [Restful-booker Platform demo](https://automationintesting.online/) (a fictional bed-and-breakfast booking site built for practising test automation). It covers the public site, the admin panel and the REST API.

> This is a learning project built against a public practice site. It is not affiliated with the site's author.

## Tech stack

| Area | Tool |
|------|------|
| Language | Java 17 |
| Browser automation and API testing | Playwright for Java |
| Test runner | TestNG |
| Build tool | Maven |
| Browser | Google Chrome (Firefox, WebKit and Chromium also supported) |

## What is tested

17 automated tests across four areas:

| ID | Area | Scenario |
|----|------|----------|
| TC-C01 | Contact form | Valid message is submitted and confirmed |
| TC-C02 | Contact form | Empty form shows validation errors |
| TC-C03 | Contact form | Data-driven: invalid email, phone, subject and message are rejected (4 cases) |
| TC-B01 | Booking | Guest can reserve a room (retries with a new date if the date is taken) |
| TC-B02 | Booking | Reserving without guest details shows errors |
| TC-A01 | Admin | Login with valid credentials |
| TC-A02 | Admin | Login with a wrong password is rejected |
| TC-A03 | Admin | Admin can create a room |
| TC-A04 | Admin | Creating a room with no details shows errors |
| TC-API01 | API | GET /api/room returns the room list |
| TC-API02 | API | POST /api/auth/login succeeds (200) |
| TC-API03 | API | POST /api/auth/login with a wrong password is rejected (403) |
| TC-API04 | API | POST /api/message accepts a valid message |
| TC-API05 | API | POST /api/message rejects an empty payload (400) |

## Framework design

- **Page Object Model:** locators and page actions live in `pages/`, so the tests read like plain steps and a UI change is fixed in one place.
- **Base test class:** `BaseTest` starts one browser per test class and gives every test a fresh, isolated context.
- **Data-driven tests:** TestNG `@DataProvider` for the contact form's invalid-input cases.
- **UI and API in one framework:** API tests use Playwright's request context and need no browser.
- **Failure evidence:** a full-page screenshot is saved to `target/screenshots/` when a test fails.
- **Configurable from the command line:** browser, headless mode and slow motion via `-D` flags (see `Config.java`).

```
shady-meadows-tests
├── pom.xml
├── testng.xml                       # which test classes make up the suite
└── src/test/java/com/shadymeadows
    ├── config/Config.java           # URL, browser, credentials
    ├── base/BaseTest.java           # browser lifecycle, failure screenshots
    ├── base/PlaywrightFactory.java  # creates Playwright without downloading browsers
    ├── pages/                       # HomePage, BookingPage, AdminPage
    └── tests/                       # ContactFormTest, BookingTest, AdminTest, ApiTest
```

## Getting started

**Prerequisites:** JDK 17+, Maven 3.8+, Google Chrome.

```bash
git clone https://github.com/<your-username>/<repo-name>.git
cd <repo-name>
mvn clean test
```

Useful options:

```bash
mvn test -Dheadless=false -DslowMo=500   # watch the browser
mvn test -Dbrowser=firefox               # chrome (default) | chromium | firefox | webkit
mvn test -Dtest=ContactFormTest          # run one class
mvn test -Dtest=ApiTest#getRooms         # run one method
```

`-Dbrowser=chromium|firefox|webkit` makes Playwright download that browser on first use.

## Reports

- HTML report: `target/surefire-reports/index.html`
- Failure screenshots: `target/screenshots/`

<add a screenshot of the passing report here>

## Challenges and lessons learned

- **Dynamic, JavaScript-rendered UI:** I used Playwright's codegen to find reliable locators, and explicit waits instead of fixed sleeps.
- **Shared demo data:** other people use the same site, so the booking test picks a random date and retries if the date is already taken. Assertions never depend on exact counts.
- **Misleading login check:** a "Logout" text check passed even when logged out. Checking that the login form disappears is a more reliable signal.
- **Real API behaviour vs. assumptions:** the API returns 403, not 401, for a wrong password, so the test checks the actual behaviour.

## Known limitations

- The demo site is public and resets periodically, so occasional failures can come from other users' data.
- The date picker interaction depends on the calendar's current layout.

## Possible next steps

- CI with GitHub Actions
- Allure or ExtentReports reporting
- Parallel execution and a retry analyzer for flaky tests

## Author

J.P Thanuji Dilanka, BSc(Hons) in Software Engineering, NSBM Green University
[LinkedIn](https://www.linkedin.com/in/thanuji-dilanka-360318255/)

## License

MIT