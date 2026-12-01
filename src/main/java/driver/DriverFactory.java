package driver;

import java.net.URI;
import java.time.Duration;
import java.util.Map;

import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.http.ClientConfig;

import config.ConfigManager;

public class DriverFactory {

    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    public static WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    public static WebDriver initDriver(String browserName) {
        return initDriver(browserName, ConfigManager.getEnv("headless"), ConfigManager.getEnv("grid_run"));
    }

    public static WebDriver initDriver(String browserName, String headlessFlag, String gridFlag) {
        String browser = (browserName == null || browserName.isBlank()) ? "chrome" : browserName.trim().toLowerCase();
        boolean isHeadless = "Y".equalsIgnoreCase(headlessFlag);
        boolean isGrid = "Y".equalsIgnoreCase(gridFlag);
        String mobileDevice = System.getProperty("device", "").trim();

        MutableCapabilities options = buildBrowserOptions(browser, isHeadless, isGrid, mobileDevice);
        WebDriver driver = isGrid ? startRemoteDriver(options) : startLocalDriver(browser, options);
        driverThreadLocal.set(driver);
        return driver;
    }

    private static MutableCapabilities buildBrowserOptions(String browser, boolean isHeadless, boolean isGrid, String mobileDevice) {
        return switch (browser) {
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                options.setPageLoadStrategy(PageLoadStrategy.EAGER);
                options.addArguments("--disable-notifications", "--remote-allow-origins=*");
                configureChromiumOptions(options, isHeadless, isGrid, mobileDevice);
                yield options;
            }
            case "firefox", "mozilla" -> {
                FirefoxOptions options = new FirefoxOptions();
                options.setAcceptInsecureCerts(true);
                if (isHeadless && !isGrid) options.addArguments("-headless", "--width=1920", "--height=1080");
                yield options;
            }
            default -> {
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--remote-allow-origins=*", "--disable-notifications", "--ignore-certificate-errors");
                configureChromiumOptions(options, isHeadless, isGrid, mobileDevice);
                yield options;
            }
        };
    }

    private static void configureChromiumOptions(ChromiumOptions<?> options, boolean isHeadless, boolean isGrid, String mobileDevice) {
        if (isGrid) {
            options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--disable-gpu");
        }
        if (!mobileDevice.isEmpty()) {
            options.setExperimentalOption("mobileEmulation", Map.of("deviceName", mobileDevice));
            if (isHeadless && !isGrid) options.addArguments("--headless=new");
        } else if (isGrid) {
            options.addArguments("--window-size=1920,1080");
        } else if (isHeadless) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        } else {
            options.addArguments("--start-maximized");
        }
    }

    private static WebDriver startLocalDriver(String browser, MutableCapabilities options) {
        return switch (browser) {
            case "edge" -> new EdgeDriver((EdgeOptions) options);
            case "firefox", "mozilla" -> new FirefoxDriver((FirefoxOptions) options);
            default -> new ChromeDriver((ChromeOptions) options);
        };
    }

    private static WebDriver startRemoteDriver(MutableCapabilities options) {
        String gridUrl = ConfigManager.getEnv("grid_url") != null
                ? ConfigManager.getEnv("grid_url")
                : "http://127.0.0.1:4444";
        try {
            ClientConfig config = ClientConfig.defaultConfig()
                    .baseUri(URI.create(gridUrl))
                    .version("HTTP_1_1")
                    .readTimeout(Duration.ofSeconds(120));
            return RemoteWebDriver.builder()
                    .oneOf(options)
                    .config(config)
                    .build();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize RemoteWebDriver at: " + gridUrl, e);
        }
    }

    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driverThreadLocal.remove();
            }
        }
    }
}
