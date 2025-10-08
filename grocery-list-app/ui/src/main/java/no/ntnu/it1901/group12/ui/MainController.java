package no.ntnu.it1901.group12.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Controller for the main application view.
 *
 * <p>This controller manages the main application layout consisting of a sidebar for navigation
 * and a content area for displaying selected list contents.
 */
public class MainController {

  @FXML
  private VBox sidebarPane;

  @FXML
  private StackPane contentPane;

  /**
   * Initializes the controller after FXML elements have been injected.
   *
   * <p>This method is automatically called by the FXMLLoader after the FXML file has been loaded
   * and all @FXML annotated fields have been populated.
   */
  @FXML
  public void initialize() {
    setupPlaceholderContent();
  }

  /**
   * Sets up placeholder content to verify the UI shell is working.
   *
   * <p>This will be replaced with actual UI components in future iterations.
   */
  private void setupPlaceholderContent() {
    Label placeholder = new Label("Application ready");
    placeholder.setStyle("-fx-font-size: 24px; -fx-text-fill: #808080;");
    contentPane.getChildren().add(placeholder);
  }
}
