package org.example;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class Config {
    Properties config;

    private Properties loadConfig() throws IOException {
        Properties mainProps = new Properties();
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            mainProps.load(fis);
        }

        String defaultFiles = mainProps.getProperty("default.filenames");
        Properties defaults = null;

        if (defaultFiles != null && !defaultFiles.trim().isEmpty()) {
            String[] filenames = defaultFiles.split(",");
            for (int i = filenames.length - 1; i >= 0; i--) {
                String file = filenames[i].trim() + ".properties";
                Properties temp = new Properties(defaults);
                try (FileInputStream fis = new FileInputStream(file)) {
                    temp.load(fis);
                }
                defaults = temp;
            }
        }

        Properties config = new Properties(defaults);
        config.putAll(mainProps);
        return config;
    }

    public Config() throws IOException {
        config = loadConfig();
    }

    public void reset() throws IOException {
        config = loadConfig();
    }

    public String get(String key){
        return config.getProperty(key);
    }

    public void set(String key, String value) {
        config.put(key, value);
    }

    public void save() throws IOException{
        try (FileOutputStream fileToSave = new FileOutputStream("config.properties")) {
            config.store(fileToSave, null);
        }
    }

    public void remove(String key) {
        config.remove(key);
    }
}