package tests.negative;

import org.testng.Assert;
import org.testng.annotations.Test;

import base.BaseTest;
import config.ConfigManager;

public class ConcurrencyAndSessionTests extends BaseTest {

    @Test(priority = 3, groups = {"regression", "negative"},
          description = "[JEN-CON-001] Concurrency: deleting a job via API while its configuration form is open in UI returns clean 404")
    public void verifyConcurrentDeleteDuringConfigurationEdit() {
        String targetJob = "concurrent-edit-target";
        String baseUrl = ConfigManager.getEnv("url");
        if (!baseUrl.endsWith("/")) {
            baseUrl += "/";
        }

        app.log("[Concurrency] Creating target job via API: " + targetJob);
        int createStatus = app.api().createFreestyleJob(targetJob, "Target job for concurrent deletion test");
        Assert.assertEquals(createStatus, 200, "Expected API job setup to return HTTP 200");

        app.log("[Concurrency] Opening configuration page in browser for: " + targetJob);
        app.driver.get(baseUrl + "job/" + targetJob + "/configure");
        app.waitForPageToLoad();
        app.verify().titleContains(targetJob);

        app.log("[Concurrency] Deleting '" + targetJob + "' via API while browser form remains open...");
        int deleteStatus = app.api().deleteJob(targetJob);
        Assert.assertTrue(deleteStatus == 200 || deleteStatus == 302,
                "Expected API delete to succeed with 200/302, got HTTP " + deleteStatus);

        app.log("[Concurrency] Submitting orphaned configuration form in browser -> verifying 404 response...");
        app.type("job_description_name", "Attempted save after job deletion");
        app.click("job_saveBtn_css");
        app.waitForPageToLoad();

        String pageSource = app.driver.getPageSource();
        String pageTitle = app.getPageTitle();
        app.log("[Concurrency] Post-submit page title => '" + pageTitle + "'");

        Assert.assertFalse(pageSource.contains("Oops! A problem occurred") || pageTitle.contains("500"),
                "Fault tolerance failure: submitting an orphaned form caused an HTTP 500 error");
        Assert.assertTrue(pageTitle.contains("404") || pageSource.contains("Not Found") || pageSource.contains("Error 404"),
                "Expected deleted job form submission to return 404 Not Found, got title: " + pageTitle);
        app.verify().jobDoesNotExistViaApi(targetJob);
    }

    @Test(priority = 4, groups = {"regression", "negative"},
          description = "[JEN-CON-002] Idempotency: back-to-back duplicate API create requests reject the second call with HTTP 400")
    public void verifyDuplicateCreateRequestIdempotency() {
        String raceJob = "idempotency-check-job";

        try {
            int firstStatus = app.api().createFreestyleJob(raceJob, "Initial creation request");
            Assert.assertEquals(firstStatus, 200, "Expected initial creation to return HTTP 200");

            int secondStatus = app.api().createFreestyleJob(raceJob, "Duplicate creation request");
            app.log("[Idempotency] Duplicate request status => HTTP " + secondStatus);
            Assert.assertEquals(secondStatus, 400,
                    "Expected duplicate creation request to be rejected with HTTP 400");
        } finally {
            app.api().deleteJob(raceJob);
        }
    }

    @Test(priority = 5, groups = {"regression", "negative"},
          description = "[JEN-CON-003] Session management: clearing active session cookies mid-session redirects to login")
    public void verifySessionCookieExpiryRedirectsToLogin() {
        app.navigate("url");
        app.log("[Session] Clearing active browser cookies to simulate session expiry...");
        app.driver.manage().deleteAllCookies();

        app.openNewItemPage();
        app.verify().titleContains("Sign in");

        app.navigate("url");
    }
}
