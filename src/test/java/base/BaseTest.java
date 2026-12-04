package base;

import org.testng.ITestContext;
import org.testng.SkipException;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

import app.JenkinsApp;
import config.ConfigManager;
import listener.MyTestNGListener;
import reports.ExtentManager;

@Listeners(MyTestNGListener.class)
public class BaseTest {

    public JenkinsApp app;
    public ExtentReports rep;
    public ExtentTest test;

    @Parameters("browser")
    @BeforeTest(alwaysRun = true)
    public void beforeTest(@Optional("") String xmlBrowser, ITestContext context) {
        String targetBrowser = resolveTargetBrowser(xmlBrowser);

        app = new JenkinsApp();
        rep = ExtentManager.getReports();
        test = rep.createTest(context.getCurrentXmlTest().getName() + " [" + targetBrowser + "]");
        app.setReport(test);

        context.setAttribute("app", app);
        context.setAttribute("report", rep);
        context.setAttribute("test", test);

        app.openBrowser(targetBrowser);
        app.login().openAndLoginIfNeeded("url");
    }

    @BeforeMethod(alwaysRun = true)
    public void beforeMethod(ITestContext context) {
        test = (ExtentTest) context.getAttribute("test");
        app = (JenkinsApp) context.getAttribute("app");
        rep = (ExtentReports) context.getAttribute("report");
        test.log(Status.INFO, "Starting test method");

        if ("Y".equalsIgnoreCase((String) context.getAttribute("criticalFailure"))) {
            test.log(Status.SKIP, "Skipped due to upstream critical failure");
            throw new SkipException("Critical Failure In Previous Tests");
        }
    }

    @AfterTest(alwaysRun = true)
    public void tearDownTest(ITestContext context) {
        app = (JenkinsApp) context.getAttribute("app");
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
        String defaultBrowser = ConfigManager.getEnv("defaultBrowser");
        return (defaultBrowser != null && !defaultBrowser.isBlank()) ? defaultBrowser.trim() : "Chrome";
    }
}
