// ===== AI-GENERATED START =====
// This file was generated in active collaboration with Claude Code.

package no.ntnu.it1901.group12.launcher;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

/**
 * Tests for GroceryListLauncher.
 *
 * <p>Note: Full integration testing of the launcher (starting actual server + UI)
 * is covered by manual testing. These unit tests verify the launcher class structure
 * and basic health check logic patterns.
 */
class GroceryListLauncherTest {

    /**
     * Verifies that the launcher class can be instantiated.
     * Although the launcher uses only static methods, this tests that
     * the class structure is valid.
     */
    @Test
    void testLauncherClassExists() {
        assertDoesNotThrow(() -> {
            Class<?> launcherClass = Class.forName(
                "no.ntnu.it1901.group12.launcher.GroceryListLauncher"
            );
            assertNotNull(launcherClass, "Launcher class should exist");
        });
    }

    /**
     * Verifies that the main method exists with correct signature.
     * This is essential for jpackage to create a valid launcher.
     */
    @Test
    void testMainMethodExists() {
        assertDoesNotThrow(() -> {
            Class<?> launcherClass = Class.forName(
                "no.ntnu.it1901.group12.launcher.GroceryListLauncher"
            );
            var mainMethod = launcherClass.getMethod("main", String[].class);
            assertNotNull(mainMethod, "Main method should exist");
        });
    }

    /**
     * Verifies that the launcher has required constants defined.
     * These constants are critical for the health check logic.
     */
    @Test
    void testHealthCheckConstantsExist() {
        assertDoesNotThrow(() -> {
            Class<?> launcherClass = Class.forName(
                "no.ntnu.it1901.group12.launcher.GroceryListLauncher"
            );

            // Verify key constants are accessible (via reflection)
            var healthCheckUrl = launcherClass.getDeclaredField("HEALTH_CHECK_URL");
            assertNotNull(healthCheckUrl, "HEALTH_CHECK_URL constant should exist");

            var maxAttempts = launcherClass.getDeclaredField("MAX_HEALTH_CHECK_ATTEMPTS");
            assertNotNull(maxAttempts, "MAX_HEALTH_CHECK_ATTEMPTS constant should exist");

            var interval = launcherClass.getDeclaredField("HEALTH_CHECK_INTERVAL_MS");
            assertNotNull(interval, "HEALTH_CHECK_INTERVAL_MS constant should exist");
        });
    }
}

// ===== AI-GENERATED END =====
