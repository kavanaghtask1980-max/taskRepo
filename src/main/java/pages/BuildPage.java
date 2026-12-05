package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.WebDriverWait;

public class BuildPage extends BasePage {

    private static final By BUILD_NOW_LINK = By.cssSelector("a[href*='/build?']");
    private static final By CONSOLE_OUTPUT_LINK = By.cssSelector("a[href$='/console']");
    private static final By CONSOLE_TEXT_PRE = By.cssSelector("pre.console-output");
    private static final By BUILD_HEADING = By.cssSelector("h1");
    private static final By DELETE_BUILD_LINK = By.cssSelector("a[href$='/confirmDelete']");
    private static final By CONFIRM_DELETE_BTN = By.cssSelector("button[name='Submit'], dialog button.jenkins-button--primary");

    public void triggerBuildNow() {
        click(BUILD_NOW_LINK);
    }

    public void openBuildSummary(String jobName, int buildNumber) {
        openRelativePath("job/" + jobName + "/" + buildNumber + "/");
    }

    public void openBuildConsole(String jobName, int buildNumber) {
        openRelativePath("job/" + jobName + "/" + buildNumber + "/console");
    }

    public void openCurrentBuildConsole() {
        click(CONSOLE_OUTPUT_LINK);
    }

    public String getBuildHeading() {
        return getNonEmptyText(BUILD_HEADING);
    }

    public String getConsoleOutputText() {
        return getElement(CONSOLE_TEXT_PRE).getText();
    }

    public boolean waitForBuildCompletionAndVerifySuccess(String jobName, int buildNumber, int timeoutSeconds) {
        WebDriverWait buildWait = new WebDriverWait(driver(), Duration.ofSeconds(timeoutSeconds));
        String finalConsole = buildWait.until(d -> {
            openBuildConsole(jobName, buildNumber);
            if (getTitle().contains("Not Found") || !isElementPresent(CONSOLE_TEXT_PRE)) {
                return null;
            }
            String currentText = getElement(CONSOLE_TEXT_PRE).getText();
            if (currentText.contains("Finished: SUCCESS")
                    || currentText.contains("Finished: FAILURE")
                    || currentText.contains("Finished: ABORTED")) {
                return currentText;
            }
            return null;
        });

        return switch (finalConsole) {
            case String s when s.contains("Finished: SUCCESS") -> true;
            case String s when s.contains("Finished: FAILURE") || s.contains("Finished: ABORTED") -> false;
            default -> false;
        };
    }

    public void deleteCurrentBuild() {
        click(DELETE_BUILD_LINK);
        click(CONFIRM_DELETE_BTN);
    }
}