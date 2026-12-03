package tests.negative;

import org.testng.Assert;
import org.testng.annotations.Test;

import api.JenkinsApiClient;
import base.BaseTest;
import config.ConfigManager;

public class ChaosResilienceTests extends BaseTest {

    @Test(priority = 1, groups = {"negative"},
          description = "Chaos 1 (Carpet Pull): concurrent backend API deletion while UI user edits job configuration returns clean 404")
    public void verifyConcurrentApiDeleteDuringUiEdit() {
        JenkinsApiClient api = new JenkinsApiClient();
        String targetJob = "carpet-pull-race-job";
        String baseUrl = ConfigManager.getEnv("url");
        if (!baseUrl.endsWith("/")) {
            baseUrl += "/";
        }

        app.log("[Chaos 1 - Step 1/4] Provisioning target job via REST API: " + targetJob);
        int createStatus = api.createFreestyleJobViaApi(targetJob, "Initial job before concurrent carpet pull");
        Assert.assertEquals(createStatus, 200, "Expected API job setup to return HTTP 200");

        app.log("[Chaos 1 - Step 2/4] Opening live Configure screen in browser for: " + targetJob);
        app.driver.get(baseUrl + "job/" + targetJob + "/configure");
        app.waitForPageToLoad();
        Assert.assertTrue(app.getPageTitle().contains(targetJob),
                "Expected browser to be on Configure page for " + targetJob);

        app.log("[Chaos 1 - Step 3/4] CARPET PULL -> Deleting '" + targetJob + "' via REST API while browser holds open form...");
        int deleteStatus = api.deleteJob(targetJob);
        app.log("[Chaos 1 - Step 3/4] Backend API deletion completed => HTTP " + deleteStatus);
        Assert.assertTrue(deleteStatus == 200 || deleteStatus == 302,
                "Expected API delete to succeed with 200/302, got HTTP " + deleteStatus);

        app.log("[Chaos 1 - Step 4/4] Submitting orphaned Configure form in browser -> verifying graceful 404 handling...");
        app.type("job_description_name", "Attempted save after backend entity vanished");
        app.click("job_saveBtn_css");
        app.waitForPageToLoad();

        String pageSource = app.driver.getPageSource();
        String pageTitle = app.getPageTitle();
        app.log("[Chaos 1 - Step 4/4] Post-submit page title => '" + pageTitle + "'");

        Assert.assertFalse(pageSource.contains("Oops! A problem occurred") || pageTitle.contains("500"),
                "Resilience failure: submitting an orphaned form caused an unhandled HTTP 500 server crash!");
        Assert.assertTrue(pageTitle.contains("404") || pageSource.contains("Not Found") || pageSource.contains("Error 404"),
                "Expected Jenkins to handle vanished job gracefully with 404 Not Found, got title: " + pageTitle);
        Assert.assertFalse(api.getAllJobNames().contains(targetJob),
                "Data integrity failure: deleted job should never reappear after orphaned form submit!");
    }

    @Test(priority = 2, groups = {"negative"},
          description = "Chaos 2 (Idempotency Race): duplicate back-to-back API create requests reject second call cleanly with HTTP 400")
    public void verifyDuplicateConcurrentCreateIdempotency() {
        JenkinsApiClient api = new JenkinsApiClient();
        String raceJob = "idempotency-race-job";

        try {
            app.log("[Chaos 2 - Step 1/2] Firing first POST /createItem for: " + raceJob);
            int firstStatus = api.createFreestyleJobViaApi(raceJob, "First creation request");
            Assert.assertEquals(firstStatus, 200, "Expected first creation to succeed with HTTP 200");

            app.log("[Chaos 2 - Step 2/2] Firing immediate duplicate POST /createItem for: " + raceJob);
            int secondStatus = api.createFreestyleJobViaApi(raceJob, "Duplicate race request");
            app.log("[Chaos 2 - Step 2/2] Duplicate request response => HTTP " + secondStatus + " (Expected: 400 Bad Request)");
            Assert.assertEquals(secondStatus, 400,
                    "Expected duplicate back-to-back creation to be rejected cleanly with HTTP 400");
        } finally {
            api.deleteJob(raceJob);
        }
    }

    @Test(priority = 3, groups = {"negative"},
          description = "Chaos 3 (Session Revocation): deleting active JSESSIONID cookie mid-session forces immediate re-authentication")
    public void verifyMidSessionCookieInvalidationForcesLogin() {
        app.navigate("url");
        app.log("[Chaos 3 - Step 1/2] Revoking active browser JSESSIONID cookie mid-session...");
        app.driver.manage().deleteAllCookies();

        app.log("[Chaos 3 - Step 2/2] Attempting protected New Item navigation with invalidated session...");
        app.openNewItemPage();
        String postRevokeTitle = app.getPageTitle();
        app.log("[Chaos 3 - Step 2/2] Redirected page title => '" + postRevokeTitle + "'");

        Assert.assertTrue(postRevokeTitle.contains("Sign in"),
                "Security failure: expected invalidated session to redirect to Sign in page, got: " + postRevokeTitle);

        // Restore authenticated session cleanly for any downstream tests
        app.navigate("url");
    }
}
