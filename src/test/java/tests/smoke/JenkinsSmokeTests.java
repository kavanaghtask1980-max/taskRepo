package tests.smoke;

import org.json.simple.JSONObject;
import org.testng.annotations.Test;

import base.BaseTest;
import data.JsonDataProvider;
import pages.DashboardPage;

public class JenkinsSmokeTests extends BaseTest {

    @Test(priority = 1, dataProvider = "seedJobData", dataProviderClass = JsonDataProvider.class,
          groups = {"smoke"},
          description = "[JEN-SMK-001] Verify Jenkins REST API health and baseline seeded jobs")
    public void verifyApiReadinessAndSeededJobs(JSONObject seedData) {
        app.verify().jobExistsViaApi((String) seedData.get("jobName"));
    }

    @Test(priority = 2, groups = {"smoke"},
          description = "[JEN-SMK-002] Verify authenticated Jenkins dashboard loads with core navigation")
    public void verifyDashboardAndPrimaryNavigation() {
        app.login().openAndLoginIfNeeded("url");
        app.verify().titleContains("Dashboard");
        app.verify().menuLinkVisible(DashboardPage.NEW_ITEM_LINK, "New Item");
        app.verify().menuLinkVisible(DashboardPage.MANAGE_JENKINS_LINK, "Manage Jenkins");
    }
}
