package app;

import org.openqa.selenium.remote.RemoteWebDriver;

import base.BaseEngine;
import pages.DashboardPage;
import pages.JobConfigPage;
import pages.LoginPage;
import pages.NewItemPage;

public class JenkinsApp extends BaseEngine {

    private final LoginPage loginPage = new LoginPage();
    private final DashboardPage dashboardPage = new DashboardPage();
    private final NewItemPage newItemPage = new NewItemPage();
    private final JobConfigPage jobConfigPage = new JobConfigPage();
    private final ApiActions apiActions = new ApiActions(this);
    private final AppAssertions appAssertions = new AppAssertions(this, dashboardPage, apiActions);
    private final AccessibilityAuditor accessibilityAuditor = new AccessibilityAuditor(this);

    public LoginPage login() { return loginPage; }

    public DashboardPage dashboard() { return dashboardPage; }

    public NewItemPage newItem() { return newItemPage; }

    public JobConfigPage jobConfig() { return jobConfigPage; }

    public ApiActions api() { return apiActions; }

    public AppAssertions verify() { return appAssertions; }

    public AccessibilityAuditor audit() { return accessibilityAuditor; }

    public String getBrowserName() {
        if (driver instanceof RemoteWebDriver remote) {
            return remote.getCapabilities().getBrowserName().replaceAll("\\s+", "-").toLowerCase();
        }
        return "local";
    }
}
