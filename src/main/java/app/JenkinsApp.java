package app;

import org.openqa.selenium.remote.RemoteWebDriver;

import base.BaseEngine;
import pages.DashboardPage;
import pages.JobConfigPage;
import pages.LoginPage;
import pages.NewItemPage;

public class JenkinsApp extends BaseEngine {

    private final LoginPage loginPage;
    private final DashboardPage dashboardPage;
    private final NewItemPage newItemPage;
    private final JobConfigPage jobConfigPage;
    private final ApiActions apiActions;
    private final AppAssertions appAssertions;
    private final AccessibilityAuditor accessibilityAuditor;

    public JenkinsApp() {
        this.loginPage = new LoginPage(this);
        this.dashboardPage = new DashboardPage(this);
        this.newItemPage = new NewItemPage(this);
        this.jobConfigPage = new JobConfigPage(this);
        this.apiActions = new ApiActions(this);
        this.appAssertions = new AppAssertions(this, dashboardPage, apiActions);
        this.accessibilityAuditor = new AccessibilityAuditor(this);
    }

    // --- Page Object Accessors (1:1 Mirror of Application Views) ---

    public LoginPage login() { return loginPage; }

    public DashboardPage dashboard() { return dashboardPage; }

    public NewItemPage newItem() { return newItemPage; }

    public JobConfigPage jobConfig() { return jobConfigPage; }

    // --- Service & Cross-Cutting Delegates (SRP) ---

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
