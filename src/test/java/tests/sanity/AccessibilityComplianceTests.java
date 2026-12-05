package tests.sanity;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import base.BaseTest;
import config.ConfigManager;

public class AccessibilityComplianceTests extends BaseTest {

    @DataProvider(name = "wcagCoreScreens")
    public Object[][] wcagCoreScreens() {
        String activeUser = ConfigManager.getEnv("jenkinsUser");
        return new Object[][] {
            { "Authenticated Dashboard",     "" },
            { "New Item Creation Form",      "view/all/newJob" },
            { "Manage Jenkins Admin Hub",    "manage" },
            { "System Configuration Screen", "manage/configure" },
            { "Tools Configuration Screen",  "manage/configureTools" },
            { "Nodes & Executors Screen",    "manage/computer/" },
            { "People Directory",            "asynchPeople/" },
            { "User Security & API Tokens",  "user/" + activeUser + "/security/" }
        };
    }

    @Test(priority = 1, dataProvider = "wcagCoreScreens", groups = {"sanity", "a11y"},
          description = "[JEN-A11Y-001] Full-site WCAG 2.1 AA, semantic landmark, and 200% zoom reflow audit")
    public void verifyCoreScreenWcagCompliance(String screenLabel, String relativeRoute) {
        app.dashboard().openRoute(relativeRoute);

        app.audit().wcag21AA(screenLabel);
        app.audit().semanticLandmarksPresent(screenLabel);
        app.audit().noHorizontalOverflowAtZoom(screenLabel);
        app.assertAll();
    }

    @Test(priority = 2, groups = {"sanity", "a11y"},
          description = "[JEN-A11Y-002] Verify Dashboard keyboard Tab focus progression and New Item input label association")
    public void verifyKeyboardAndFormInputAccessibility() {
        app.dashboard().open();
        app.audit().keyboardTabNavigation("Jenkins Authenticated Dashboard");

        app.newItem().open();
        app.audit().inputHasAccessibleLabel("name", "Jenkins New Item Creation Form");
        app.assertAll();
    }

    @Test(priority = 3, groups = {"sanity", "a11y"},
          description = "[JEN-A11Y-003] Verify Project Job Status & Configure views pass WCAG 2.1 AA audit")
    public void verifyProjectJobViewsAccessibility() {
        String probeJob = app.uniqueJobName("a11y-project");

        try {
            app.api().createFreestyleJob(probeJob, "Ephemeral job for WCAG project view audit");

            app.dashboard().open();
            app.dashboard().search(probeJob);
            app.audit().wcag21AA("Jenkins Project Status Page");
            app.audit().semanticLandmarksPresent("Jenkins Project Status Page");

            app.jobConfig().openJobConfigurePage(probeJob);
            app.audit().wcag21AA("Jenkins Project Configure Page");
            app.audit().semanticLandmarksPresent("Jenkins Project Configure Page");
            app.assertAll();
        } finally {
            app.api().deleteJob(probeJob);
        }
    }
}
