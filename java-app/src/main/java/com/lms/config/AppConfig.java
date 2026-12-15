package com.lms.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Loads config.properties from the classpath (src/main/resources). */
public class AppConfig {
    private final Properties props = new Properties();

    public AppConfig() {
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) throw new IllegalStateException("config.properties not found");
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read config.properties", e);
        }
    }

    public String get(String key) {
        String value = props.getProperty(key);
        if (value == null) throw new IllegalStateException("Missing setting: " + key);
        return value.trim();
    }
}
