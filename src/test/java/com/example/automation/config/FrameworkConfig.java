package com.example.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Loads defaults from the classpath and allows environment variables and JVM properties to override them. */
public final class FrameworkConfig {
    private static final String RESOURCE = "/config/framework.properties";
    private static final Properties DEFAULTS = loadDefaults();

    private FrameworkConfig() {
    }

    public static String get(String key) {
        String systemValue = System.getProperty(key);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue.trim();
        }

        String environmentValue = System.getenv(toEnvironmentKey(key));
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue.trim();
        }

        return DEFAULTS.getProperty(key);
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static long getLong(String key) {
        return Long.parseLong(get(key));
    }

    private static Properties loadDefaults() {
        Properties properties = new Properties();
        try (InputStream stream = FrameworkConfig.class.getResourceAsStream(RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("Missing framework configuration: " + RESOURCE);
            }
            properties.load(stream);
            return properties;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read framework configuration", exception);
        }
    }

    private static String toEnvironmentKey(String key) {
        return "TEST_" + key.replaceAll("([a-z])([A-Z])", "$1_$2")
                .replace('.', '_').toUpperCase();
    }
}
