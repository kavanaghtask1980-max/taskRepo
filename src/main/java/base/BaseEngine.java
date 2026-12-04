package base;

import java.io.File;
import java.io.IOException;
import java.util.Date;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.Reporter;
import org.testng.asserts.SoftAssert;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

import config.ConfigManager;
import driver.DriverFactory;
import reports.ExtentManager;

public class BaseEngine {

    public WebDriver driver;
    public ExtentTest test;
    public SoftAssert softAssert;

    public BaseEngine() {
        softAssert = new SoftAssert();
    }

    public void openBrowser(String browserName) {
        log("Opening browser [" + browserName + "] | Headless=" + ConfigManager.getGlobal("headless")
                + " | Grid=" + ConfigManager.getGlobal("grid_run"));
        driver = DriverFactory.initDriver(browserName);
    }


    public void quit() {
        DriverFactory.quitDriver();
    }

    private String escapeHtml(String raw) {
        if (raw == null) return "";
        return raw.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;");
    }

    public void log(String message) {
        if (test != null) {
            test.log(Status.INFO, escapeHtml(message));
        }
        System.out.println(message);
    }

    public void setReport(ExtentTest test) {
        this.test = test;
    }

    public void takeScreenShot() {
        Date d = new Date();
        String screenshotFile = d.toString().replace(":", "_").replace(" ", "_") + ".png";
        File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        try {
            FileUtils.copyFile(srcFile, new File(ExtentManager.screenshotFolderPath + "/" + screenshotFile));
            if (test != null) {
                test.log(Status.INFO, "Screenshot -> " + test.addScreenCaptureFromPath("screenshots/" + screenshotFile));
            }
        } catch (IOException e) {
            log("[Screenshot Warning] Failed to save screenshot: " + e.getMessage());
        }
    }

    public void reportFailure(String failureMsg, boolean stopOnFailure) {
        if (test != null) {
            test.log(Status.FAIL, escapeHtml(failureMsg));
        }
        takeScreenShot();
        softAssert.fail(failureMsg);
        if (stopOnFailure) {
            softAssert.assertAll();
        }
    }

    public void assertAll() {
        Reporter.getCurrentTestResult().getTestContext().setAttribute("softAssert", softAssert);
        softAssert.assertAll();
    }
}
