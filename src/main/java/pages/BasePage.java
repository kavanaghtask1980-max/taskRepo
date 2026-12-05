package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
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

    public void openRoute(String relativePath) {
        openRelativePath(relativePath);
    }


    public String getTitle() {
        return driver().getTitle();
    }

    protected WebElement getElement(By by) {
        try {
            waitFor().until(ExpectedConditions.presenceOfElementLocated(by));
            waitFor().until(ExpectedConditions.visibilityOfElementLocated(by));
            return driver().findElement(by);
        } catch (TimeoutException e) {
            throw new RuntimeException(
                    "Timed out after 15s waiting for visible element [" + by + "] on page '" + getTitle() + "'", e
            );
        }
    }

    protected WebElement scrollIntoView(By by) {
        WebElement element = waitFor().until(ExpectedConditions.presenceOfElementLocated(by));
        js().executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        return element;
    }

    protected boolean isElementPresent(By by) {
        Duration previousTimeout = driver().manage().timeouts().getImplicitWaitTimeout();
        try {
            driver().manage().timeouts().implicitlyWait(Duration.ZERO);
            return !driver().findElements(by).isEmpty();
        } finally {
            driver().manage().timeouts().implicitlyWait(previousTimeout);
        }
    }

    protected boolean isElementDisplayed(By by) {
        Duration previousTimeout = driver().manage().timeouts().getImplicitWaitTimeout();
        try {
            driver().manage().timeouts().implicitlyWait(Duration.ZERO);
            return driver().findElements(by).stream().anyMatch(WebElement::isDisplayed);
        } finally {
            driver().manage().timeouts().implicitlyWait(previousTimeout);
        }
    }

    protected void click(By locator) {
        try {
            getElement(locator).click();
        } catch (StaleElementReferenceException e) {
            getElement(locator).click();
        }
        waitForPageToLoad();
    }

    protected void jsClick(By locator) {
        jsClick(getElement(locator));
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

    protected void typeFirstVisible(By locator, String text) {
        WebElement visibleInput = waitFor().until(d -> d.findElements(locator).stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .orElse(null));
        visibleInput.clear();
        visibleInput.sendKeys(text);
    }

    protected void typeAndBlur(By locator, String text) {
        WebElement element = getElement(locator);
        element.clear();
        element.sendKeys(text);
        element.sendKeys(Keys.TAB);
    }

    protected void typeViaJsAndBlur(By locator, String text) {
        WebElement element = scrollIntoView(locator);
        js().executeScript(
                "arguments[0].value = arguments[1];"
                + "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));"
                + "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                element, text
        );
        element.sendKeys(Keys.TAB);
    }

    protected void typeAndWaitFor(By inputLocator, String text, By expectedResultLocator) {
        typeViaJsAndBlur(inputLocator, text);
        waitFor().until(ExpectedConditions.presenceOfElementLocated(expectedResultLocator));
    }

    protected String waitForTextMatchingAny(By locator, int timeoutSeconds, String... terminalTokens) {
        WebDriverWait customWait = new WebDriverWait(driver(), Duration.ofSeconds(timeoutSeconds));
        return customWait.until(d -> {
            String currentText = getElement(locator).getText();
            for (String token : terminalTokens) {
                if (currentText.contains(token)) {
                    return currentText;
                }
            }
            return null;
        });
    }

    protected String getNonEmptyText(By locator) {
        return getElement(locator).getText().trim();
    }

    protected void hover(WebElement element) {
        actions().moveToElement(element).perform();
    }

    protected void selectDropdownOption(By menuLocator, By itemLocator, String expectedOptionText) {
        WebElement menu = getElement(menuLocator);
        WebElement match = menu.findElements(itemLocator).stream()
                .peek(this::hover)
                .filter(item -> item.getText().contains(expectedOptionText))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Dropdown option not found: " + expectedOptionText));
        jsClick(match);
    }

    protected void clickButtonPairedWithLinkHref(
            By containerLocator,
            By buttonLocator,
            By linkLocator,
            int startIndex,
            String expectedHrefFragment) {

        WebElement container = getElement(containerLocator);
        java.util.List<WebElement> buttons = container.findElements(buttonLocator);
        java.util.List<WebElement> links = container.findElements(linkLocator);
        int limit = Math.min(buttons.size(), links.size());

        for (int i = startIndex; i < limit; i++) {
            WebElement button = buttons.get(i);
            hover(button);
            String href = links.get(i).getAttribute("href");

            if (href != null && href.contains(expectedHrefFragment)) {
                jsClick(button);
                return;
            }
        }
        throw new RuntimeException("No paired control found matching href fragment: " + expectedHrefFragment);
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
