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
            String reportDir = resolveProperty("reportDir", "latest");
            String reportTitle = resolveProperty("reportTitle", "Jenkins Automation Suite");

            String reportFolderPath = System.getProperty("user.dir") + "/reports/" + reportDir;
            screenshotFolderPath = prepareScreenshotFolder(reportFolderPath);

            reports = new ExtentReports();
            reports.attachReporter(createSparkReporter(reportFolderPath + "/Index.html", reportTitle));
            attachSystemMetadata(reports, reportTitle);
        }
        return reports;
    }

    private static String prepareScreenshotFolder(String reportFolderPath) {
        String screenshotsPath = reportFolderPath + "/screenshots";
        File screenshotDir = new File(screenshotsPath);

        if (screenshotDir.exists()) {
            File[] staleFiles = screenshotDir.listFiles();
            if (staleFiles != null) {
                for (File file : staleFiles) {
                    file.delete();
                }
            }
        }
        screenshotDir.mkdirs();
        return screenshotsPath;
    }

    private static ExtentSparkReporter createSparkReporter(String outputPath, String reportTitle) {
        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(outputPath);
        sparkReporter.config().setReportName(reportTitle);
        sparkReporter.config().setDocumentTitle(reportTitle + " Report");
        sparkReporter.config().setTheme(Theme.STANDARD);
        sparkReporter.config().setEncoding("utf-8");
        return sparkReporter;
    }

    private static void attachSystemMetadata(ExtentReports extent, String reportTitle) {
        extent.setSystemInfo("Report Suite", reportTitle);
        extent.setSystemInfo("Active Environment", ConfigManager.getActiveEnv().toUpperCase());
        extent.setSystemInfo("Target URL", ConfigManager.getEnv("url"));
        extent.setSystemInfo("Grid Execution", ConfigManager.getGlobal("grid_run"));
        extent.setSystemInfo("OS / Java", System.getProperty("os.name") + " / Java " + System.getProperty("java.version"));
    }

    private static String resolveProperty(String key, String fallback) {
        String value = System.getProperty(key);
        return (value != null && !value.isBlank()) ? value.trim() : fallback;
    }
}
