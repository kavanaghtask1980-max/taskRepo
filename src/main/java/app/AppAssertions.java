package app;

import org.openqa.selenium.By;
import org.testng.Assert;

import base.BaseEngine;
import pages.DashboardPage;

public class AppAssertions {

    private final BaseEngine engine;
    private final DashboardPage dashboardPage;
    private final ApiActions apiActions;

    public AppAssertions(BaseEngine engine, DashboardPage dashboardPage, ApiActions apiActions) {
        this.engine = engine;
        this.dashboardPage = dashboardPage;
        this.apiActions = apiActions;
    }

    public void jobExistsViaApi(String jobName) {
        engine.log("[Verify] Checking via REST API that job exists: " + jobName);
        Assert.assertTrue(
                apiActions.getJobNames().contains(jobName),
                "Expected job '" + jobName + "' to exist via REST API"
        );
    }

    public void jobDoesNotExistViaApi(String jobName) {
        engine.log("[Verify] Checking via REST API that job is absent: " + jobName);
        Assert.assertFalse(
                apiActions.getJobNames().contains(jobName),
                "Expected job '" + jobName + "' to not exist via REST API"
        );
    }

    public void titleContains(String expectedFragment) {
        String actualTitle = engine.driver.getTitle();
        engine.log("[Verify] Checking page title contains '" + expectedFragment + "' (Actual: '" + actualTitle + "')");
        Assert.assertTrue(
                actualTitle != null && actualTitle.contains(expectedFragment),
                "Expected page title to contain '" + expectedFragment + "', but got: '" + actualTitle + "'"
        );
    }

    public void menuLinkVisible(By linkLocator, String linkLabel) {
        engine.log("[Verify] Checking navigation link is visible: " + linkLabel);
        Assert.assertTrue(
                dashboardPage.isMenuLinkDisplayed(linkLocator),
                "Expected navigation link '" + linkLabel + "' to be visible"
        );
    }

    public void jobListedOnDashboard(String jobName) {
        engine.log("[Verify] Checking job is listed on Dashboard: " + jobName);
        Assert.assertTrue(
                dashboardPage.isJobListed(jobName),
                "Expected job '" + jobName + "' to be listed on Jenkins Dashboard"
        );
    }

    public void jobNotListedOnDashboard(String jobName) {
        engine.log("[Verify] Checking job is removed from Dashboard: " + jobName);
        Assert.assertFalse(
                dashboardPage.isJobListed(jobName),
                "Expected job '" + jobName + "' to be removed from Jenkins Dashboard"
        );
    }
}
