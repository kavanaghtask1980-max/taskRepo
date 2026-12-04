package pages;

import org.openqa.selenium.By;

public class ManageJenkinsPage extends BasePage {

    private static final By NUM_EXECUTORS_INPUT = By.name("_.numExecutors");
    private static final By SAVE_CONFIG_BUTTON = By.cssSelector("button[name='Submit']");

    public void open() {
        openRelativePath("manage");
    }

    public void openSystemConfiguration() {
        openRelativePath("manage/configure");
    }

    public void openToolsConfiguration() {
        openRelativePath("manage/configureTools");
    }

    public void openPluginsManager() {
        openRelativePath("manage/pluginManager/");
    }

    public void openNodesAndClouds() {
        openRelativePath("manage/computer/");
    }

    public void openSecurityConfiguration() {
        openRelativePath("manage/configureSecurity/");
    }

    public void openSystemInfo() {
        openRelativePath("manage/systemInfo");
    }

    public void openSystemLogs() {
        openRelativePath("manage/log/");
    }

    public void openScriptConsole() {
        openRelativePath("manage/script");
    }

    public boolean isAdminSectionVisible(String sectionHref) {
        return isElementDisplayed(By.cssSelector("a[href='" + sectionHref + "']"));
    }

    public String getExecutorCountValue() {
        return getElement(NUM_EXECUTORS_INPUT).getAttribute("value");
    }

    public void saveSystemConfiguration() {
        click(SAVE_CONFIG_BUTTON);
    }
}
