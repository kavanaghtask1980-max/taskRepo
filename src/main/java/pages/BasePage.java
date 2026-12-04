package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import config.ConfigManager;
import driver.DriverFactory;

public abstract class BasePage {

    protected WebDriver driver() {
        return DriverFactory.getDriver();
    }

    protected WebDriverWait waitFor() {
        return new WebDriverWait(driver(), Duration.ofSeconds(15));
    }

    protected JavascriptExecutor js() {
        return (JavascriptExecutor) driver();
    }

    protected Actions actions() {
        return new Actions(driver());
    }

    protected String getBaseUrl() {
        String rawUrl = ConfigManager.getEnv("url");
        return rawUrl.endsWith("/") ? rawUrl : rawUrl + "/";
    }

    protected void navigateTo(String url) {
        driver().get(url);
        waitForPageToLoad();
    }

    protected void openRelativePath(String relativePath) {
        String cleanPath = relativePath.startsWith("/") ? relativePath.substring(1) : relativePath;
        navigateTo(getBaseUrl() + cleanPath);
    }

    public String getTitle() {
        return driver().getTitle();
    }

    protected WebElement getElement(By by) {
        waitFor().until(ExpectedConditions.presenceOfElementLocated(by));
        waitFor().until(ExpectedConditions.visibilityOfElementLocated(by));
        return driver().findElement(by);
    }

    protected boolean isElementPresent(By by) {
        driver().manage().timeouts().implicitlyWait(Duration.ZERO);
        boolean present = !driver().findElements(by).isEmpty();
        driver().manage().timeouts().implicitlyWait(Duration.ofSeconds(30));
        return present;
    }

    protected void click(By locator) {
        getElement(locator).click();
        waitForPageToLoad();
    }

    protected void jsClick(WebElement element) {
        js().executeScript("arguments[0].click();", element);
        waitForPageToLoad();
    }

    protected void pressEnter(By locator) {
        getElement(locator).sendKeys(Keys.ENTER);
        waitForPageToLoad();
    }

    protected void type(By locator, String text) {
        WebElement element = getElement(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected void typeAndBlur(By locator, String text) {
        WebElement element = getElement(locator);
        element.clear();
        element.sendKeys(text);
        element.sendKeys(Keys.TAB);
    }

    protected void typeViaJsAndBlur(By locator, String text) {
        WebElement element = getElement(locator);
        js().executeScript(
                "arguments[0].value = arguments[1];"
                + "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));"
                + "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                element, text
        );
        element.sendKeys(Keys.TAB);
    }

    protected String getNonEmptyText(By locator) {
        return getElement(locator).getText().trim();
    }

    protected void hover(WebElement element) {
        actions().moveToElement(element).perform();
    }

    protected void pause(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void waitForPageToLoad() {
        try {
            Thread.sleep(300L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        waitFor().until(d -> {
            boolean domComplete = "complete".equals(js().executeScript("return document.readyState"));
            boolean ajaxIdle = Boolean.TRUE.equals(
                    js().executeScript("return (typeof jQuery === 'undefined') || (jQuery.active === 0);")
            );
            String title = d.getTitle();
            return domComplete && ajaxIdle && title != null && !title.isBlank();
        });
    }
}
