package listener;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.testng.IAnnotationTransformer;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.annotations.ITestAnnotation;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

import keywords.ApplicationKeywords;

public class MyTestNGListener implements ITestListener, IAnnotationTransformer {

    @Override
    @SuppressWarnings("rawtypes")
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
        if (annotation.getRetryAnalyzerClass() == null) {
            annotation.setRetryAnalyzer(RetryAnalyzer.class);
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String errorMsg = result.getThrowable() != null ? result.getThrowable().getMessage() : "Unknown failure";
        System.out.println("***************************Test Failed " + result.getName());
        System.out.println(errorMsg);

        ExtentTest test = (ExtentTest) result.getTestContext().getAttribute("test");
        ApplicationKeywords app = (ApplicationKeywords) result.getTestContext().getAttribute("app");

        if (app != null && app.driver != null) {
            try {
                app.takeScreenShot();
            } catch (Exception e) {
                System.out.println("[Listener Warning] Could not capture failure screenshot: " + e.getMessage());
            }
        }

        if (test != null) {
            test.log(Status.FAIL, result.getName() + " failed: " + errorMsg);
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("***************************Test Passed " + result.getName());
        ExtentTest test = (ExtentTest) result.getTestContext().getAttribute("test");
        if (test != null) {
            test.log(Status.PASS, result.getName() + " - Test Passed");
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("***************************Test Skipped " + result.getName());
        ExtentTest test = (ExtentTest) result.getTestContext().getAttribute("test");
        if (test != null) {
            test.log(Status.SKIP, result.getName() + " - Test Skipped");
        }
    }
}
