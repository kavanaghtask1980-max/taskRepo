package tests.smoke;

import org.testng.Assert;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.DashboardPage;

public class JenkinsSmokeTests extends BaseTest {

    @Test(priority = 1, groups = {"smoke"},
          description = "[JEN-SMK-001] Verify authenticated Jenkins REST API health and JSON endpoint readiness")
    public void verifyApiReadinessAndAuthentication() {
        int status = app.api().getAuthenticatedStatus("api/json");
        Assert.assertEquals(status, 200, "Expected authenticated GET /api/json to return HTTP 200");
    }

    @Test(priority = 2, groups = {"smoke"},
          description = "[JEN-SMK-002] Verify authenticated Jenkins dashboard loads with core navigation")
    public void verifyDashboardAndPrimaryNavigation() {
        app.login().openAndLoginIfNeeded("url");
        app.verify().titleContains("Dashboard");
        app.verify().menuLinkVisible(
            DashboardPage.NEW_ITEM_LINK, "New Item");
        app.verify().menuLinkVisible(DashboardPage.MANAGE_JENKINS_LINK, "Manage Jenkins");
    }
}
