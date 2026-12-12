package io.github.daminaj.vobb.core;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Reads config.properties; any key can be overridden with -Dkey=value or an env var (BASE_URL style). */
public final class Config {
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = Config.class.getResourceAsStream("/config.properties")) {
            PROPS.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("config.properties missing", e);
        }
    }

    private Config() {}

    public static String get(String key) {
        String env = System.getenv(key.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase());
        return System.getProperty(key, env != null ? env : PROPS.getProperty(key));
    }

    public static String baseUrl() { return get("baseUrl"); }
    public static boolean headless() { return Boolean.parseBoolean(get("headless")); }
    public static int waitSeconds() { return Integer.parseInt(get("explicitWaitSeconds")); }
}
