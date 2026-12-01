package tests.sanity;

import org.testng.annotations.Test;

import base.BaseTest;
import config.ConfigManager;

public class JenkinsSanityTests extends BaseTest {

    @Test(priority = 1, description = "Verify global search locates seeded job and navigates to its project page")
    public void verifyGlobalSearchFindsSeededJob() {
        String targetJob = ConfigManager.getEnv("seededSmokeJob");
        if (targetJob == null || targetJob.isBlank()) {
            targetJob = "seed-smoke-freestyle";
        }

        app.log("Running Sanity Check: Searching for pre-seeded job '" + targetJob + "'");
        app.searchJenkins(targetJob);

        String title = app.getPageTitle();
        app.log("Navigated job page title => " + title);
        app.softAssert.assertTrue(title.contains(targetJob),
                "Expected job page title to contain '" + targetJob + "', got: " + title);
        app.assertAll();
    }

    @Test(priority = 2, description = "Verify Jenkins Dashboard passes automated WCAG 2.1 AA accessibility checks")
    public void verifyDashboardAccessibilityWcagCompliance() {
        app.navigate("url");
        app.log("Running automated Deque Axe-Core WCAG 2.1 AA scan on Jenkins Dashboard");
        app.runAccessibilityAudit("Jenkins Authenticated Dashboard");
        app.assertAll();
    }
}
