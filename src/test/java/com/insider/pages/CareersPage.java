package com.insider.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CareersPage {

    private final WebDriver driver;

    private final By seeAllQaJobsButton =
            By.xpath("//a[contains(text(),'See all QA jobs')]");

    public CareersPage(WebDriver driver) {
        this.driver = driver;
    }

    public void openCareersPage() {
        driver.get("https://insiderone.com/careers/quality-assurance/");
    }

    public void clickSeeAllQaJobs() {
        driver.findElement(seeAllQaJobsButton).click();
    }
}