package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public class DashboardPage extends BasePage {

    public static final By NEW_ITEM_LINK = By.cssSelector("span.task-icon-link");
    public static final By MANAGE_JENKINS_LINK = By.cssSelector("a[href='/manage']");

    private static final By SEARCH_BUTTON = By.id("root-action-SearchAction");
    private static final By SEARCH_INPUT = By.cssSelector("input[type='search']");
    private static final By SEARCH_RESULT_LINK = By.cssSelector("a[href*='/job/']");
    private static final By JOB_LINK_IN_ROW = By.cssSelector("a.jenkins-table__link");
    private static final By JOB_CHEVRON_IN_ROW = By.cssSelector("button.jenkins-menu-dropdown-chevron");
    private static final By CONTEXT_MENU = By.cssSelector("div.jenkins-dropdown");
    private static final By CONTEXT_MENU_ITEM = By.className("jenkins-dropdown__item");

    public boolean isMenuLinkDisplayed(By linkLocator) {
        return isElementPresent(linkLocator) && getElement(linkLocator).isDisplayed();
    }

    public void search(String query) {
        click(SEARCH_BUTTON);
        typeAndWaitFor(SEARCH_INPUT, query, SEARCH_RESULT_LINK);
        pressEnter(SEARCH_INPUT);
    }

    public boolean isJobListed(String jobName) {
        return isElementPresent(By.id("job_" + jobName));
    }


    public void openJobContextMenu(String jobName) {
        WebElement jobRow = getElement(By.id("job_" + jobName));
        hover(jobRow.findElement(JOB_LINK_IN_ROW));
        jobRow.findElement(JOB_CHEVRON_IN_ROW).click();
    }

    public void selectContextMenuOption(String menuOption) {
        selectDropdownOption(CONTEXT_MENU, CONTEXT_MENU_ITEM, menuOption);
    }
}
