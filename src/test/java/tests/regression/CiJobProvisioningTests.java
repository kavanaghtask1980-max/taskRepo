package tests.regression;

import org.json.simple.JSONObject;
import org.testng.annotations.Test;

import base.BaseTest;
import data.JsonDataProvider;

public class CiJobProvisioningTests extends BaseTest {

    @Test(
        priority = 2,
        groups = {"regression"},
        dataProvider = "ciJobData",
        dataProviderClass = JsonDataProvider.class,
        description = "[JEN-REG-002] Provision full CI Freestyle job variations (Git SCM, Poll SCM, Maven, Artifacts) and clean up"
    )
    public void verifyFullCiBuildJobProvisioning(JSONObject data) {
        String testName = (String) data.get("testName");
        String baseJobName = (String) data.get("jobName");
        String dynamicJobName = app.uniqueJobName(baseJobName);
        String description = (String) data.get("description");
        String gitUrl = (String) data.get("gitUrl");
        String branch = (String) data.get("branch");
        String pollSchedule = (String) data.get("pollSchedule");
        String pomPath = (String) data.get("pomPath");
        String mavenGoals = (String) data.get("mavenGoals");
        String artifactPattern = (String) data.get("artifactPattern");

        try {
            app.log("[Regression] Executing dataset [" + testName + "] -> Provisioning CI job: " + dynamicJobName);

            app.jobConfig().createConfiguredCiJob(
                    dynamicJobName, description, gitUrl, branch, pollSchedule, pomPath, mavenGoals, artifactPattern
            );

            app.verify().titleContains(dynamicJobName);
            app.verify().jobExistsViaApi(dynamicJobName);
        } finally {
            app.api().deleteJob(dynamicJobName);
        }
    }
}
