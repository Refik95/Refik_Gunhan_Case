# Insider QA Automation Case

This project automates the Insider QA job filtering scenario using:

- Java 17
- Selenium 4
- TestNG
- Maven
- Page Object Model (POM)

---

##  Test Scenario Covered

1. Open https://insiderone.com
2. Navigate to Careers page
3. Click “See All QA Jobs”
4. Filter:
    - Location: Istanbul, Turkiye
    - Department: Quality Assurance
5. Verify:
    - All job titles contain "Quality Assurance" or "QA"
    - Department contains "Quality Assurance"
    - Location contains "Istanbul, Turkiye"
6. Verify:
    - All "View Role" links point to Lever
    - Clicking the first "View Role" redirects to Lever application page

---

## Framework Design

- Page Object Model
- Explicit Wait strategy
- Dynamic job card validation
- Robust locator strategy (ID + CSS + XPath where appropriate)
- Popup & cookie handling implemented

---

## How to Run

### Using IntelliJ
Right click on:
`QACareersTest.java`
→ Run

### Using Maven

```bash
mvn clean test