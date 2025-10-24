package no.ntnu.it1901.group12.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main JavaFX Application class for the Grocery List application.
 *
 * <p>This class serves as the entry point for the JavaFX UI. It loads the main view from FXML
 * and sets up the primary stage (application window).
 */
public final class App extends Application {

  private static final String MAIN_VIEW_FXML = "/fxml/MainView.fxml";
  private static final String APP_TITLE = "Grocery List";
  private static final int DEFAULT_WIDTH = 1024;
  private static final int DEFAULT_HEIGHT = 768;

  /**
   * Starts the JavaFX application.
   *
   * <p>Loads the main view from FXML, creates the scene, and configures the primary stage.
   * The controller connects to the REST API server for data persistence.
   *
   * @param primaryStage the primary stage for this application
   * @throws Exception if the FXML file cannot be loaded
   */
  @Override
  public void start(Stage primaryStage) throws Exception {
    // Load main view (controller initializes REST API client automatically)
    FXMLLoader loader = new FXMLLoader(getClass().getResource(MAIN_VIEW_FXML));
    Parent root = loader.load();

    Scene scene = new Scene(root, DEFAULT_WIDTH, DEFAULT_HEIGHT);

    primaryStage.setTitle(APP_TITLE);
    primaryStage.setScene(scene);
    primaryStage.show();
  }

  /**
   * Main entry point for the application.
   *
   * @param args command line arguments
   */
  public static void main(String[] args) {
    launch(args);
  }
}
