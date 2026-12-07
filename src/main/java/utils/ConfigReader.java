package utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private static final String ENVIRONMENT_CONFIG = "config/config.properties";
    private static volatile Properties properties;

    private static Properties getProperties() {
        Properties loaded = properties;
        if (loaded == null) {
            synchronized (ConfigReader.class) {
                loaded = properties;
                if (loaded == null) {
                    loaded = loadConfiguration();
                    properties = loaded;
                }
            }
        }
        return loaded;
    }

    private static Properties loadConfiguration() {
        Properties environmentProperties = loadProperties(ENVIRONMENT_CONFIG);
        String environment = environmentProperties.getProperty("environment");

        if (environment == null || environment.trim().isEmpty()) {
            throw new IllegalStateException("Missing required 'environment' property in classpath resource '"
                    + ENVIRONMENT_CONFIG + "'.");
        }

        String environmentConfig = "config/config-" + environment.trim() + ".properties";
        return loadProperties(environmentConfig);
    }

    private static Properties loadProperties(String resourcePath) {
        Properties loaded = new Properties();

        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IllegalStateException("Required configuration resource '" + resourcePath
                        + "' was not found on the classpath. Ensure it is available under the config/ resource folder.");
            }
            loaded.load(input);
            return loaded;
        } catch (IOException e) {
            throw new IllegalStateException("Could not read configuration resource '" + resourcePath + "'.", e);
        }
    }

    public static String getProperty(String key) {
        return getProperties().getProperty(key);
    }

    public static String getBrowser() {
        return getProperty("browser");
    }

    public static String getURL() {
        return getProperty("url");
    }

    public static int getTimeOut() {
        return Integer.parseInt(getProperty("timeout"));
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(getProperty("headless"));
    }
}
