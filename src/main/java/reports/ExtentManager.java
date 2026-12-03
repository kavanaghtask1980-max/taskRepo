package reports;

import java.io.File;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import config.ConfigManager;

public class ExtentManager {

    private static ExtentReports reports;
    public static String screenshotFolderPath;

    public static synchronized ExtentReports getReports() {
        if (reports == null) {
            reports = new ExtentReports();

            String latestFolderPath = System.getProperty("user.dir") + "/reports/latest";
            screenshotFolderPath = latestFolderPath + "/screenshots";
            File screenshotDir = new File(screenshotFolderPath);
            if (screenshotDir.exists()) {
                File[] staleFiles = screenshotDir.listFiles();
                if (staleFiles != null) {
                    for (File f : staleFiles) {
                        f.delete();
                    }
                }
            }
            screenshotDir.mkdirs();

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(latestFolderPath + "/Index.html");
            sparkReporter.config().setReportName("Jenkins Automation Suite");
            sparkReporter.config().setDocumentTitle("Jenkins E2E Automation Report");
            sparkReporter.config().setTheme(Theme.STANDARD);
            sparkReporter.config().setEncoding("utf-8");

            reports.attachReporter(sparkReporter);
            reports.setSystemInfo("Active Environment", ConfigManager.getActiveEnv().toUpperCase());
            reports.setSystemInfo("Target URL", ConfigManager.getEnv("url"));
            reports.setSystemInfo("Grid Execution", ConfigManager.getEnv("grid_run"));
            reports.setSystemInfo("OS / Java", System.getProperty("os.name") + " / Java " + System.getProperty("java.version"));
        }

        return reports;
    }
}
