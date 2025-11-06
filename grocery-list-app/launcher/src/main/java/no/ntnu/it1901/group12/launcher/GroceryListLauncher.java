// ===== AI-GENERATED START =====
// This file was generated in active collaboration with Claude Code.

package no.ntnu.it1901.group12.launcher;

import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import no.ntnu.it1901.group12.restserver.RestServerApplication;
import no.ntnu.it1901.group12.ui.App;

/**
 * Unified application launcher for packaged desktop distribution.
 * Manages the lifecycle of both the REST server and JavaFX client.
 *
 * <p>Startup sequence:
 * <ol>
 *   <li>Start Spring Boot server in background daemon thread</li>
 *   <li>Poll server health endpoint until ready </li>
 *   <li>Launch JavaFX client on success</li>
 *   <li>Server terminates automatically when JVM exits</li>
 * </ol>
 */
public class GroceryListLauncher {

    private static final String HEALTH_CHECK_URL = "http://localhost:8080/actuator/health";
    private static final int HEALTH_CHECK_INTERVAL_MS = 500;
    private static final int MAX_HEALTH_CHECK_ATTEMPTS = 60; // 30 seconds total
    private static final int SERVER_PORT = 8080;

    /**
     * Main entry point for the packaged application.
     *
     * @param args command line arguments (passed to Spring Boot and JavaFX)
     */
    public static void main(String[] args) {
        System.out.println("Starting Grocery List Application...");

        // Start REST server in background
        if (!startServer(args)) {
            System.err.println("Failed to start server. Exiting.");
            System.exit(1);
        }

        // Wait for server to be ready
        if (!waitForServerReady()) {
            System.err.println("Server did not become ready in time. Exiting.");
            showErrorDialog(
                "Server Startup Failed",
                "The application server failed to start within 30 seconds.\n\n"
                    + "This may indicate:\n"
                    + "- Port " + SERVER_PORT + " is already in use by another application\n"
                    + "- System resources are constrained\n"
                    + "- Server configuration error\n\n"
                    + "Please check that port " + SERVER_PORT + " is available and try again."
            );
            System.exit(1);
        }

        // Launch JavaFX client
        System.out.println("Server ready. Launching UI...");
        launchClient(args);
    }

    /**
     * Starts the Spring Boot server in a daemon thread.
     * Daemon threads automatically terminate when the JVM exits.
     *
     * @param args command line arguments for Spring Boot
     * @return true if server thread started successfully
     */
    private static boolean startServer(String[] args) {
        try {
            Thread serverThread = new Thread(() -> {
                try {
                    System.out.println("Starting REST API server on port " + SERVER_PORT + "...");
                    RestServerApplication.main(args);
                } catch (Exception e) {
                    System.err.println("Server thread error: " + e.getMessage());
                    e.printStackTrace();
                }
            }, "grocery-list-server");

            // Daemon thread will terminate when main thread (JavaFX) exits
            serverThread.setDaemon(true);
            serverThread.start();

            System.out.println("Server thread started.");
            return true;
        } catch (Exception e) {
            System.err.println("Failed to start server thread: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Polls the server health endpoint until it responds successfully.
     * Uses Spring Boot Actuator's health endpoint.
     *
     * @return true if server became ready, false if timeout occurred
     */
    private static boolean waitForServerReady() {
        System.out.println("Waiting for server to become ready...");

        for (int attempt = 1; attempt <= MAX_HEALTH_CHECK_ATTEMPTS; attempt++) {
            if (checkServerHealth()) {
                System.out.println("Server is ready (attempt " + attempt + ")");
                return true;
            }

            if (attempt % 10 == 0) {
                System.out.println("Still waiting for server... (attempt " + attempt + "/"
                    + MAX_HEALTH_CHECK_ATTEMPTS + ")");
            }

            try {
                Thread.sleep(HEALTH_CHECK_INTERVAL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Health check interrupted");
                return false;
            }
        }

        System.err.println("Server did not respond after " + MAX_HEALTH_CHECK_ATTEMPTS
            + " attempts");
        return false;
    }

    /**
     * Performs a single health check against the server.
     *
     * @return true if server responded with HTTP 200, false otherwise
     */
    private static boolean checkServerHealth() {
        try {
            URL url = URI.create(HEALTH_CHECK_URL).toURL();
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(2000);
            connection.setReadTimeout(2000);

            int responseCode = connection.getResponseCode();
            connection.disconnect();

            return responseCode == HttpURLConnection.HTTP_OK;
        } catch (Exception e) {
            // Expected during startup - server not ready yet
            return false;
        }
    }

    /**
     * Launches the JavaFX client application.
     * Blocks until the user closes the application window.
     *
     * @param args command line arguments for JavaFX
     */
    private static void launchClient(String[] args) {
        try {
            Application.launch(App.class, args);
        } catch (Exception e) {
            System.err.println("Failed to launch UI: " + e.getMessage());
            e.printStackTrace();
            showErrorDialog(
                "UI Launch Failed",
                "Failed to start the application interface.\n\nError: " + e.getMessage()
            );
            System.exit(1);
        }
    }

    /**
     * Shows an error dialog to the user using JavaFX.
     * If JavaFX platform is not initialized, initializes it first.
     *
     * @param title dialog title
     * @param message error message
     */
    private static void showErrorDialog(String title, String message) {
        // Ensure JavaFX platform is initialized
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
            // Platform already running - ignore
        }

        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
            Platform.exit();
        });

        // Wait for dialog to be dismissed
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

// ===== AI-GENERATED END =====
