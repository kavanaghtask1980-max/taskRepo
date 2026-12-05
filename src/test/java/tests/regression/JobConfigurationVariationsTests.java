package tests.regression;

import org.testng.Assert;
import org.testng.annotations.Test;

import base.BaseTest;

public class JobConfigurationVariationsTests extends BaseTest {

    @Test(priority = 1, groups = {"regression"},
          description = "[JEN-VAR-001] Provision Parameterized Freestyle job, verify Build with Parameters, and run build")
    public void verifyParameterizedJobConfigurationAndExecution() {
        String jobName = app.uniqueJobName("e2e-param-job");

        try {
            app.log("[E2E Variations] Creating parameterized job: " + jobName);
            app.jobConfig().createParameterizedFreestyleJob(
                    jobName,
                    "Automated parameterized build variation test",
                    "TARGET_ENV",
                    "staging",
                    "Target deployment environment"
            );

            app.verify().titleContains(jobName);
            Assert.assertTrue(app.jobConfig().isBuildWithParametersVisible(),
                    "Expected 'Build with Parameters' link to be visible on parameterized job");

            app.api().triggerParameterizedBuild(jobName, "TARGET_ENV", "staging");

            boolean succeeded = app.build().waitForBuildCompletionAndVerifySuccess(jobName, 1, 30);
            Assert.assertTrue(succeeded, "Expected parameterized build #1 to finish with SUCCESS");
        } finally {
            app.api().deleteJob(jobName);
        }
    }

    @Test(priority = 2, groups = {"regression"},
          description = "[JEN-VAR-002] Provision Cron-scheduled Freestyle job and verify persistence")
    public void verifyScheduledCronJobConfiguration() {
        String jobName = app.uniqueJobName("e2e-cron-job");

        try {
            app.log("[E2E Variations] Creating cron-scheduled job: " + jobName);
            app.jobConfig().createScheduledCronJob(
                    jobName,
                    "Automated nightly cron schedule verification",
                    "H 2 * * *"
            );

            app.verify().titleContains(jobName);
            app.verify().jobExistsViaApi(jobName);
        } finally {
            app.api().deleteJob(jobName);
        }
    }

    @Test(priority = 3, groups = {"regression"},
          description = "[JEN-VAR-003] Verify Project Disable and Re-Enable toggle workflow and warning banner")
    public void verifyProjectDisableAndEnableLifecycle() {
        String jobName = app.uniqueJobName("e2e-toggle-job");

        try {
            app.jobConfig().createFreestyleJob(jobName, "Job for disable/enable state transition test");
            app.verify().titleContains(jobName);

            app.log("[E2E Variations] Disabling project: " + jobName);
            app.jobConfig().toggleProjectEnabledState(jobName);
            Assert.assertTrue(app.jobConfig().isProjectDisabledBannerVisible(),
                    "Expected disabled warning banner to appear after disabling project");

            app.log("[E2E Variations] Re-enabling project: " + jobName);
            app.jobConfig().toggleProjectEnabledState(jobName);
            Assert.assertFalse(app.jobConfig().isProjectDisabledBannerVisible(),
                    "Expected disabled warning banner to disappear after re-enabling project");
        } finally {
            app.api().deleteJob(jobName);
        }
    }
}
