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
        app.verify().titleContains("Configure System");
        String executors = app.manage().getExecutorCountValue();
        Assert.assertNotNull(executors, "Expected System Configuration executor count input to be present");

        app.manage().openToolsConfiguration();
        app.verify().titleContains("Tools");

        app.manage().openNodesAndClouds();
        app.verify().titleContains("Nodes");

        app.manage().openSystemInfo();
        app.verify().titleContains("System Information");
    }

    @Test(priority = 2, groups = {"sanity"},
          description = "[JEN-ADM-002] Verify People directory and User Profile security pages for active admin")
    public void verifyPeopleAndUserProfilePages() {
        String activeUser = ConfigManager.getEnv("jenkinsUser");

        app.userProfile().openPeopleDirectory();
        app.verify().titleContains("People");
        Assert.assertTrue(app.userProfile().isUserListedInPeople(activeUser),
                "Expected active admin user '" + activeUser + "' to appear in People directory");

        app.userProfile().openUserSecurity(activeUser);
        app.verify().titleContains(activeUser);
    }

    @Test(priority = 3, groups = {"sanity"},
          description = "[JEN-ADM-003] Verify Dashboard Build Queue and Executor status panels are rendered")
    public void verifyDashboardExecutorAndQueueWidgets() {
        app.dashboard().open();
        Assert.assertTrue(app.dashboard().isBuildQueueVisible(), "Expected Build Queue panel on Dashboard");
        Assert.assertTrue(app.dashboard().isExecutorsPanelVisible(), "Expected Build Executor Status panel on Dashboard");
    }
}
