package tests.regression;

import org.json.simple.JSONObject;
import org.testng.annotations.Test;

import base.BaseTest;
import data.JsonDataProvider;

public class JobLifecycleTests extends BaseTest {

    @Test(
        priority = 1,
        groups = {"regression"},
        dataProvider = "jenkinsJobData",
        dataProviderClass = JsonDataProvider.class,
        description = "[JEN-REG-001] Data-driven E2E Freestyle job creation, verification, and deletion"
    )
    public void verifyFreestyleJobLifecycle(JSONObject data) {
        String testName = (String) data.get("testName");
        String jobPrefix = (String) data.get("jobPrefix");
        String description = (String) data.get("description");
        String dynamicJobName = jobPrefix + "-" + System.currentTimeMillis();

        app.log("[Regression] Executing dataset [" + testName + "] -> Job: " + dynamicJobName);

        app.jobConfig().createFreestyleJob(dynamicJobName, description);
        app.verify().titleContains(dynamicJobName);
        app.verify().jobExistsViaApi(dynamicJobName);

        app.jobConfig().deleteCurrentJob();
        app.verify().jobNotListedOnDashboard(dynamicJobName);
        app.verify().jobDoesNotExistViaApi(dynamicJobName);
    }
}
