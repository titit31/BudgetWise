package com.budgetwise;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class EnvironmentConfigTest {

    @Autowired
    private Environment environment;

    @Test
    @DisplayName("Verify that database and admin configuration keys are accessible in Spring Environment")
    void testEnvironmentVariablesAreAccessible() {
        assertNotNull(environment, "Spring Environment must not be null");

        // Verify keys exist in the environment
        assertTrue(environment.containsProperty("DB_HOST") || environment.containsProperty("spring.datasource.url"),
                "Database host or datasource configuration must be present");
        assertTrue(environment.containsProperty("ADMIN_EMAIL") || environment.containsProperty("app.admin.email"),
                "Admin email configuration property must be present");

        // Verify non-null property resolution
        String clientOrigin = environment.getProperty("app.client.origin");
        assertNotNull(clientOrigin, "app.client.origin must resolve");
        assertEquals("http://localhost:5173", clientOrigin);
    }
}
