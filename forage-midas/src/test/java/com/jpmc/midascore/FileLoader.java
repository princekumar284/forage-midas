package com.jpmc.midascore;

import java.io.InputStream;

import org.springframework.stereotype.Component;
import org.testcontainers.shaded.org.apache.commons.io.IOUtils;

@Component
public class FileLoader {
    public String[] loadStrings(String path) {
        try {
            InputStream inputStream = this.getClass().getResourceAsStream(path);
            String fileText = IOUtils.toString(inputStream, "UTF-8");
            // Handle different line endings more robustly
            return fileText.split("\\r?\\n");
        } catch (Exception e) {
            return null;
        }
    }
}
