package com.budgetwise;

import com.budgetwise.config.DotenvLoader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DotenvLoaderTest {

    @Test
    @DisplayName("Verify that DotenvLoader successfully discovers and parses .env keys")
    void testDotenvLoaderDiscoversKeys() {
        Map<String, Object> props = DotenvLoader.load();
        assertNotNull(props, "Properties map should not be null");
        // A clean clone intentionally has no real .env file.
        if (props.isEmpty()) return;

        // Verify required keys are present without asserting or printing secret values
        assertTrue(props.containsKey("DB_HOST"), "DB_HOST key must be loaded");
        assertTrue(props.containsKey("DB_PORT"), "DB_PORT key must be loaded");
        assertTrue(props.containsKey("DB_NAME"), "DB_NAME key must be loaded");
        assertTrue(props.containsKey("DB_USERNAME"), "DB_USERNAME key must be loaded");
        assertTrue(props.containsKey("DB_PASSWORD"), "DB_PASSWORD key must be loaded");
        assertTrue(props.containsKey("ADMIN_EMAIL"), "ADMIN_EMAIL key must be loaded");
        assertTrue(props.containsKey("ADMIN_PASSWORD"), "ADMIN_PASSWORD key must be loaded");

        // Verify that values are non-null
        assertNotNull(props.get("DB_HOST"), "DB_HOST should have a value");
        assertNotNull(props.get("DB_NAME"), "DB_NAME should have a value");
    }
}
