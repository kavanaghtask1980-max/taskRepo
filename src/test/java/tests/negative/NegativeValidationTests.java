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
        description = "[JEN-NEG-001] Data-driven negative validation, XSS/SQLi neutralization, emoji, and multi-byte UTF-8 matrix"
    )
    public void verifyDataDrivenNegativeAndUtf8Matrix(JSONObject data) {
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
            case "EMOJI_ROUNDTRIP" -> {
                app.log("[Negative] 4-byte UTF-8 Emoji round-trip [" + label + "] => '" + jobName + "'");
                app.createFreestyleJobViaJs(jobName, "Automated 4-byte emoji UTF-8 round-trip verification");
                app.verify().titleContains(jobName);
                app.verify().jobExistsViaApi(jobName);

                app.navigate("url");
                app.searchJenkins(jobName);
                app.deleteCurrentJob();
                app.verify().jobDoesNotExistViaApi(jobName);
            }
            case "UTF8_ROUNDTRIP" -> {
                app.log("[Negative] Multi-byte UTF-8 round-trip [" + label + "] => '" + jobName + "'");
                app.createFreestyleJob(jobName, "Automated multi-byte UTF-8 round-trip verification");
                app.verify().titleContains(jobName);
                app.verify().jobExistsViaApi(jobName);

                app.navigate("url");
                app.searchJenkins(jobName);
                app.deleteCurrentJob();
                app.verify().jobDoesNotExistViaApi(jobName);
            }
            default -> Assert.fail("Unknown negative validation category in JSON: " + category);
        }
    }
}
