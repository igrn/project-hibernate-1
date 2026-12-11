package com.game.common;

import com.game.common.annotation.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Properties;

import static com.game.constant.Message.*;
import static com.game.constant.Property.*;

@Component
public class PropertiesLoader {
    private final Properties properties = new Properties();

    public PropertiesLoader() {
        ClassLoader classLoader = getClass().getClassLoader();

        try (InputStream stream = classLoader.getResourceAsStream(PROPERTIES_FILE)) {
            Objects.requireNonNull(stream, PROPERTIES_FILE_NOT_FOUND + PROPERTIES_FILE);
            properties.load(stream);
        } catch (IOException e) {
            throw new IllegalStateException(CANNOT_LOAD_PROPERTIES_FILE + PROPERTIES_FILE, e);
        }
    }

    public String get(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(PROPERTY_NOT_FOUND + key);
        }
        return value.trim();
    }

    public String get(String key, String envKey) {
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return  envValue;
        }
        return get(key);
    }
}
