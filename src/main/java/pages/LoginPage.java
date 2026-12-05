package pages;

import org.openqa.selenium.By;

import config.ConfigManager;

public class LoginPage extends BasePage {

    private static final By HEADER_SIGN_IN_LINK = By.cssSelector("a[href*='/login']");
    private static final By USERNAME_INPUT = By.id("j_username");
    private static final By PASSWORD_INPUT = By.id("j_password");
    private static final By SUBMIT_BUTTON = By.cssSelector("button[name='Submit'], button.jenkins-button--primary");

    public void openAndLoginIfNeeded(String urlKey) {
        navigateTo(ConfigManager.getEnv(urlKey));

        if (!getTitle().contains("Sign in") && isElementDisplayed(HEADER_SIGN_IN_LINK)) {
            jsClick(HEADER_SIGN_IN_LINK);
        }

        if (getTitle().contains("Sign in") || isElementPresent(USERNAME_INPUT)) {
            String user = ConfigManager.getEnv("jenkinsUser");
            String pass = ConfigManager.getEnv("jenkinsPass");
            type(USERNAME_INPUT, user);
            type(PASSWORD_INPUT, pass);
            click(SUBMIT_BUTTON);
        }
    }
}
