package tests.regression;

import org.testng.Assert;
import org.testng.annotations.Test;

import base.BaseTest;

public class BuildExecutionTests extends BaseTest {

    @Test(priority = 1, groups = {"regression"},
          description = "[JEN-BLD-001] Trigger Freestyle build from Dashboard and verify live console output succeeds")
    public void verifyBuildTriggerAndConsoleSuccess() {
        String jobName = app.uniqueJobName("e2e-build");

        try {
            app.log("[Build] Creating Freestyle job for live build execution: " + jobName);
            app.jobConfig().createFreestyleJob(jobName, "Automated build execution & console verification");

            app.dashboard().open();
            app.verify().jobListedOnDashboard(jobName);

            app.log("[Build] Triggering Build Now from Dashboard for: " + jobName);
            app.dashboard().triggerBuildNowFromDashboard(jobName);

            boolean succeeded = app.build().waitForBuildCompletionAndVerifySuccess(jobName, 1, 30);
            Assert.assertTrue(succeeded, "Expected build #1 of '" + jobName + "' to finish with SUCCESS");

            app.build().openBuildSummary(jobName, 1);
            Assert.assertTrue(app.build().getBuildHeading().contains("#1"),
                    "Expected build summary heading to display #1");

            app.build().deleteCurrentBuild();
        } finally {
            app.api().deleteJob(jobName);
        }
    }
}
