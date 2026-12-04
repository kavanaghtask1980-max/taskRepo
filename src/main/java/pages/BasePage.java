package pages;

import base.BaseEngine;
import config.ConfigManager;

public abstract class BasePage {

    protected final BaseEngine engine;

    protected BasePage(BaseEngine engine) {
        this.engine = engine;
    }

    protected String getBaseUrl() {
        String rawUrl = ConfigManager.getEnv("url");
        return rawUrl.endsWith("/") ? rawUrl : rawUrl + "/";
    }

    protected void openRelativePath(String relativePath) {
        String cleanPath = relativePath.startsWith("/") ? relativePath.substring(1) : relativePath;
        engine.driver.get(getBaseUrl() + cleanPath);
        engine.waitForPageToLoad();
    }

    public String getTitle() {
        return engine.driver.getTitle();
    }
}
