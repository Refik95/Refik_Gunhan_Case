package com.insider.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class QAPositionsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Filters
    private final By locationDropdown = By.id("filter-by-location");
    private final By departmentDropdown = By.id("filter-by-department");

    // Cards
    private final By jobCards = By.cssSelector(".position-list-item");

    // Inside card
    private final By titleInCard = By.cssSelector("p.position-title");
    private final By departmentInCard = By.cssSelector("span.position-department");
    private final By locationInCard = By.cssSelector("div.position-location");
    private final By viewRoleInCard = By.xpath(".//a[normalize-space()='View Role' or contains(normalize-space(.),'View Role')]");

    public QAPositionsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    //Wait helpers
    private void waitForPageToBeReady() {
        wait.until((ExpectedCondition<Boolean>) d ->
                ((JavascriptExecutor) d).executeScript("return document.readyState").equals("complete")
        );
    }

    private void waitForSelectOptionsToLoad(By selectLocator) {
        waitForPageToBeReady();
        wait.until(ExpectedConditions.visibilityOfElementLocated(selectLocator));
        wait.until(d -> new Select(d.findElement(selectLocator)).getOptions().size() > 1);
    }

    public List<WebElement> getJobCards() {
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(jobCards, 0));
        return driver.findElements(jobCards);
    }

    public void waitForJobListToRefresh(int previousCount) {
        waitForPageToBeReady();
        wait.until(d -> d.findElements(jobCards).size() != previousCount);
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(jobCards, 0));
    }

    private String normalize(String s) {
        return s == null ? "" : s.replace("\n", " ").replace("\r", " ").trim();
    }

    //Filters
    public void filterByLocation(String location) {
        waitForSelectOptionsToLoad(locationDropdown);

        Select select = new Select(driver.findElement(locationDropdown));
        wait.until(d -> select.getOptions().stream()
                .anyMatch(o -> o.getText().trim().equalsIgnoreCase(location)));

        select.selectByVisibleText(location);
    }

    public void filterByDepartment(String department) {
        waitForSelectOptionsToLoad(departmentDropdown);

        Select select = new Select(driver.findElement(departmentDropdown));
        wait.until(d -> select.getOptions().stream()
                .anyMatch(o -> o.getText().trim().equalsIgnoreCase(department)));

        select.selectByVisibleText(department);
    }

    public void assertAllJobsMatch(String expectedDepartment, String expectedLocation) {
        List<WebElement> cards = getJobCards();

        for (int i = 0; i < cards.size(); i++) {
            WebElement card = cards.get(i);

            String title = normalize(card.findElement(titleInCard).getText());
            String dept = normalize(card.findElement(departmentInCard).getText());
            String loc = normalize(card.findElement(locationInCard).getText());

            // Title has either "Quality Assurance" OR "QA"
            boolean titleOk = title.contains(expectedDepartment) || title.matches(".*\\bQA\\b.*");
            boolean deptOk = dept.contains(expectedDepartment);
            boolean locOk = loc.contains(expectedLocation);

            if (!titleOk || !deptOk || !locOk) {
                throw new AssertionError(
                        "Job card #" + (i + 1) + " does not match expected values.\n" +
                                "Expected Department: " + expectedDepartment + "\n" +
                                "Expected Location: " + expectedLocation + "\n\n" +
                                "Actual Title: " + title + "\n" +
                                "Actual Department: " + dept + "\n" +
                                "Actual Location: " + loc
                );
            }
        }
    }

    public void assertAllViewRoleLinksAreLever() {
        List<WebElement> cards = getJobCards();

        for (int i = 0; i < cards.size(); i++) {
            WebElement card = cards.get(i);
            WebElement viewRole = card.findElement(viewRoleInCard);

            String href = viewRole.getAttribute("href");
            if (href == null || href.trim().isEmpty() || !href.contains("lever.co")) {
                throw new AssertionError(
                        "Job card #" + (i + 1) + " View Role link is not Lever.\n" +
                                "href=" + href
                );
            }
        }
    }

    public void clickFirstViewRoleAndVerifyLever() {
        List<WebElement> cards = getJobCards();
        WebElement first = cards.get(0);

        String originalWindow = driver.getWindowHandle();
        int windowsBefore = driver.getWindowHandles().size();

        WebElement viewRole = first.findElement(viewRoleInCard);

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", viewRole);
        try {
            viewRole.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", viewRole);
        }

        // If new tab opened, switch to it
        wait.until(d -> d.getWindowHandles().size() >= windowsBefore);
        if (driver.getWindowHandles().size() > windowsBefore) {
            for (String w : driver.getWindowHandles()) {
                if (!w.equals(originalWindow)) {
                    driver.switchTo().window(w);
                    break;
                }
            }
        }

        wait.until(d -> d.getCurrentUrl() != null && !d.getCurrentUrl().isEmpty());
        String url = driver.getCurrentUrl();

        if (!url.contains("lever.co")) {
            throw new AssertionError("View Role did not navigate to Lever. Current URL: " + url);
        }
    }
}