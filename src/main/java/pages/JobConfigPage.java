package pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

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

    private final NewItemPage newItemPage = new NewItemPage();

    public void openJobConfigurePage(String jobName) {
        openRelativePath("job/" + jobName + "/configure");
    }

    public void enterDescription(String text) {
        type(DESCRIPTION_TEXTAREA, text);
    }

    public void clickSave() {
        click(SAVE_BUTTON);
        waitForPageToLoad();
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

    public void deleteCurrentJob() {
        click(DELETE_LINK);
        click(CONFIRM_DELETE_BUTTON);
        waitForPageToLoad();
    }

    public void seedFreestyleJobIfMissing(String jobName, String description, DashboardPage dashboard) {
        if (dashboard.isJobListed(jobName)) {
            return;
        }
        createFreestyleJob(jobName, description);
        openRelativePath("");
    }

    public void openBuildHistoryMenu(String buildNumber) {
        WebElement buildContainer = driver().findElement(By.cssSelector("div.app-builds-container__items"));
        List<WebElement> buildButtons = buildContainer.findElements(By.cssSelector("button.jenkins-card__reveal.jenkins-jumplist-link"));
        List<WebElement> buildLinks = buildContainer.findElements(By.cssSelector("a.app-builds-container__item__inner__link"));

        for (int i = 1; i < buildButtons.size(); i++) {
            String href = buildLinks.get(i).getAttribute("href");
            WebElement button = buildButtons.get(i);
            hover(button);

            if (href != null && href.contains(buildNumber)) {
                jsClick(button);
                waitForPageToLoad();
                break;
            }
        }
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
        jsClick(driver().findElement(GIT_RADIO_LABEL));
        pause(1);

        WebElement repoInput = driver().findElements(GIT_URL_INPUT).stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Visible Git Repository URL input not found"));
        repoInput.clear();
        repoInput.sendKeys(gitUrl);

        WebElement branchInput = driver().findElements(GIT_BRANCH_INPUT).stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Visible Git Branch Specifier input not found"));
        branchInput.clear();
        branchInput.sendKeys(branch);
    }

    private void configurePollScmTrigger(String pollSchedule) {
        jsClick(driver().findElement(POLL_SCM_LABEL));
        type(POLL_SCM_SCHEDULE_INPUT, pollSchedule);
    }

    private void configureMavenBuildStep(String pomPath, String mavenGoals) {
        jsClick(driver().findElement(ADD_BUILD_STEP_BUTTON));
        jsClick(driver().findElement(MAVEN_OPTION_BUTTON));
        type(MAVEN_GOALS_INPUT, mavenGoals);

        jsClick(driver().findElement(MAVEN_ADVANCED_BUTTON));
        type(MAVEN_POM_INPUT, pomPath);
    }

    private void configureArtifactArchiving(String artifactPattern) {
        jsClick(driver().findElement(ADD_POST_BUILD_BUTTON));
        jsClick(driver().findElement(ARCHIVE_OPTION_BUTTON));
        type(ARTIFACTS_INPUT, artifactPattern);
    }
}
