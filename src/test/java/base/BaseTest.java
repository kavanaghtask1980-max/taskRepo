package base;

import org.json.simple.JSONObject;
import org.testng.ITestContext;
import org.testng.SkipException;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

import api.JenkinsApiClient;
import config.ConfigManager;
import data.JsonDataProvider;
import keywords.ApplicationKeywords;
import listener.MyTestNGListener;
import reports.ExtentManager;

@Listeners(MyTestNGListener.class)
public class BaseTest {

    private static final String DEFAULT_PROTECTED_JOBS = "Jenkins-CI-Automation-Runner,Jenkins-Declarative-Pipe";

    public ApplicationKeywords app;
    public ExtentReports rep;
    public ExtentTest test;

    @BeforeSuite(alwaysRun = true)
    public void bootstrapEnvironmentViaApi() {
        JenkinsApiClient api = new JenkinsApiClient();
        String protectedJobs = resolveSetting(ConfigManager.getEnv("protectedCiJob"), DEFAULT_PROTECTED_JOBS);

        int removed = api.resetAllJobsExcept(protectedJobs);
        System.out.println("[BeforeSuite API] Vanilla reset complete (preserved '" + protectedJobs + "'). Removed " + removed + " jobs.");

        Object[][] seedRows = JsonDataProvider.loadJsonArray("seedJobs.json");
        for (Object[] row : seedRows) {
            JSONObject jobData = (JSONObject) row[0];
            String jobName = (String) jobData.get("jobName");
            String description = (String) jobData.get("description");
            int status = api.createFreestyleJobViaApi(jobName, description);
            System.out.println("[BeforeSuite API] Seeded '" + jobName + "' -> HTTP " + status);
        }
    }

    @Parameters("browser")
    @BeforeTest(alwaysRun = true)
    public void beforeTest(@Optional("") String xmlBrowser, ITestContext context) {
        String targetBrowser = resolveTargetBrowser(xmlBrowser);

        app = new ApplicationKeywords();
        rep = ExtentManager.getReports();
        test = rep.createTest(context.getCurrentXmlTest().getName() + " [" + targetBrowser + "]");
        app.setReport(test);

        context.setAttribute("app", app);
        context.setAttribute("report", rep);
        context.setAttribute("test", test);

        app.openBrowser(targetBrowser);
        app.navigate("url");
    }

    @BeforeMethod(alwaysRun = true)
    public void beforeMethod(ITestContext context) {
        test = (ExtentTest) context.getAttribute("test");
        app = (ApplicationKeywords) context.getAttribute("app");
        rep = (ExtentReports) context.getAttribute("report");
        test.log(Status.INFO, "Starting test method");

        if ("Y".equalsIgnoreCase((String) context.getAttribute("criticalFailure"))) {
            test.log(Status.SKIP, "Skipped due to upstream critical failure");
            throw new SkipException("Critical Failure In Previous Tests");
        }
    }

    @AfterTest(alwaysRun = true)
    public void tearDownTest(ITestContext context) {
        app = (ApplicationKeywords) context.getAttribute("app");
        if (app != null) {
            app.quit();
        }
        if (test != null) {
            test.log(Status.INFO, "Test session closed");
        }
        if (rep != null) {
            rep.flush();
        }
    }

    private String resolveTargetBrowser(String xmlBrowser) {
        String cliBrowser = System.getProperty("browser");
        if (cliBrowser != null && !cliBrowser.isBlank()) {
            return cliBrowser.trim();
        }
        if (xmlBrowser != null && !xmlBrowser.isBlank()) {
            return xmlBrowser.trim();
        }
        return resolveSetting(ConfigManager.getEnv("defaultBrowser"), "Chrome");
    }

    private String resolveSetting(String candidate, String fallback) {
        return (candidate != null && !candidate.isBlank()) ? candidate.trim() : fallback;
    }
}
