package tests.sanity;

import org.json.simple.JSONObject;
import org.testng.annotations.Test;

import base.BaseTest;
import data.JsonDataProvider;

public class JenkinsSanityTests extends BaseTest {

    @Test(priority = 1, dataProvider = "seedJobData", dataProviderClass = JsonDataProvider.class,
          groups = {"sanity"},
          description = "[JEN-SAN-001] Verify global search locates seeded job and navigates to its project page")
    public void verifyGlobalSearchFindsSeededJob(JSONObject seedData) {
        String targetJob = (String) seedData.get("jobName");

        app.login().openAndLoginIfNeeded("url");
        app.dashboard().search(targetJob);
        app.verify().titleContains(targetJob);
    }
}
