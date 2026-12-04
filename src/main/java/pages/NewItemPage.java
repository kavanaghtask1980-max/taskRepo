package pages;

import base.BaseEngine;

public class NewItemPage extends BasePage {

    public NewItemPage(BaseEngine engine) {
        super(engine);
    }

    public void open() {
        openRelativePath("view/all/newJob");
    }

    public boolean isOkButtonEnabled() {
        return engine.getElement("newItem_okBtn_id").isEnabled();
    }

    public void enterNameOnly(String jobName) {
        engine.typeAndBlur("newItem_nameInput_css", jobName);
    }

    public void enterNameAndSelectFreestyle(String jobName) {
        enterNameOnly(jobName);
        engine.click("newItem_freestyleCard_xpath");
    }

    public void enterNameViaJsAndSelectFreestyle(String jobName) {
        engine.typeViaJsAndBlur("newItem_nameInput_css", jobName);
        engine.click("newItem_freestyleCard_xpath");
    }

    public String enterNameSelectFreestyleAndGetError(String jobName) {
        enterNameAndSelectFreestyle(jobName);
        return engine.getNonEmptyText("newItem_validationError_xpath");
    }
}
