package pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

public class DashboardPage extends BasePage {

    public static final By NEW_ITEM_LINK = By.cssSelector("span.task-icon-link");
    public static final By MANAGE_JENKINS_LINK = By.cssSelector("a[href='/manage']");

    private static final By SEARCH_BUTTON = By.id("root-action-SearchAction");
    private static final By SEARCH_INPUT = By.cssSelector("input[type='search']");
    private static final By CONTEXT_MENU = By.cssSelector("div.jenkins-dropdown");

    public boolean isMenuLinkDisplayed(By linkLocator) {
        return isElementPresent(linkLocator) && getElement(linkLocator).isDisplayed();
    }

    public void search(String query) {
        click(SEARCH_BUTTON);
        typeViaJsAndBlur(SEARCH_INPUT, query);
        WebElement searchInput = getElement(SEARCH_INPUT);
        pause(1);
        searchInput.sendKeys(Keys.ENTER);
        waitForPageToLoad();
    }

    public boolean isJobListed(String jobName) {
        driver().manage().timeouts().implicitlyWait(Duration.ZERO);
        boolean found = !driver().findElements(By.id("job_" + jobName)).isEmpty();
        driver().manage().timeouts().implicitlyWait(Duration.ofSeconds(30));
        return found;
    }

    public void openJobContextMenu(String jobName) {
        WebElement jobRow = driver().findElement(By.id("job_" + jobName));
        WebElement jobLink = jobRow.findElement(By.cssSelector("a.jenkins-table__link"));
        WebElement chevron = jobRow.findElement(By.cssSelector("button.jenkins-menu-dropdown-chevron"));
        hover(jobLink);
        chevron.click();
    }

    public void selectContextMenuOption(String menuOption) {
        WebElement menu = getElement(CONTEXT_MENU);
        List<WebElement> items = menu.findElements(By.className("jenkins-dropdown__item"));

        for (WebElement item : items) {
            String optionText = item.getText();
            hover(item);

            if (optionText.contains(menuOption)) {
                jsClick(item);
                waitForPageToLoad();
                break;
            }
        }
    }
}
