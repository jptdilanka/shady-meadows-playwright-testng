# Test Plan: Shady Meadows B&B

| | |
|---|---|
| **Project** | Shady Meadows B&B test automation |
| **Application under test** | Restful-booker Platform demo: https://automationintesting.online/ |
| **Author** | <Your name> |
| **Version / date** | 1.0 / 5 December 2026 |
| **Status** | Executed: 17 of 17 automated tests passing |

## 1. Introduction

### 1.1 Purpose
This plan describes how the Shady Meadows B&B demo application is tested: what is tested, how, with which tools, and when testing is considered complete.

### 1.2 Application overview
Shady Meadows B&B is a fictional bed-and-breakfast booking site built for practising test automation. It has three parts:
- a **public site** where guests view rooms, book a room and send a contact message
- an **admin panel** where staff log in and manage rooms
- a **REST API** behind both

The site is public and shared, so other users' activity can affect the data it holds.

## 2. Objectives

1. Verify the main user journeys work: contact, booking and admin.
2. Verify the system rejects invalid input with clear validation errors.
3. Verify key API endpoints return correct status codes and data.
4. Build a maintainable automated regression suite that can be re-run on demand.

## 3. Scope

### 3.1 In scope
| Area | Features |
|------|----------|
| Contact form | Valid submission, empty submission, invalid email, phone, subject and message |
| Booking | Reserve a room with valid details, reserve with missing details |
| Admin panel | Valid and invalid login, create a room, create a room with missing details |
| REST API | `GET /api/room`, `POST /api/auth/login`, `POST /api/message` |

### 3.2 Out of scope
- Performance, load and security testing
- Accessibility and visual/layout testing
- Mobile browsers and responsive design
- Admin features not covered above (editing or deleting rooms, reading messages, branding settings)
- Email delivery or any back-end behaviour not visible through the UI or API

## 4. Test approach

### 4.1 Test levels and types
- **UI functional tests:** end-to-end through a real browser (positive and negative scenarios).
- **API tests:** direct HTTP calls, no browser.
- **Data-driven tests:** one test method runs against multiple input sets (contact form validation).
- **Negative testing:** invalid and missing input for every form.
- **Bug reproduction tests:** a separate suite (testng-bugs.xml) that asserts correct behaviour for defects found manually. It is expected to fail while those defects are open.

### 4.2 Automation design
- **Page Object Model:** each page has a class holding its locators and actions, so tests read as plain steps.
- **Isolation:** each test gets a fresh browser context, so no cookies or login carry over.
- **Waiting strategy:** Playwright auto-waits and explicit waits, never fixed sleeps.
- **Evidence:** a full-page screenshot is saved on every UI test failure.
- **Flakiness handling:** the booking test picks a random date and retries with a new date if the date is already taken.
- **Configuration:** browser, headless mode and slow motion are set from the command line.

### 4.3 Test design techniques
Equivalence partitioning and boundary checks for field lengths (for example phone numbers shorter than 11 digits), plus error guessing for empty and malformed input.

## 5. Test environment and tools

| Item | Detail |
|------|--------|
| Operating system | Windows |
| Browser | Google Chrome (Firefox, WebKit and Chromium supported) |
| Language / runtime | Java 17 |
| Automation library | Playwright for Java 1.49.0 |
| Test runner | TestNG 7.10.2 |
| Build tool | Maven (Surefire 3.2.5) |
| Source control | Git and GitHub |
| Reports | TestNG/Surefire HTML report, failure screenshots |
| Test data | Dummy data only (`@example.com` addresses, dummy phone numbers); the demo site's public admin account |

## 6. Test deliverables

- Automated test suite (this repository)
- Test plan (this document)
- Test case list (`docs/test-cases.md`)
- Execution report (`target/surefire-reports/index.html`, screenshot in `docs/`)
- Failure screenshots (`target/screenshots/`)
- Bug report

## 7. Entry and exit criteria

**Entry criteria**
- JDK 17, Maven and Chrome are installed and the project builds (`mvn clean test` compiles).
- The demo site is reachable.
- Test accounts and test data are available.

**Exit criteria**
- All planned test cases have been executed.
- All high-priority tests pass; any failure is explained and logged.
- No unresolved defects in the in-scope features, or open ones are documented with severity.
- The execution report is saved.

## 8. Test cases summary

17 automated tests. Full detail (steps, data, expected results) is in `docs/test-cases.md`.

| Area | Test IDs | Count |
|------|----------|-------|
| Contact form | TC-C01, TC-C02, TC-C03 (4 data sets) | 6 |
| Booking | TC-B01, TC-B02 | 2 |
| Admin | TC-A01 to TC-A04 | 4 |
| API | TC-API01 to TC-API05 | 5 |
| **Total** | | **17** |
| **Bug reproduction tests: 12 (9 distinct bugs)** |

## 9. Risks and mitigations

| Risk | Likelihood | Mitigation |
|------|-----------|------------|
| Shared demo site: other users' bookings take the chosen dates | High | Random dates, retry with a new date, no assertions on exact record counts |
| Site data resets periodically | Medium | Tests create their own data and do not depend on existing data |
| UI changes break locators | Medium | Locators centralised in Page Objects, found with Playwright codegen |
| Public site downtime or slow response | Low | Reasonable timeouts (15 s), rerun when the site is back |
| Date picker (calendar) layout changes | Medium | Date selection isolated in one method (`selectRandomDate`) |
| Validation messages change wording | Medium | Error assertions check for keywords or non-empty errors, not exact text |

## 10. Findings during test development

These are observations made while building the suite, not confirmed defects.

| Finding | Action taken |
|---------|--------------|
| The API returns **403** (not the more common 401) for a wrong password | The test asserts the observed behaviour (403) |
| The text "Logout" was visible on the page even when not logged in, so it is not a reliable login signal | Login success is checked by the login form disappearing |
| A 10-digit phone number is rejected; the site requires 11 to 21 characters | see BUG-008 in bug-reports.md |

## 11. Execution results

| Run date | Tests | Passed | Failed | Notes |
|----------|-------|--------|--------|-------|
| 4 Dec 2026 | 17 | 17 | 0 | Chrome, Windows, `mvn clean test` |
| 5 Dec 2026 | Bug reproduction (`testng-bugs.xml`) | 12 | 0 | 12 | Every failure reproduces a defect: 9 distinct bugs (BUG-007, 008, 009, 010, 011, 012, 013, 014, 024). Failures are expected while the defects are open. |

## 12. Possible future work

- Continuous integration with GitHub Actions
- Allure or ExtentReports reporting
- Parallel execution and a retry analyzer
- Coverage for room editing and deletion, messages and cross-browser runs
