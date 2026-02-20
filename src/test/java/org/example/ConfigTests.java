package org.example;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class ConfigTests {
    @BeforeEach
    void setupFiles() throws IOException {

        try (FileWriter fileWriter = new FileWriter("default2.properties")) {
            fileWriter.write("key1 = C\nkey2 = D\n");
        }

        try (FileWriter fileWriter = new FileWriter("default1.properties")) {
            fileWriter.write("key1 = B\n");
        }

        try (FileWriter fileWriter = new FileWriter("config.properties")) {
            fileWriter.write("default.filenames = default1,default2\nkey1 = A\nkey3 = E\n");
        }
    }

    @AfterEach
    void cleanupFiles() {
        new File("config.properties").delete();
        new File("default1.properties").delete();
        new File("default2.properties").delete();
    }

    @Test
    void testConfigMethods() throws IOException {
        Config config = new Config();

        assertEquals("A", config.get("key1"));
        assertEquals("D", config.get("key2"));
        assertEquals("E", config.get("key3"));

        config.remove("key1");
        assertEquals("B", config.get("key1"));


        config.set("key4", "F");
        assertEquals("F", config.get("key4"));

        config.save();
        Properties saved = new Properties();
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            saved.load(fis);
        }
        assertEquals("default1,default2", saved.getProperty("default.filenames"));
        assertEquals("E", saved.getProperty("key3"));
        assertEquals("F", saved.getProperty("key4"));
        assertNull(saved.getProperty("key1"));

        config.set("key1", "Z");
        config.reset();
        assertEquals("B", config.get("key1"));
    }

}
