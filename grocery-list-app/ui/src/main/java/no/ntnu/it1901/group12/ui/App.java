package no.ntnu.it1901.group12.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import no.ntnu.it1901.group12.persistence.JsonDataStore;
import no.ntnu.it1901.group12.restserver.service.AppStateService;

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
  // Store data in project root (one level up from ui module)
  private static final String DATA_FILE_PATH = "../data/app-state.json";

  /**
   * Starts the JavaFX application.
   *
   * <p>Loads the main view from FXML, creates the scene, and configures the primary stage.
   * Initializes the application state service and passes it to the main controller.
   *
   * @param primaryStage the primary stage for this application
   * @throws Exception if the FXML file cannot be loaded
   */
  @Override
  public void start(Stage primaryStage) throws Exception {
    // Initialize persistence and service layers
    JsonDataStore dataStore = new JsonDataStore(DATA_FILE_PATH);
    AppStateService appStateService = new AppStateService(dataStore);

    // Load main view and get controller
    FXMLLoader loader = new FXMLLoader(getClass().getResource(MAIN_VIEW_FXML));
    Parent root = loader.load();
    MainController controller = loader.getController();

    // Inject service into controller
    controller.setAppStateService(appStateService);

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
