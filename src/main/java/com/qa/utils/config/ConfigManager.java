package com.qa.utils.config;

import lombok.extern.log4j.Log4j2;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

@Log4j2
public final class ConfigManager {

    private static volatile ConfigManager instance;
    private final Properties properties = new Properties();

    private ConfigManager() {
        String env        = System.getProperty("env", "qa");
        String configFile = "config/" + env + ".properties";
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(configFile)) {
            if (is == null) throw new IOException("Config not found: " + configFile);
            properties.load(is);
            log.info("Loaded config: {} | env={}", configFile, env.toUpperCase());
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config: " + configFile, e);
        }
        properties.putAll(System.getProperties());
    }

    public static ConfigManager getInstance() {
        if (instance == null) {
            synchronized (ConfigManager.class) {
                if (instance == null) instance = new ConfigManager();
            }
        }
        return instance;
    }

    public String get(String key) {
        String v = properties.getProperty(key);
        if (v == null || v.isBlank()) throw new RuntimeException("Config key not found: [" + key + "]");
        return v.trim();
    }

    public String get(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue).trim();
    }

    public String baseUrl()  { return get("base.url"); }
    public String username() { return get("user.standard"); }
    public String password() { return get("user.password"); }
}
