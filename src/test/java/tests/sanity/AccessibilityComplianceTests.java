package tests.sanity;

import org.testng.annotations.Test;

import base.BaseTest;

public class AccessibilityComplianceTests extends BaseTest {

    @Test(priority = 1, groups = {"sanity", "a11y"},
          description = "[JEN-A11Y-001] Verify Dashboard passes WCAG 2.1 AA scan, landmarks, keyboard Tab, and 200% zoom reflow")
    public void verifyDashboardAccessibilityAndKeyboardSupport() {
        app.login().openAndLoginIfNeeded("url");
        app.audit().wcag21AA("Jenkins Authenticated Dashboard");
        app.audit().semanticLandmarksPresent("Jenkins Authenticated Dashboard");
        app.audit().keyboardTabNavigation("Jenkins Authenticated Dashboard");
        app.audit().noHorizontalOverflowAtZoom("Jenkins Authenticated Dashboard");
        app.assertAll();
    }

    @Test(priority = 2, groups = {"sanity", "a11y"},
          description = "[JEN-A11Y-002] Verify New Item form passes WCAG 2.1 AA scan and input label association")
    public void verifyNewItemFormAccessibility() {
        app.newItem().open();
        app.audit().wcag21AA("Jenkins New Item Creation Form");
        app.audit().inputHasAccessibleLabel("name", "Jenkins New Item Creation Form");
        app.assertAll();
    }

    @Test(priority = 3, groups = {"sanity", "a11y"},
          description = "[JEN-A11Y-003] Verify Project Job Status page passes WCAG 2.1 AA and landmark checks")
    public void verifyProjectJobPageAccessibility() {
        String probeJob = app.uniqueJobName("a11y-project");

        try {
            app.api().createFreestyleJob(probeJob, "Ephemeral job for WCAG project view audit");
            app.login().openAndLoginIfNeeded("url");
            app.dashboard().search(probeJob);
            app.audit().wcag21AA("Jenkins Project Status Page");
            app.audit().semanticLandmarksPresent("Jenkins Project Status Page");
            app.assertAll();
        } finally {
            app.api().deleteJob(probeJob);
        }
    }
}
