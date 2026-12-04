package pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import base.BaseEngine;
import config.ConfigManager;

public class LoginPage extends BasePage {

    public LoginPage(BaseEngine engine) {
        super(engine);
    }

    public void openAndLoginIfNeeded(String urlKey) {
        engine.log("Navigating to " + urlKey);
        engine.driver.get(ConfigManager.getEnv(urlKey));
        engine.log("Page Title => " + getTitle());

        // Anonymous users in Jenkins 2.5xx see the Dashboard with a 'Sign in' link in the header
        engine.driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        List<WebElement> signInLinks = engine.driver.findElements(By.cssSelector("a[href*='/login']"));
        engine.driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(30));

        if (!signInLinks.isEmpty() && signInLinks.get(0).isDisplayed()) {
            engine.log("Sign-in link detected on header - opening login form...");
            signInLinks.get(0).click();
            engine.waitForPageToLoad();
        }

        if (engine.isElementPresent("login_username_id")) {
            engine.log("Login screen detected - signing in...");
            engine.type("login_username_id", ConfigManager.getEnv("jenkinsUser"));
            engine.type("login_password_id", ConfigManager.getEnv("jenkinsPass"));
            engine.click("login_submit_css");
            engine.waitForPageToLoad();
        } else {
            engine.log("Already logged in.");
        }
    }
}
