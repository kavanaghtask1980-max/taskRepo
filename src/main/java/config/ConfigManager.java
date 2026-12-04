package config;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

public class ConfigManager {

    private static final Properties envProps = new Properties();
    private static final Properties targetEnvProps = new Properties();
    private static final Properties secretProps = new Properties();
    private static final String activeEnv;

    static {
        try {
            // 1. Load global execution defaults (env.properties)
            try (InputStream is = ConfigManager.class.getClassLoader().getResourceAsStream("configs/env.properties")) {
                if (is != null) {
                    envProps.load(is);
                }
            }

            // 2. Resolve active environment: CLI (-Denv=qa) -> OS Env (ENV) -> env.properties -> default "qa"
            String resolvedEnv = firstNonBlank(
                    System.getProperty("env"),
                    System.getenv("ENV"),
                    envProps.getProperty("env"),
                    "qa"
            );
            activeEnv = resolvedEnv.trim().toLowerCase();
            System.out.println("[ConfigManager] Active Environment => " + activeEnv.toUpperCase());

            // 3. Load environment-specific properties (configs/qa.properties, staging.properties, prod.properties)
            String envFilePath = "configs/" + activeEnv + ".properties";
            try (InputStream is = ConfigManager.class.getClassLoader().getResourceAsStream(envFilePath)) {
                if (is != null) {
                    targetEnvProps.load(is);
                } else {
                    throw new RuntimeException("Environment config file not found on classpath: " + envFilePath);
                }
            }

            // 4. Load optional local gitignored secrets (configs/secrets.properties)
            File secretFile = new File("src/test/resources/configs/secrets.properties");
            if (secretFile.exists()) {
                try (FileInputStream fis = new FileInputStream(secretFile)) {
                    secretProps.load(fis);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize ConfigManager", e);
        }
    }

    public static String getActiveEnv() {
        return activeEnv;
    }

    public static String getGlobal(String key) {
        return firstNonBlank(
                System.getProperty(key),
                System.getenv(key.toUpperCase()),
                envProps.getProperty(key)
        );
    }

    public static String getEnv(String key) {
        return firstNonBlank(
                System.getProperty(key),
                System.getenv(key.toUpperCase()),
                secretProps.getProperty(key),
                targetEnvProps.getProperty(key),
                envProps.getProperty(key)
        );
    }

    private static String firstNonBlank(String... candidates) {
        for (String value : candidates) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }
}
