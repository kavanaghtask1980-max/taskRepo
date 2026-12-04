package tests.regression;

import org.json.simple.JSONObject;
import org.testng.SkipException;
import org.testng.annotations.Test;

import base.BaseTest;
import data.JsonDataProvider;

public class CiJobProvisioningTests extends BaseTest {

    @Test(
        priority = 2,
        groups = {"regression"},
        dataProvider = "ciJobData",
        dataProviderClass = JsonDataProvider.class,
        description = "[JEN-REG-002] Reset Jenkins to clean state and provision full CI Freestyle build job via UI"
    )
    public void verifyFullCiBuildJobProvisioning(JSONObject data) {
        if (System.getenv("BUILD_NUMBER") != null) {
            throw new SkipException("Skipping destructive vanilla wipe inside active Jenkins CI build");
        }

        String testName = (String) data.get("testName");
        String jobName = (String) data.get("jobName");
        String description = (String) data.get("description");
        String gitUrl = (String) data.get("gitUrl");
        String branch = (String) data.get("branch");
        String pollSchedule = (String) data.get("pollSchedule");
        String pomPath = (String) data.get("pomPath");
        String mavenGoals = (String) data.get("mavenGoals");
        String artifactPattern = (String) data.get("artifactPattern");

        app.log("[Regression] Executing dataset [" + testName + "] -> Provisioning CI job: " + jobName);
        int wiped = app.api().wipeAllJobs();
        app.log("[Regression] Vanilla reset complete. Removed " + wiped + " existing jobs.");

        app.login().openAndLoginIfNeeded("url");

        app.jobConfig().createConfiguredCiJob(
                jobName, description, gitUrl, branch, pollSchedule, pomPath, mavenGoals, artifactPattern
        );

        app.verify().titleContains(jobName);
        app.verify().jobExistsViaApi(jobName);
    }
}
