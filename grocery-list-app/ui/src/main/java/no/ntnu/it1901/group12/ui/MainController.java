package no.ntnu.it1901.group12.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import no.ntnu.it1901.group12.ui.components.GroupItemView;
import no.ntnu.it1901.group12.ui.components.ListItemView;
import no.ntnu.it1901.group12.ui.service.AppStateService;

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

  private AppStateService appStateService;

  /**
   * Initializes the controller after FXML elements have been injected.
   *
   * <p>This method is automatically called by the FXMLLoader after the FXML file has been loaded
   * and all @FXML annotated fields have been populated.
   */
  @FXML
  public void initialize() {
    setupSampleSidebar();
    setupPlaceholderContent();
  }

  /**
   * Sets the application state service for this controller.
   *
   * <p>This method is called by the App class after the controller is created. The service
   * provides access to application state and business logic.
   *
   * @param appStateService the application state service
   */
  public void setAppStateService(AppStateService appStateService) {
    this.appStateService = appStateService;
  }

  /**
   * Sets up sample sidebar content with lists and groups for visual testing.
   *
   * <p>This demonstrates the ListItemView and GroupItemView components with dummy data.
   */
  private void setupSampleSidebar() {
    // Create sample ungrouped lists
    ListItemView list1 = new ListItemView("Shopping List", 5);
    ListItemView list2 = new ListItemView("Personal Tasks", 3);

    // Create sample group with lists
    GroupItemView workGroup = new GroupItemView("Work");
    workGroup.addListItem(new ListItemView("Project A", 8));
    workGroup.addListItem(new ListItemView("Project B", 12));
    workGroup.setExpanded(true);

    // Add to sidebar
    sidebarPane.getChildren().addAll(list1, list2, workGroup);

    // Select first list for visual testing
    list1.setSelected(true);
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
