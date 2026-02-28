package com.insider.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class HomePage {

    private final WebDriver driver;

    // Main blocks
    private final By mainSections = By.cssSelector("section");

    // Cookie buttons
    private final By acceptAllCookiesBtn = By.id("wt-cli-accept-all-btn");
    private final By acceptCookiesBtn = By.id("wt-cli-accept-btn");
    private final By cookieBannerRoot = By.id("cookie-law-info-bar");

    // Popup close
    private final By popupCloseButton = By.cssSelector("div[id^='close-button-']");

    public HomePage(WebDriver driver) {
        this.driver = driver;
    }

    public void openHomePage() {
        driver.get("https://insiderone.com/");
    }

    public void acceptCookiesIfPresent() {
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(6));

        // If no cookie button, do nothing
        if (driver.findElements(acceptAllCookiesBtn).isEmpty() &&
                driver.findElements(acceptCookiesBtn).isEmpty()) {
            return;
        }

        try {
            By target = !driver.findElements(acceptAllCookiesBtn).isEmpty()
                    ? acceptAllCookiesBtn
                    : acceptCookiesBtn;

            WebElement btn = shortWait.until(ExpectedConditions.presenceOfElementLocated(target));

            ((JavascriptExecutor) driver)
                    .executeScript("arguments[0].scrollIntoView({block:'center'});", btn);

            try {
                shortWait.until(ExpectedConditions.elementToBeClickable(btn));
                btn.click();
            } catch (WebDriverException e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
            }

            if (!driver.findElements(cookieBannerRoot).isEmpty()) {
                shortWait.until(ExpectedConditions.invisibilityOfElementLocated(cookieBannerRoot));
            }

        } catch (TimeoutException ignored) {

        }
    }

    public void closePopupIfPresent() {
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));

        if (driver.findElements(popupCloseButton).isEmpty()) {
            return;
        }

        try {
            WebElement closeBtn = shortWait.until(
                    ExpectedConditions.presenceOfElementLocated(popupCloseButton)
            );

            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", closeBtn);
            shortWait.until(ExpectedConditions.invisibilityOfElementLocated(popupCloseButton));

        } catch (TimeoutException ignored) {
        }
    }

    public boolean isHomePageLoaded() {
        return !driver.findElements(mainSections).isEmpty();
    }
}