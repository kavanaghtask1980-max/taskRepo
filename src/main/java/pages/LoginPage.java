package pages;

import org.openqa.selenium.By;

import config.ConfigManager;

public class LoginPage extends BasePage {

    private static final By HEADER_SIGN_IN_LINK = By.cssSelector("a[href*='/login']");
    private static final By USERNAME_INPUT = By.id("j_username");
    private static final By PASSWORD_INPUT = By.id("j_password");
    private static final By SUBMIT_BUTTON = By.cssSelector("button.jenkins-button--primary");

    public void openAndLoginIfNeeded(String urlKey) {
        navigateTo(ConfigManager.getEnv(urlKey));

        if (isElementDisplayed(HEADER_SIGN_IN_LINK)) {
            jsClick(HEADER_SIGN_IN_LINK);
        }

        if (isElementPresent(USERNAME_INPUT)) {
            type(USERNAME_INPUT, ConfigManager.getEnv("jenkinsUser"));
            type(PASSWORD_INPUT, ConfigManager.getEnv("jenkinsPass"));
            click(SUBMIT_BUTTON);
        }
    }
}
