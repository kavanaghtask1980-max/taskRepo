package tests.negative;

import org.testng.Assert;
import org.testng.annotations.Test;

import api.JenkinsApiClient;
import base.BaseTest;
import config.ConfigManager;

public class ConcurrencyAndSessionTests extends BaseTest {

    @Test(priority = 1, groups = {"negative"},
          description = "Concurrency: deleting a job via API while its configuration form is open in UI returns clean 404")
    public void verifyConcurrentDeleteDuringConfigurationEdit() {
        JenkinsApiClient api = new JenkinsApiClient();
        String targetJob = "concurrent-edit-target";
        String baseUrl = ConfigManager.getEnv("url");
        if (!baseUrl.endsWith("/")) {
            baseUrl += "/";
        }

         app.log("[Concurrency] Creating target job via API: " + targetJob);
        int createStatus = api.createFreestyleJobViaApi(targetJob, "Target job for concurrent deletion test");
        Assert.assertEquals(createStatus, 200, "Expected API job setup to return HTTP 200");

        app.log("[Concurrency] Opening configuration page in browser for: " + targetJob);
        app.driver.get(baseUrl + "job/" + targetJob + "/configure");
        app.waitForPageToLoad();
        Assert.assertTrue(app.getPageTitle().contains(targetJob),
                "Expected browser to be on Configure page for " + targetJob);

        app.log("[Concurrency] Deleting '" + targetJob + "' via API while browser form remains open...");
        int deleteStatus = api.deleteJob(targetJob);
        app.log("[Concurrency] API delete status => HTTP " + deleteStatus);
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
        Assert.assertFalse(api.getAllJobNames().contains(targetJob),
                "Data integrity failure: deleted job should not be recreated on orphaned form submit");
    }

    @Test(priority = 2, groups = {"negative"},
          description = "Idempotency: back-to-back duplicate API create requests reject the second call with HTTP 400")
    public void verifyDuplicateCreateRequestIdempotency() {
        JenkinsApiClient api = new JenkinsApiClient();
        String raceJob = "idempotency-check-job";

        try {
            app.log("[Idempotency] Sending initial POST /createItem for: " + raceJob);
            int firstStatus = api.createFreestyleJobViaApi(raceJob, "Initial creation request");
            Assert.assertEquals(firstStatus, 200, "Expected initial creation to return HTTP 200");

            app.log("[Idempotency] Sending immediate duplicate POST /createItem for: " + raceJob);
            int secondStatus = api.createFreestyleJobViaApi(raceJob, "Duplicate creation request");
            app.log("[Idempotency] Duplicate request status => HTTP " + secondStatus);
            Assert.assertEquals(secondStatus, 400,
                    "Expected duplicate creation request to be rejected with HTTP 400");
        } finally {
            api.deleteJob(raceJob);
        }
    }

    @Test(priority = 3, groups = {"negative"},
          description = "Session management: clearing active session cookies mid-session redirects to login")
    public void verifySessionCookieExpiryRedirectsToLogin() {
        app.navigate("url");
        app.log("[Session] Clearing active browser cookies to simulate session expiry...");
        app.driver.manage().deleteAllCookies();

        app.log("[Session] Navigating to protected New Item page after cookie removal...");
        app.openNewItemPage();
        String postExpiryTitle = app.getPageTitle();
        app.log("[Session] Redirected page title => '" + postExpiryTitle + "'");

        Assert.assertTrue(postExpiryTitle.contains("Sign in"),
                "Security failure: expected expired session to redirect to Sign in page, got: " + postExpiryTitle);

        app.navigate("url");
    }
}
