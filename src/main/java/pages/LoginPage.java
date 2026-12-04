package pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import config.ConfigManager;

public class LoginPage extends BasePage {

    private static final By HEADER_SIGN_IN_LINK = By.cssSelector("a[href*='/login']");
    private static final By USERNAME_INPUT = By.id("j_username");
    private static final By PASSWORD_INPUT = By.id("j_password");
    private static final By SUBMIT_BUTTON = By.cssSelector("button.jenkins-button--primary");

    public void openAndLoginIfNeeded(String urlKey) {
        driver().get(ConfigManager.getEnv(urlKey));

        driver().manage().timeouts().implicitlyWait(Duration.ZERO);
        List<WebElement> signInLinks = driver().findElements(HEADER_SIGN_IN_LINK);
        driver().manage().timeouts().implicitlyWait(Duration.ofSeconds(30));

        if (!signInLinks.isEmpty() && signInLinks.get(0).isDisplayed()) {
            signInLinks.get(0).click();
            waitForPageToLoad();
        }

        if (isElementPresent(USERNAME_INPUT)) {
            type(USERNAME_INPUT, ConfigManager.getEnv("jenkinsUser"));
            type(PASSWORD_INPUT, ConfigManager.getEnv("jenkinsPass"));
            click(SUBMIT_BUTTON);
            waitForPageToLoad();
        }
    }
}
