package com.budgetwise.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Secure Environment File (.env) Loader.
 *
 * Discovers and loads environment variables from the root .env file into
 * Spring Environment and Java System properties, without printing or exposing
 * sensitive credentials.
 */
public final class DotenvLoader {

    private static final Logger log = LoggerFactory.getLogger(DotenvLoader.class);
    private static Map<String, Object> loadedProperties = null;

    private DotenvLoader() {
    }

    public static synchronized Map<String, Object> load() {
        if (loadedProperties != null) {
            return loadedProperties;
        }

        File envFile = findEnvFile();
        if (envFile == null || !envFile.exists() || !envFile.isFile()) {
            log.info("[DotenvLoader] No .env file discovered in root or working directories. Operating with environment defaults.");
            loadedProperties = Collections.emptyMap();
            return loadedProperties;
        }

        Map<String, Object> properties = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(envFile, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                int delimiterIndex = line.indexOf('=');
                if (delimiterIndex <= 0) {
                    continue;
                }

                String key = line.substring(0, delimiterIndex).trim();
                String value = line.substring(delimiterIndex + 1).trim();

                // Strip surrounding quotes if present
                if ((value.startsWith("\"") && value.endsWith("\"") && value.length() >= 2) ||
                    (value.startsWith("'") && value.endsWith("'") && value.length() >= 2)) {
                    value = value.substring(1, value.length() - 1);
                }

                properties.put(key, value);

                // Populate System properties so early initialization (e.g. Logging, HikariCP) can resolve them
                if (System.getProperty(key) == null && System.getenv(key) == null) {
                    System.setProperty(key, value);
                }
            }

            log.info("[DotenvLoader] Securely loaded {} configuration keys from: {}",
                    properties.size(), envFile.getAbsolutePath());

        } catch (IOException e) {
            log.error("[DotenvLoader] Failed to read .env file at {}: {}", envFile.getAbsolutePath(), e.getMessage());
        }

        loadedProperties = Collections.unmodifiableMap(properties);
        return loadedProperties;
    }

    private static File findEnvFile() {
        // Candidates to search
        Path[] candidates = new Path[] {
                Path.of(".env"),
                Path.of("..", ".env"),
                Path.of("c:", "Users", "Ryle Fritz", "BudgetWise", ".env")
        };

        for (Path candidate : candidates) {
            File file = candidate.toFile();
            if (file.exists() && file.isFile()) {
                return file;
            }
        }

        // Search upward from user.dir
        File current = new File(System.getProperty("user.dir", "."));
        for (int i = 0; i < 4 && current != null; i++) {
            File check = new File(current, ".env");
            if (check.exists() && check.isFile()) {
                return check;
            }
            current = current.getParentFile();
        }

        return null;
    }
}
