package no.ntnu.it1901.group12.ui;

import javafx.fxml.FXML;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import no.ntnu.it1901.group12.ui.components.GroupItemView;
import no.ntnu.it1901.group12.ui.components.ItemRowView;
import no.ntnu.it1901.group12.ui.components.ListHeaderView;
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
    setupSampleContent();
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
   * Sets up sample content with dummy data to demonstrate the UI components.
   *
   * <p>This displays a sample list with grocery items.
   */
  private void setupSampleContent() {
    // Create container for content
    VBox contentContainer = new VBox(10); // 10px spacing

    // Add list header
    ListHeaderView header = new ListHeaderView("Shopping List");

    // Create scrollable area for items
    VBox itemsContainer = new VBox(5); // 5px spacing between items
    itemsContainer.getChildren().addAll(
        new ItemRowView("Milk", "2 bottles", false),
        new ItemRowView("Bread", "1 loaf", false),
        new ItemRowView("Eggs", "12", true), // Checked item
        new ItemRowView("Apples", "1kg", false),
        new ItemRowView("Coffee", "", false) // No quantity
    );

    ScrollPane scrollPane = new ScrollPane(itemsContainer);
    scrollPane.setFitToWidth(true);
    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

    contentContainer.getChildren().addAll(header, scrollPane);

    // Replace contentPane children
    contentPane.getChildren().clear();
    contentPane.getChildren().add(contentContainer);
  }
}
