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
                app.openNewItemPage();
                app.enterNewItemNameAndSelectFreestyle(jobName);
                Assert.assertFalse(
                        app.isNewItemOkEnabled(),
                        "Expected OK button to remain disabled for boundary input [" + label + "]"
                );
            }
            case "STATE_NO_TYPE" -> {
                app.log("[Negative] State transition dataset [" + label + "] => '" + jobName + "'");
                app.openNewItemPage();
                app.enterNewItemNameOnly(jobName);
                Assert.assertFalse(
                        app.isNewItemOkEnabled(),
                        "Expected OK button to remain disabled when no project type is selected"
                );
            }
            case "INVALID_CHAR" -> {
                app.log("[Negative] Security/character dataset [" + label + "] => '" + jobName + "'");
                app.openNewItemPage();
                String actualError = app.enterNewItemNameAndGetValidationError(jobName);
                Assert.assertTrue(
                        actualError.contains(expectedError),
                        "Expected validation error '" + expectedError + "' for [" + label + "], got: " + actualError
                );
                Assert.assertFalse(
                        app.isNewItemOkEnabled(),
                        "Expected OK button to be disabled for invalid input [" + label + "]"
                );
            }
            case "EMOJI_ROUNDTRIP" -> executeUtf8RoundTrip(label, jobName + "-" + app.getBrowserName(), true);
            case "UTF8_ROUNDTRIP" -> executeUtf8RoundTrip(label, jobName + "-" + app.getBrowserName(), false);
            default -> Assert.fail("Unknown negative validation category in JSON: " + category);
        }
    }

    private void executeUtf8RoundTrip(String label, String isolatedJobName, boolean useJsInput) {
        app.log("[Negative] UTF-8 round-trip [" + label + "] => '" + isolatedJobName + "'");
        if (useJsInput) {
            app.createFreestyleJobViaJs(isolatedJobName, "Automated 4-byte emoji UTF-8 round-trip verification");
        } else {
            app.createFreestyleJob(isolatedJobName, "Automated multi-byte UTF-8 round-trip verification");
        }

        app.verify().titleContains(isolatedJobName);
        app.verify().jobExistsViaApi(isolatedJobName);

        app.navigate("url");
        app.searchJenkins(isolatedJobName);
        app.deleteCurrentJob();
        app.verify().jobDoesNotExistViaApi(isolatedJobName);
    }
}
