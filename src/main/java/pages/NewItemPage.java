package pages;

import org.openqa.selenium.By;

public class NewItemPage extends BasePage {

    private static final By NAME_INPUT = By.id("name");
    private static final By FREESTYLE_CARD = By.xpath("//span[text()='Freestyle project']");
    private static final By OK_BUTTON = By.id("ok-button");
    private static final By VALIDATION_ERROR = By.xpath("//*[contains(normalize-space(),'already exists') or contains(normalize-space(),'is an unsafe character')]");

    public void open() {
        openRelativePath("view/all/newJob");
    }

    public boolean isOkButtonEnabled() {
        return getElement(OK_BUTTON).isEnabled();
    }

    public void enterNameOnly(String jobName) {
        typeAndBlur(NAME_INPUT, jobName);
    }

    public void enterNameAndSelectFreestyle(String jobName) {
        enterNameOnly(jobName);
        click(FREESTYLE_CARD);
    }

    public void enterNameViaJsAndSelectFreestyle(String jobName) {
        typeViaJsAndBlur(NAME_INPUT, jobName);
        click(FREESTYLE_CARD);
    }

    public String enterNameSelectFreestyleAndGetError(String jobName) {
        enterNameAndSelectFreestyle(jobName);
        return getNonEmptyText(VALIDATION_ERROR);
    }

    public void startFreestyleJob(String jobName) {
        open();
        enterNameAndSelectFreestyle(jobName);
        click(OK_BUTTON);
        waitForPageToLoad();
    }

    public void startFreestyleJobViaJs(String jobName) {
        open();
        enterNameViaJsAndSelectFreestyle(jobName);
        click(OK_BUTTON);
        waitForPageToLoad();
    }
}
