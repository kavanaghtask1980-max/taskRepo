package tests.sanity;

import org.testng.Assert;
import org.testng.annotations.Test;

import base.BaseTest;
import config.ConfigManager;

public class AdminAndUserManagementTests extends BaseTest {

    @Test(priority = 1, groups = {"sanity"},
          description = "[JEN-ADM-001] Verify Manage Jenkins hub and core admin configuration screens load cleanly")
    public void verifyManageJenkinsAdminSections() {
        app.manage().open();
        app.verify().titleContains("Manage Jenkins");

        app.manage().openSystemConfiguration();
        app.verify().titleContains("System");
        Assert.assertTrue(app.driver.getCurrentUrl().contains("manage/configure"),
                "Expected URL to point to manage/configure");

        app.manage().openToolsConfiguration();
        app.verify().titleContains("Tools");

        app.manage().openNodesAndClouds();
        app.verify().titleContains("Nodes");

        app.manage().openSystemInfo();
        app.verify().titleContains("System Information");
    }

    @Test(priority = 2, groups = {"sanity"},
          description = "[JEN-ADM-002] Verify People directory, User Profile, and Security pages for active admin")
    public void verifyPeopleAndUserProfilePages() {
        String activeUser = ConfigManager.getEnv("jenkinsUser");

        app.userProfile().openPeopleDirectory();
        app.verify().titleContains("People");

        app.userProfile().openUserProfile(activeUser);
        Assert.assertTrue(app.driver.getCurrentUrl().contains("/user/" + activeUser),
                "Expected User Profile URL to contain /user/" + activeUser);

        app.userProfile().openUserSecurity(activeUser);
        app.verify().titleContains("Security");
    }

    @Test(priority = 3, groups = {"sanity"},
          description = "[JEN-ADM-003] Verify Dashboard Build Queue and Executor status panels are rendered")
    public void verifyDashboardExecutorAndQueueWidgets() {
        app.dashboard().open();
        Assert.assertTrue(app.dashboard().isBuildQueueVisible(), "Expected Build Queue panel on Dashboard");
        Assert.assertTrue(app.dashboard().isExecutorsPanelVisible(), "Expected Build Executor Status panel on Dashboard");
    }
}
