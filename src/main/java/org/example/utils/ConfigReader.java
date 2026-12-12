package org.example.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = ConfigReader.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new RuntimeException("Unable to find config.properties in src/main/resources");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    public static String get(String key) {
        // Allows overriding via Maven CLI (e.g., mvn test -Dbase.url=...)
        String systemValue = System.getProperty(key);
        return (systemValue != null && !systemValue.isEmpty())
                ? systemValue
                : properties.getProperty(key);
    }
}
