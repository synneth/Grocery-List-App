package no.ntnu.it1901.group12.ui;

import java.util.HashMap;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import no.ntnu.it1901.group12.core.model.GroceryItem;
import no.ntnu.it1901.group12.core.model.GroceryList;
import no.ntnu.it1901.group12.core.model.Group;
import no.ntnu.it1901.group12.ui.components.EmptyStateView;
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

  // Track UI components and their corresponding model objects
  private final Map<ListItemView, GroceryList> listViewMap = new HashMap<>();
  private final Map<GroupItemView, Group> groupViewMap = new HashMap<>();
  private final Map<Group, Boolean> groupExpandedState = new HashMap<>();

  /**
   * Initializes the controller after FXML elements have been injected.
   *
   * <p>This method is automatically called by the FXMLLoader after the FXML file has been loaded
   * and all @FXML annotated fields have been populated.
   */
  @FXML
  public void initialize() {
    // Initial setup happens in setAppStateService after service is injected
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
    loadSidebar();
    refreshContentArea();
  }

  /**
   * Loads the sidebar with all lists and groups from AppStateService.
   */
  private void loadSidebar() {
    sidebarPane.getChildren().clear();
    listViewMap.clear();
    groupViewMap.clear();

    // Add ungrouped lists
    for (GroceryList list : appStateService.getUngroupedLists()) {
      ListItemView listView = createListItemView(list);
      sidebarPane.getChildren().add(listView);
      listViewMap.put(listView, list);
    }

    // Add groups with their lists
    for (Group group : appStateService.getGroups()) {
      GroupItemView groupView = new GroupItemView(group.getName());

      // Add lists within this group
      for (GroceryList list : group.getLists()) {
        ListItemView listView = createListItemView(list);
        groupView.addListItem(listView);
        listViewMap.put(listView, list);
      }

      // Restore expanded state (defaults to collapsed)
      boolean expanded = groupExpandedState.getOrDefault(group, false);
      groupView.setExpanded(expanded);

      // Set up expand/collapse handler
      groupView.setOnMouseClicked(event -> {
        if (event.getTarget() == groupView ||
            ((javafx.scene.Node) event.getTarget()).getParent() == groupView) {
          handleGroupToggle(groupView, group);
        }
      });

      sidebarPane.getChildren().add(groupView);
      groupViewMap.put(groupView, group);
    }

    // Update selection highlighting
    updateSelectionHighlight();
  }

  /**
   * Creates a ListItemView for the given GroceryList and sets up its click handler.
   */
  private ListItemView createListItemView(GroceryList list) {
    ListItemView listView = new ListItemView(list.getName(), list.getItemCount());

    // Set up click handler for list selection
    listView.setOnMouseClicked(event -> handleListSelection(listView, list));

    return listView;
  }

  /**
   * Handles list selection when a list is clicked.
   */
  private void handleListSelection(ListItemView listView, GroceryList list) {
    appStateService.selectList(list);
    updateSelectionHighlight();
    refreshContentArea();
  }

  /**
   * Handles group expand/collapse toggle.
   */
  private void handleGroupToggle(GroupItemView groupView, Group group) {
    boolean newState = !groupView.isExpanded();
    groupView.setExpanded(newState);
    groupExpandedState.put(group, newState);
  }

  /**
   * Updates the selection highlight in the sidebar.
   */
  private void updateSelectionHighlight() {
    GroceryList selectedList = appStateService.getSelectedList().orElse(null);

    for (Map.Entry<ListItemView, GroceryList> entry : listViewMap.entrySet()) {
      boolean isSelected = entry.getValue().equals(selectedList);
      entry.getKey().setSelected(isSelected);
    }
  }

  /**
   * Refreshes the content area based on the currently selected list.
   */
  private void refreshContentArea() {
    contentPane.getChildren().clear();

    if (appStateService.getSelectedList().isEmpty()) {
      // No list selected - show empty state
      contentPane.getChildren().add(new EmptyStateView());
    } else {
      // List selected - show its contents
      GroceryList selectedList = appStateService.getSelectedList().get();
      displayListContent(selectedList);
    }
  }

  /**
   * Displays the content of the given list in the content area.
   */
  private void displayListContent(GroceryList list) {
    // Create container for content
    VBox contentContainer = new VBox(10); // 10px spacing

    // Add list header
    ListHeaderView header = new ListHeaderView(list.getName());

    // Create scrollable area for items
    VBox itemsContainer = new VBox(5); // 5px spacing between items

    for (GroceryItem item : list.getItems()) {
      ItemRowView itemView = new ItemRowView(
          item.getName(),
          item.getQuantity(),
          item.isChecked()
      );
      itemsContainer.getChildren().add(itemView);
    }

    ScrollPane scrollPane = new ScrollPane(itemsContainer);
    scrollPane.setFitToWidth(true);
    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

    contentContainer.getChildren().addAll(header, scrollPane);

    // Replace contentPane children
    contentPane.getChildren().add(contentContainer);
  }
}
