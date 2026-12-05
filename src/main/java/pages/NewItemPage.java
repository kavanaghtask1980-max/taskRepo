package pages;

import org.openqa.selenium.By;

public class NewItemPage extends BasePage {

    private static final By NAME_INPUT = By.id("name");
    private static final By COPY_FROM_INPUT = By.id("from");
    private static final By OK_BUTTON = By.id("ok-button");
    private static final By VALIDATION_ERROR = By.xpath(
            "//*[contains(normalize-space(),'already exists') or contains(normalize-space(),'is an unsafe character') or contains(normalize-space(),'This field cannot be empty')]"
    );

    private static final By FREESTYLE_CARD = By.xpath("//span[text()='Freestyle project']");
    private static final By PIPELINE_CARD = By.xpath("//span[text()='Pipeline']");
    private static final By MULTI_CONFIG_CARD = By.xpath("//span[text()='Multi-configuration project']");
    private static final By FOLDER_CARD = By.xpath("//span[text()='Folder']");
    private static final By MULTIBRANCH_PIPELINE_CARD = By.xpath("//span[text()='Multibranch Pipeline']");
    private static final By ORG_FOLDER_CARD = By.xpath("//span[text()='Organization Folder']");

    public void open() {
        openRelativePath("view/all/newJob");
    }

    public boolean isOkButtonEnabled() {
        return getElement(OK_BUTTON).isEnabled();
    }

    public String getValidationError() {
        return getNonEmptyText(VALIDATION_ERROR);
    }

    public void enterNameOnly(String itemName) {
        typeAndBlur(NAME_INPUT, itemName);
    }

    public void enterNameViaJs(String itemName) {
        typeViaJsAndBlur(NAME_INPUT, itemName);
    }

    public void enterCopyFromItem(String sourceJobName) {
        typeViaJsAndBlur(COPY_FROM_INPUT, sourceJobName);
    }

    public void selectFreestyleProject() {
        click(FREESTYLE_CARD);
    }

    public void selectPipelineProject() {
        jsClick(PIPELINE_CARD);
    }

    public void selectMultiConfigurationProject() {
        jsClick(MULTI_CONFIG_CARD);
    }

    public void selectFolder() {
        jsClick(FOLDER_CARD);
    }

    public void selectMultibranchPipeline() {
        jsClick(MULTIBRANCH_PIPELINE_CARD);
    }

    public void selectOrganizationFolder() {
        jsClick(ORG_FOLDER_CARD);
    }

    public void enterNameAndSelectFreestyle(String jobName) {
        enterNameOnly(jobName);
        selectFreestyleProject();
    }

    public void enterNameViaJsAndSelectFreestyle(String jobName) {
        enterNameViaJs(jobName);
        selectFreestyleProject();
    }

    public String enterNameSelectFreestyleAndGetError(String jobName) {
        enterNameAndSelectFreestyle(jobName);
        return getValidationError();
    }

    public void startFreestyleJob(String jobName) {
        open();
        enterNameAndSelectFreestyle(jobName);
        click(OK_BUTTON);
    }

    public void startFreestyleJobViaJs(String jobName) {
        open();
        enterNameViaJsAndSelectFreestyle(jobName);
        click(OK_BUTTON);
    }

    public void startPipelineJob(String pipelineName) {
        open();
        enterNameOnly(pipelineName);
        selectPipelineProject();
        click(OK_BUTTON);
    }

    public void startFolderCreation(String folderName) {
        open();
        enterNameOnly(folderName);
        selectFolder();
        click(OK_BUTTON);
    }

    public void copyExistingItem(String newJobName, String existingJobName) {
        open();
        enterNameOnly(newJobName);
        enterCopyFromItem(existingJobName);
        click(OK_BUTTON);
    }
}
