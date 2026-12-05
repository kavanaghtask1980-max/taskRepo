package pages;

import org.openqa.selenium.By;

public class JobConfigPage extends BasePage {

    private static final By DESCRIPTION_TEXTAREA = By.name("description");
    private static final By SAVE_BUTTON = By.cssSelector("button[name='Submit']");
    private static final By DELETE_LINK = By.cssSelector("a[data-url$='/doDelete']");
    private static final By CONFIRM_DELETE_BUTTON = By.cssSelector("dialog button.jenkins-button--primary");

    private static final By GIT_RADIO_LABEL = By.xpath("//label[normalize-space()='Git']");
    private static final By GIT_URL_INPUT = By.name("_.url");
    private static final By GIT_BRANCH_INPUT = By.name("_.name");
    private static final By POLL_SCM_LABEL = By.xpath("//label[normalize-space()='Poll SCM']");
    private static final By POLL_SCM_SCHEDULE_INPUT = By.name("_.scmpoll_spec");

    private static final By ADD_BUILD_STEP_BUTTON = By.xpath("//button[contains(normalize-space(),'Add build step')]");
    private static final By MAVEN_OPTION_BUTTON = By.xpath("//button[contains(normalize-space(),'Invoke top-level Maven targets')]");
    private static final By MAVEN_GOALS_INPUT = By.name("_.targets");
    private static final By MAVEN_ADVANCED_BUTTON = By.xpath("//div[contains(@descriptorid,'Maven')]//button[contains(normalize-space(),'Advanced')]");
    private static final By MAVEN_POM_INPUT = By.name("_.pom");

    private static final By ADD_POST_BUILD_BUTTON = By.xpath("//button[contains(normalize-space(),'Add post-build action')]");
    private static final By ARCHIVE_OPTION_BUTTON = By.xpath("//button[contains(normalize-space(),'Archive the artifacts')]");
    private static final By ARTIFACTS_INPUT = By.name("_.artifacts");

    private static final By PARAMETERIZED_CHECKBOX_LABEL = By.xpath("//label[normalize-space()='This project is parameterized']");
    private static final By ADD_PARAMETER_BUTTON = By.xpath("//button[contains(normalize-space(),'Add Parameter')]");
    private static final By STRING_PARAM_OPTION = By.xpath("//button[contains(normalize-space(),'String Parameter')]");
    private static final By PARAM_NAME_INPUT = By.name("parameter.name");
    private static final By PARAM_DEFAULT_INPUT = By.name("parameter.defaultValue");
    private static final By PARAM_DESC_INPUT = By.name("parameter.description");

    private static final By BUILD_PERIODICALLY_LABEL = By.xpath("//label[normalize-space()='Build periodically']");
    private static final By PERIODIC_SCHEDULE_INPUT = By.name("_.spec");

    private static final By ENABLE_SWITCH_INPUT = By.name("enable");
    
    private static final By DISABLED_WARNING_BANNER = By.cssSelector("form[action='enable'], #disabled-message, .warning");
    private static final By BUILD_WITH_PARAMS_LINK = By.cssSelector("a[href*='/build?']");

    private static final By BUILD_CONTAINER = By.cssSelector("div.app-builds-container__items");
    private static final By BUILD_REVEAL_BUTTONS = By.cssSelector("button.jenkins-card__reveal.jenkins-jumplist-link");
    private static final By BUILD_ITEM_LINKS = By.cssSelector("a.app-builds-container__item__inner__link");

    private final NewItemPage newItemPage = new NewItemPage();

    public void openJobConfigurePage(String jobName) {
        openRelativePath("job/" + jobName + "/configure");
    }

    public void enterDescription(String text) {
        type(DESCRIPTION_TEXTAREA, text);
    }

    public void clickSave() {
        click(SAVE_BUTTON);
    }

    public void createFreestyleJob(String jobName, String description) {
        newItemPage.startFreestyleJob(jobName);
        enterDescription(description);
        clickSave();
    }

    public void createFreestyleJobViaJs(String jobName, String description) {
        newItemPage.startFreestyleJobViaJs(jobName);
        enterDescription(description);
        clickSave();
    }

    public void createParameterizedFreestyleJob(
            String jobName,
            String description,
            String paramName,
            String defaultValue,
            String paramDescription) {

        newItemPage.startFreestyleJob(jobName);
        enterDescription(description);

        jsClick(PARAMETERIZED_CHECKBOX_LABEL);
        jsClick(ADD_PARAMETER_BUTTON);
        jsClick(STRING_PARAM_OPTION);

        typeFirstVisible(PARAM_NAME_INPUT, paramName);
        typeFirstVisible(PARAM_DEFAULT_INPUT, defaultValue);
        typeFirstVisible(PARAM_DESC_INPUT, paramDescription);

        clickSave();
    }

    public void createScheduledCronJob(String jobName, String description, String cronExpression) {
        newItemPage.startFreestyleJob(jobName);
        enterDescription(description);

        jsClick(BUILD_PERIODICALLY_LABEL);
        typeFirstVisible(PERIODIC_SCHEDULE_INPUT, cronExpression);

        clickSave();
    }

    public boolean isBuildWithParametersVisible() {
        return isElementDisplayed(BUILD_WITH_PARAMS_LINK);
    }

    public void toggleProjectEnabledState(String jobName) {
        openJobConfigurePage(jobName);
        jsClick(ENABLE_SWITCH_INPUT);
        clickSave();
    }

    public boolean isProjectDisabledBannerVisible() {
        return isElementDisplayed(DISABLED_WARNING_BANNER);
    }

    public void deleteCurrentJob() {
        click(DELETE_LINK);
        click(CONFIRM_DELETE_BUTTON);
    }

    public void openBuildHistoryMenu(String buildNumber) {
        clickButtonPairedWithLinkHref(BUILD_CONTAINER, BUILD_REVEAL_BUTTONS, BUILD_ITEM_LINKS, 1, buildNumber);
    }

    public void createConfiguredCiJob(
            String jobName,
            String description,
            String gitUrl,
            String branch,
            String pollSchedule,
            String pomPath,
            String mavenGoals,
            String artifactPattern) {

        newItemPage.startFreestyleJob(jobName);
        enterDescription(description);
        configureGitScm(gitUrl, branch);
        configurePollScmTrigger(pollSchedule);
        configureMavenBuildStep(pomPath, mavenGoals);
        configureArtifactArchiving(artifactPattern);
        clickSave();
    }

    private void configureGitScm(String gitUrl, String branch) {
        jsClick(GIT_RADIO_LABEL);
        typeFirstVisible(GIT_URL_INPUT, gitUrl);
        typeFirstVisible(GIT_BRANCH_INPUT, branch);
    }

    private void configurePollScmTrigger(String pollSchedule) {
        jsClick(POLL_SCM_LABEL);
        type(POLL_SCM_SCHEDULE_INPUT, pollSchedule);
    }

    private void configureMavenBuildStep(String pomPath, String mavenGoals) {
        jsClick(ADD_BUILD_STEP_BUTTON);
        jsClick(MAVEN_OPTION_BUTTON);
        type(MAVEN_GOALS_INPUT, mavenGoals);

        jsClick(MAVEN_ADVANCED_BUTTON);
        type(MAVEN_POM_INPUT, pomPath);
    }

    private void configureArtifactArchiving(String artifactPattern) {
        jsClick(ADD_POST_BUILD_BUTTON);
        jsClick(ARCHIVE_OPTION_BUTTON);
        type(ARTIFACTS_INPUT, artifactPattern);
    }
}
