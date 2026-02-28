package com.insider.tests;

import com.insider.base.BaseTest;
import com.insider.pages.CareersPage;
import com.insider.pages.HomePage;
import com.insider.pages.QAPositionsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class QACareersTest extends BaseTest {

    @Test
    public void verifyQaJobsFlow_EndToEnd() {

        // HOME PAGE
        HomePage homePage = new HomePage(driver);
        homePage.openHomePage();
        homePage.acceptCookiesIfPresent();
        homePage.closePopupIfPresent();

        Assert.assertTrue(homePage.isHomePageLoaded(),
                "Home page main blocks are not loaded");

        // CAREERS PAGE
        CareersPage careersPage = new CareersPage(driver);
        careersPage.openCareersPage();
        homePage.acceptCookiesIfPresent();
        homePage.closePopupIfPresent();

        careersPage.clickSeeAllQaJobs();

        // QA POSITIONS PAGE
        QAPositionsPage qaPositionsPage = new QAPositionsPage(driver);

        // Sometimes cookie or popup appears after navigation
        homePage.acceptCookiesIfPresent();
        homePage.closePopupIfPresent();

        int beforeCount = qaPositionsPage.getJobCards().size();

        qaPositionsPage.filterByLocation("Istanbul, Turkiye");
        qaPositionsPage.filterByDepartment("Quality Assurance");
        qaPositionsPage.waitForJobListToRefresh(beforeCount);

        Assert.assertFalse(qaPositionsPage.getJobCards().isEmpty(), "QA job list is empty after filtering");

        qaPositionsPage.assertAllJobsMatch("Quality Assurance", "Istanbul, Turkiye");
        qaPositionsPage.assertAllViewRoleLinksAreLever();
        qaPositionsPage.clickFirstViewRoleAndVerifyLever();
    }
}