package utilities;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigReader {
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties is not on the classpath");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read config.properties", e);
        }
    }

    private ConfigReader() {
    }

    public static String get(String key) {
        String override = System.getProperty(key);
        if (override != null && !override.isBlank()) {
            return override.trim();
        }
        return PROPS.getProperty(key, "").trim();
    }

    public static String get(String key, String fallback) {
        String value = get(key);
        return value.isBlank() ? fallback : value;
    }

    public static boolean headless() {
        String override = System.getProperty("headless");
        if (override != null && !override.isBlank()) {
            return Boolean.parseBoolean(override);
        }
        return Boolean.parseBoolean(get("headless", "true"));
    }

    public static boolean screenshotOnPass() {
        return Boolean.parseBoolean(get("screenshot.on.pass", "true"));
    }

    public static int waitSeconds() {
        return Integer.parseInt(get("explicit.wait.seconds", "20"));
    }

    public static int pageLoadSeconds() {
        return Integer.parseInt(get("page.load.seconds", "60"));
    }

    public static String baseUrl() {
        String url = get("base.url", "https://www.flipkart.com/");
        return url.endsWith("/") ? url : url + "/";
    }
}
