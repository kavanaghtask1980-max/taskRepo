package app;

import org.openqa.selenium.remote.RemoteWebDriver;

import base.BaseEngine;
import pages.BuildPage;
import pages.DashboardPage;
import pages.JobConfigPage;
import pages.LoginPage;
import pages.ManageJenkinsPage;
import pages.NewItemPage;
import pages.UserProfilePage;

public class JenkinsApp extends BaseEngine {

    private final LoginPage loginPage = new LoginPage();
    private final DashboardPage dashboardPage = new DashboardPage();
    private final NewItemPage newItemPage = new NewItemPage();
    private final JobConfigPage jobConfigPage = new JobConfigPage();
    private final BuildPage buildPage = new BuildPage();
    private final ManageJenkinsPage manageJenkinsPage = new ManageJenkinsPage();
    private final UserProfilePage userProfilePage = new UserProfilePage();

    private final ApiActions apiActions = new ApiActions(this);
    private final AppAssertions appAssertions = new AppAssertions(this, dashboardPage, apiActions);
    private final AccessibilityAuditor accessibilityAuditor = new AccessibilityAuditor(this);

    // --- Full-Site Page Object Accessors ---

    public LoginPage login() { return loginPage; }

    public DashboardPage dashboard() { return dashboardPage; }

    public NewItemPage newItem() { return newItemPage; }

    public JobConfigPage jobConfig() { return jobConfigPage; }

    public BuildPage build() { return buildPage; }

    public ManageJenkinsPage manage() { return manageJenkinsPage; }

    public UserProfilePage userProfile() { return userProfilePage; }

    // --- Service & Cross-Cutting Delegates ---

    public ApiActions api() { return apiActions; }

    public AppAssertions verify() { return appAssertions; }

    public AccessibilityAuditor audit() { return accessibilityAuditor; }

    public String getBrowserName() {
        if (driver instanceof RemoteWebDriver remote) {
            return remote.getCapabilities().getBrowserName().replaceAll("\\s+", "-").toLowerCase();
        }
        return "local";
    }

        public String uniqueJobName(String prefix) {
        return prefix + "-" + getBrowserName() + "-" + System.currentTimeMillis();
    }

}
