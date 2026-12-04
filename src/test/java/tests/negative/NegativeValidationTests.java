package tests.negative;

import org.json.simple.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;

import base.BaseTest;
import data.JsonDataProvider;

public class NegativeValidationTests extends BaseTest {

    @Test(
        dataProvider = "negativeValidationData",
        dataProviderClass = JsonDataProvider.class,
        groups = {"sanity", "negative"},
        description = "[JEN-NEG-001] Full data-driven negative validation, XSS/SQLi neutralization, emoji, and multi-byte UTF-8 matrix"
    )
    public void verifyDataDrivenNegativeAndUtf8Matrix(JSONObject data) {
        executeValidationCase(data);
    }

    @Test(
        dataProvider = "negativeValidationSample",
        dataProviderClass = JsonDataProvider.class,
        groups = {"parallel-sample"},
        description = "[JEN-NEG-002] Stratified random 5-category sample across parallel browsers"
    )
    public void verifyStratifiedNegativeSample(JSONObject data) {
        executeValidationCase(data);
    }

    private void executeValidationCase(JSONObject data) {
        String category = (String) data.get("category");
        String label = (String) data.get("label");
        String jobName = (String) data.get("jobName");
        String expectedError = (String) data.get("expectedError");

        switch (category) {
            case "BOUNDARY_DISABLED" -> {
                app.log("[Negative] Boundary dataset [" + label + "] => '" + jobName + "'");
                app.newItem().open();
                app.newItem().enterNameAndSelectFreestyle(jobName);
                Assert.assertFalse(
                        app.newItem().isOkButtonEnabled(),
                        "Expected OK button to remain disabled for boundary input [" + label + "]"
                );
            }
            case "STATE_NO_TYPE" -> {
                app.log("[Negative] State transition dataset [" + label + "] => '" + jobName + "'");
                app.newItem().open();
                app.newItem().enterNameOnly(jobName);
                Assert.assertFalse(
                        app.newItem().isOkButtonEnabled(),
                        "Expected OK button to remain disabled when no project type is selected"
                );
            }
            case "INVALID_CHAR" -> {
                app.log("[Negative] Security/character dataset [" + label + "] => '" + jobName + "'");
                app.newItem().open();
                String actualError = app.newItem().enterNameSelectFreestyleAndGetError(jobName);
                Assert.assertTrue(
                        actualError.contains(expectedError),
                        "Expected validation error '" + expectedError + "' for [" + label + "], got: " + actualError
                );
                Assert.assertFalse(
                        app.newItem().isOkButtonEnabled(),
                        "Expected OK button to be disabled for invalid input [" + label + "]"
                );
            }
            case "EMOJI_ROUNDTRIP" -> executeUtf8RoundTrip(label, jobName + "-" + app.getBrowserName(), true);
            case "UTF8_ROUNDTRIP" -> executeUtf8RoundTrip(label, jobName + "-" + app.getBrowserName(), false);
            default -> Assert.fail("Unknown negative validation category in JSON: " + category);
            case "DUPLICATE_JOB" -> {
                String existingJob = app.uniqueJobName(jobName);
                try {
                    app.api().createFreestyleJob(existingJob, "Temporary job to verify duplicate name validation");
                    app.log("[Negative] Duplicate job conflict dataset [" + label + "] => '" + existingJob + "'");
                    app.newItem().open();
                    String actualError = app.newItem().enterNameSelectFreestyleAndGetError(existingJob);
                    Assert.assertTrue(
                            actualError.contains(expectedError),
                            "Expected validation error '" + expectedError + "' for [" + label + "], got: " + actualError
                    );
                    Assert.assertFalse(
                            app.newItem().isOkButtonEnabled(),
                            "Expected OK button to be disabled for duplicate job name [" + existingJob + "]"
                    );
                } finally {
                    app.api().deleteJob(existingJob);
                }
            }
        }
    }

    private void executeUtf8RoundTrip(String label, String isolatedJobName, boolean useJsInput) {
        app.log("[Negative] UTF-8 round-trip [" + label + "] => '" + isolatedJobName + "'");
        if (useJsInput) {
            app.jobConfig().createFreestyleJobViaJs(isolatedJobName, "Automated 4-byte emoji UTF-8 round-trip verification");
        } else {
            app.jobConfig().createFreestyleJob(isolatedJobName, "Automated multi-byte UTF-8 round-trip verification");
        }

        app.verify().titleContains(isolatedJobName);
        app.verify().jobExistsViaApi(isolatedJobName);

        app.login().openAndLoginIfNeeded("url");
        app.dashboard().search(isolatedJobName);
        app.jobConfig().deleteCurrentJob();
        app.verify().jobDoesNotExistViaApi(isolatedJobName);
    }
}
