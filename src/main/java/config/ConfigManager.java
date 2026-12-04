package config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigManager {

    private static final Properties ENV_PROPS = new Properties();
    private static final Properties TARGET_ENV_PROPS = new Properties();
    private static final Properties SECRET_PROPS = new Properties();
    private static final String ACTIVE_ENV;

    static {
        try {
            // 1. Load global execution defaults (env.properties)
            try (InputStream is = ConfigManager.class.getClassLoader().getResourceAsStream("configs/env.properties")) {
                if (is != null) {
                    ENV_PROPS.load(is);
                }
            }

            // 2. Resolve active environment: CLI (-Denv=qa) -> OS Env (ENV) -> env.properties -> default "qa"
            String resolvedEnv = firstNonBlank(
                    System.getProperty("env"),
                    System.getenv("ENV"),
                    ENV_PROPS.getProperty("env"),
                    "qa"
            );
            ACTIVE_ENV = resolvedEnv.trim().toLowerCase();
            System.out.println("[ConfigManager] Active Environment => " + ACTIVE_ENV.toUpperCase());

            // 3. Load environment-specific properties (configs/qa.properties, staging.properties, prod.properties)
            String envFilePath = "configs/" + ACTIVE_ENV + ".properties";
            try (InputStream is = ConfigManager.class.getClassLoader().getResourceAsStream(envFilePath)) {
                if (is != null) {
                    TARGET_ENV_PROPS.load(is);
                } else {
                    throw new RuntimeException("Environment config file not found on classpath: " + envFilePath);
                }
            }

            // 4. Load optional local gitignored secrets (configs/secrets.properties)
            File secretFile = new File("src/test/resources/configs/secrets.properties");
            if (secretFile.exists()) {
                try (FileInputStream fis = new FileInputStream(secretFile)) {
                    SECRET_PROPS.load(fis);
                }
            }
        } catch (IOException | RuntimeException e) {
            throw new RuntimeException("Failed to initialize ConfigManager", e);
        }
    }

    public static String getActiveEnv() {
        return ACTIVE_ENV;
    }

    public static String getGlobal(String key) {
        return firstNonBlank(
                System.getProperty(key),
                System.getenv(key.toUpperCase()),
                ENV_PROPS.getProperty(key)
        );
    }

    public static String getEnv(String key) {
        return firstNonBlank(
                System.getProperty(key),
                System.getenv(key.toUpperCase()),
                SECRET_PROPS.getProperty(key),
                TARGET_ENV_PROPS.getProperty(key),
                ENV_PROPS.getProperty(key)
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