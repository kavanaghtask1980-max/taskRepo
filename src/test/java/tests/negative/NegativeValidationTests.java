package tests.negative;

import org.json.simple.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;

import base.BaseTest;
import data.JsonDataProvider;

public class NegativeValidationTests extends BaseTest {

    @Test(dataProvider = "negativeValidationData", dataProviderClass = JsonDataProvider.class,
          groups = {"negative"},
          description = "Unified JSON data-driven matrix: boundary, state, XSS, traversal, 4-byte emojis, and global UTF-8 round-trips")
    public void verifyDataDrivenNegativeAndUtf8Matrix(JSONObject data) {
        String category = (String) data.get("category");
        String label = (String) data.get("label");
        String jobName = (String) data.get("jobName");
        String expectedError = (String) data.get("expectedError");

        switch (category.toUpperCase()) {
            case "BOUNDARY_DISABLED" -> {
                app.log("Boundary dataset [" + label + "] => '" + jobName + "'");
                app.openNewItemPage();
                if (!jobName.isEmpty()) {
                    app.enterNewItemNameAndSelectFreestyle(jobName);
                }
                Assert.assertFalse(app.isNewItemOkEnabled(),
                        "Expected OK button to stay disabled for [" + label + "]");
            }
            case "STATE_NO_TYPE" -> {
                app.log("State transition dataset [" + label + "] => '" + jobName + "'");
                app.openNewItemPage();
                app.enterNewItemNameOnly(jobName);
                Assert.assertFalse(app.isNewItemOkEnabled(),
                        "Expected OK button to remain disabled until a project type is selected");
            }
            case "INVALID_CHAR" -> {
                app.log("Negative security/character dataset [" + label + "] => '" + jobName + "'");
                app.openNewItemPage();
                String actualError = app.enterNewItemNameAndGetValidationError(jobName);
                Assert.assertTrue(
                        actualError.contains(expectedError),
                        "Expected validation message containing '" + expectedError + "' for [" + label + "], got: " + actualError
                );
            }
            case "EMOJI_ROUNDTRIP", "UTF8_ROUNDTRIP" -> {
                app.log("Multi-byte UTF-8 round-trip [" + label + "] => '" + jobName + "'");
                app.navigate("url");

                if ("EMOJI_ROUNDTRIP".equalsIgnoreCase(category)) {
                    app.createFreestyleJobViaJs(jobName, "Automated 4-byte Emoji round-trip verification: " + label);
                } else {
                    app.createFreestyleJob(jobName, "Automated UTF-8 round-trip verification: " + label);
                }

                app.navigate("url");
                Assert.assertTrue(
                        app.isJobListedOnDashboard(jobName),
                        "Expected multi-byte job [" + jobName + "] (" + label + ") to render on Dashboard without corruption"
                );

                app.searchJenkins(jobName);
                app.deleteCurrentJob();
            }
            default -> throw new IllegalArgumentException("Unknown category in negative_validation_data.json: " + category);
        }
    }
}
