package pages;

import base.BaseEngine;
import config.ConfigManager;

public class NewItemPage {

    private final BaseEngine engine;

    public NewItemPage(BaseEngine engine) {
        this.engine = engine;
    }

    public void open() {
        engine.driver.get(ConfigManager.getEnv("url") + "view/all/newJob");
        engine.waitForPageToLoad();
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
