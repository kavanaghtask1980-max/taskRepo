package tests.sanity;

import org.testng.annotations.Test;

import base.BaseTest;

public class JenkinsSanityTests extends BaseTest {

    @Test(priority = 1, groups = {"sanity"},
          description = "[JEN-SAN-001] Verify global search locates a dynamically created job and navigates to its project page")
    public void verifyGlobalSearchFindsDynamicJob() {
        String targetJob = app.uniqueJobName("sanity-search");

        try {
            app.api().createFreestyleJob(targetJob, "Ephemeral job for global search verification");
            app.login().openAndLoginIfNeeded("url");
            app.dashboard().search(targetJob);
            app.verify().titleContains(targetJob);
        } finally {
            app.api().deleteJob(targetJob);
        }
    }
}
