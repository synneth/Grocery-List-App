package no.ntnu.it1901.group12.ui;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import no.ntnu.it1901.group12.core.model.GroceryItem;
import no.ntnu.it1901.group12.core.model.GroceryList;
import no.ntnu.it1901.group12.core.model.Group;
import no.ntnu.it1901.group12.ui.components.EditPanelView;
import no.ntnu.it1901.group12.ui.components.EmptyStateView;
import no.ntnu.it1901.group12.ui.components.GroupItemView;
import no.ntnu.it1901.group12.ui.components.ItemRowView;
import no.ntnu.it1901.group12.ui.components.ListHeaderView;
import no.ntnu.it1901.group12.ui.components.ListItemView;
import no.ntnu.it1901.group12.ui.service.AppStateService;
import no.ntnu.it1901.group12.ui.viewmodel.GroceryItemViewModel;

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

  @FXML
  private HBox sidebarButtonBar;

  @FXML
  private ScrollPane sidebarScrollPane;

  private AppStateService appStateService;

  // Track UI components and their corresponding model objects
  private final Map<ListItemView, GroceryList> listViewMap = new HashMap<>();
  private final Map<GroupItemView, Group> groupViewMap = new HashMap<>();
  private final Map<Group, Boolean> groupExpandedState = new HashMap<>();
  private final Map<GroceryItem, GroceryItemViewModel> itemViewModelMap = new HashMap<>();

  // Edit panel for grocery items
  private EditPanelView editPanel;
  private boolean editPanelOpen = false;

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
    setupSidebarButtons();
    setupEditPanel();
    setupKeyboardHandlers();

    // Allow clicking empty space to end inline editing
    makeBackgroundFocusable(contentPane);
    makeBackgroundFocusable(sidebarPane);

    loadSidebar();
    refreshContentArea();
  }

  // ===== AI-GENERATED START =====
  /**
   *
   * <p>This button creation and styling was developed through iterative collaboration
   * with Claude Code, refining the layout and styling through back-and-forth discussion.
   */

  /**
   * Sets up the edit panel and adds it to the content pane.
   */
  private void setupEditPanel() {
    // Edit panel will be created on-demand when first needed
    // This avoids creating ViewModels before items exist
  }

  /**
   * Sets up keyboard event handlers for the main window.
   */
  private void setupKeyboardHandlers() {
    contentPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
      if (newScene != null) {
        newScene.setOnKeyPressed(event -> {
          if (event.getCode() == KeyCode.ESCAPE && editPanelOpen) {
            closeEditPanel();
            event.consume();
          }
        });
      }
    });
  }

  // Creates and configures the sidebar action buttons.
  private void setupSidebarButtons() {
    // Create "New Group" button
    Button newGroupButton = createActionButton(
        FontAwesomeIcons.PLUS_FOLDER,
        "New group",
        this::handleNewGroup
    );

    // Create "New List" button
    Button newListButton = createActionButton(
        FontAwesomeIcons.PLUS_LIST,
        "New list",
        this::handleNewList
    );

    // Add buttons to button bar (equal width)
    HBox.setHgrow(newGroupButton, Priority.ALWAYS);
    HBox.setHgrow(newListButton, Priority.ALWAYS);
    newGroupButton.setMaxWidth(Double.MAX_VALUE);
    newListButton.setMaxWidth(Double.MAX_VALUE);

    sidebarButtonBar.getChildren().addAll(newGroupButton, newListButton);
  }

  /**
   * Creates a styled action button with icon and text.
   */
  private Button createActionButton(String iconCode, String text, Runnable action) {
    // Create icon label
    Label icon = FontAwesomeIcon.createIcon(iconCode, 14);
    icon.setStyle("-fx-text-fill: #606060;");

    // Create text label
    Label label = new Label(text);
    label.setStyle("-fx-font-size: 13px; -fx-text-fill: #606060;");

    // Create button graphic (icon + text)
    HBox graphic = new HBox(8, icon, label);
    graphic.setAlignment(Pos.CENTER);

    // Create button
    Button button = new Button();
    button.setGraphic(graphic);
    button.setStyle(
        "-fx-background-color: white; " +
        "-fx-border-color: #d0d0d0; " +
        "-fx-border-radius: 4; " +
        "-fx-background-radius: 4; " +
        "-fx-padding: 8 16; " +
        "-fx-cursor: hand;"
    );

    // Set hover style
    button.setOnMouseEntered(e -> button.setStyle(
        "-fx-background-color: #f5f5f5; " +
        "-fx-border-color: #b0b0b0; " +
        "-fx-border-radius: 4; " +
        "-fx-background-radius: 4; " +
        "-fx-padding: 8 16; " +
        "-fx-cursor: hand;"
    ));
    button.setOnMouseExited(e -> button.setStyle(
        "-fx-background-color: white; " +
        "-fx-border-color: #d0d0d0; " +
        "-fx-border-radius: 4; " +
        "-fx-background-radius: 4; " +
        "-fx-padding: 8 16; " +
        "-fx-cursor: hand;"
    ));

    // Set click handler
    button.setOnAction(e -> action.run());

    return button;
  }

  /**
   * Makes a region focusable to allow clicking empty space to end inline editing.
   *
   * <p>The region is focusable but shows no visible focus indicator. When clicked, it requests
   * focus, which causes any active TextField to lose focus and trigger its auto-save mechanism.
   *
   * @param region the region to make focusable
   */
  private void makeBackgroundFocusable(javafx.scene.layout.Region region) {
    region.setFocusTraversable(true);
    region.setStyle("-fx-focus-color: transparent;");
    region.setOnMouseClicked(e -> region.requestFocus());
  }

  /**
   * Handles "New List" button click - creates a new ungrouped list.
   */
  private void handleNewList() {
    String name = generateUntitledListName();
    GroceryList newList = appStateService.addList(name);
    appStateService.selectList(newList);
    loadSidebar();
    refreshContentArea();
    // Defer scrolling until after UI layout completes (double runLater for slower environments)
    Platform.runLater(() -> Platform.runLater(() -> scrollToList(newList)));
  }

  /**
   * Handles "New Group" button click - creates a new group.
   */
  private void handleNewGroup() {
    String name = generateUntitledGroupName();
    Group newGroup = appStateService.addGroup(name);
    loadSidebar();
    // Defer scrolling until after UI layout completes (double runLater for slower environments)
    Platform.runLater(() -> Platform.runLater(() -> scrollToGroup(newGroup)));
  }

  /**
   * Generates a unique "Untitled list X" name.
   */
  private String generateUntitledListName() {
    Pattern pattern = Pattern.compile("^Untitled list (\\d+)$");
    int maxNumber = 0;

    // Check ungrouped lists
    for (GroceryList list : appStateService.getUngroupedLists()) {
      Matcher matcher = pattern.matcher(list.getName());
      if (matcher.matches()) {
        maxNumber = Math.max(maxNumber, Integer.parseInt(matcher.group(1)));
      }
    }

    // Check lists in groups
    for (Group group : appStateService.getGroups()) {
      for (GroceryList list : group.getLists()) {
        Matcher matcher = pattern.matcher(list.getName());
        if (matcher.matches()) {
          maxNumber = Math.max(maxNumber, Integer.parseInt(matcher.group(1)));
        }
      }
    }

    return "Untitled list " + (maxNumber + 1);
  }

  /**
   * Generates a unique "Untitled group X" name.
   */
  private String generateUntitledGroupName() {
    Pattern pattern = Pattern.compile("^Untitled group (\\d+)$");
    int maxNumber = 0;

    for (Group group : appStateService.getGroups()) {
      Matcher matcher = pattern.matcher(group.getName());
      if (matcher.matches()) {
        maxNumber = Math.max(maxNumber, Integer.parseInt(matcher.group(1)));
      }
    }

    return "Untitled group " + (maxNumber + 1);
  }

  /**
   * Scrolls sidebar to make the given list visible.
   */
  private void scrollToList(GroceryList list) {
    for (Map.Entry<ListItemView, GroceryList> entry : listViewMap.entrySet()) {
      if (entry.getValue().equals(list)) {
        scrollToNode(entry.getKey());
        return;
      }
    }
  }

  /**
   * Scrolls sidebar to make the given group visible.
   */
  private void scrollToGroup(Group group) {
    for (Map.Entry<GroupItemView, Group> entry : groupViewMap.entrySet()) {
      if (entry.getValue().equals(group)) {
        scrollToNode(entry.getKey());
        return;
      }
    }
  }

  /**
   * Scrolls sidebar to make a specific node fully visible.
   */
  private void scrollToNode(javafx.scene.Node node) {
    double contentHeight = sidebarScrollPane.getContent().getBoundsInLocal().getHeight();
    double viewportHeight = sidebarScrollPane.getViewportBounds().getHeight();

    // Get node position (bottom edge)
    double nodeBottom = node.getBoundsInParent().getMaxY();

    // Calculate scroll position to show node at bottom of viewport
    double targetScroll = nodeBottom - viewportHeight;

    // Clamp to valid range [0, contentHeight - viewportHeight]
    double maxScroll = contentHeight - viewportHeight;
    targetScroll = Math.max(0, Math.min(targetScroll, maxScroll));

    // Convert to vvalue (0.0 to 1.0)
    double vvalue = maxScroll > 0 ? targetScroll / maxScroll : 0;
    sidebarScrollPane.setVvalue(vvalue);
  }

  /**
   * Loads the sidebar with all lists and groups from AppStateService.
   */
  private void loadSidebar() {
    sidebarPane.getChildren().clear();
    listViewMap.clear();
    groupViewMap.clear();

    // Add sidebar items in insertion order (lists and groups interleaved)
    for (Object item : appStateService.getSidebarItems()) {
      if (item instanceof GroceryList) {
        // Ungrouped list
        GroceryList list = (GroceryList) item;
        ListItemView listView = createListItemView(list);
        sidebarPane.getChildren().add(listView);
        listViewMap.put(listView, list);
      } else if (item instanceof Group) {
        // Group
        Group group = (Group) item;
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

        // Set up rename callback
        groupView.setOnRename((oldName, newName) -> handleGroupRename(group, groupView, oldName, newName));

        sidebarPane.getChildren().add(groupView);
        groupViewMap.put(groupView, group);
      }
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

    // Set up rename callback
    listView.setOnRename((oldName, newName) -> handleListRename(list, listView, oldName, newName));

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
    header.setOnRename((oldName, newName) -> handleListHeaderRename(list, header, oldName, newName));

    // Create scrollable area for items
    VBox itemsContainer = new VBox(5); // 5px spacing between items

    for (GroceryItem item : list.getItems()) {
      ItemRowView itemView = new ItemRowView(
          item.getName(),
          item.getQuantity(),
          item.isChecked()
      );

      // Wire click handler to open edit panel (excluding checkbox clicks)
      itemView.setOnMouseClicked(event -> {
        // TODO: Detect if click was on checkbox and skip opening panel
        // For now, any click opens the panel
        openEditPanelForItem(item, selectedList);
        event.consume();
      });

      itemsContainer.getChildren().add(itemView);
    }

    ScrollPane scrollPane = new ScrollPane(itemsContainer);
    scrollPane.setFitToWidth(true);
    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
    scrollPane.setFocusTraversable(false); // Prevent focus border on empty scroll area
    scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); // Remove default border

    contentContainer.getChildren().addAll(header, scrollPane);

    // Replace contentPane children
    contentPane.getChildren().add(contentContainer);
  }

  /**
   * Handles rename request for a list.
   */
  private void handleListRename(GroceryList list, ListItemView listView, String oldName, String newName) {
    boolean success = appStateService.renameList(list, newName);
    if (success) {
      // Update UI to reflect new name
      listView.updateName(list.getName());
      // Refresh content area if this list is selected (to update header)
      if (appStateService.getSelectedList().isPresent() &&
          appStateService.getSelectedList().get().equals(list)) {
        refreshContentArea();
      }
    }
    // If rename failed (validation error), listView will revert to old name automatically
  }

  /**
   * Handles rename request for a group.
   */
  private void handleGroupRename(Group group, GroupItemView groupView, String oldName, String newName) {
    boolean success = appStateService.renameGroup(group, newName);
    if (success) {
      // Update UI to reflect new name
      groupView.updateName(group.getName());
    }
    // If rename failed (validation error), groupView will revert to old name automatically
  }

  /**
   * Handles rename request for a list from the header in the main content area.
   */
  private void handleListHeaderRename(GroceryList list, ListHeaderView headerView, String oldName, String newName) {
    boolean success = appStateService.renameList(list, newName);
    if (success) {
      // Update header to reflect new name
      headerView.updateName(list.getName());
      // Refresh sidebar to show updated name there too
      loadSidebar();
    }
    // If rename failed (validation error), headerView will revert to old name automatically
  }

  /**
   * Opens the edit panel for the given grocery item.
   *
   * @param item the item to edit
   * @param list the list containing the item
   */
  public void openEditPanelForItem(GroceryItem item, GroceryList list) {
    if (editPanelOpen) {
      closeEditPanel();
    }

    // Get or create ViewModel for this item
    GroceryItemViewModel viewModel = itemViewModelMap.computeIfAbsent(
        item,
        i -> new GroceryItemViewModel(i, appStateService)
    );

    // Create edit panel
    editPanel = new EditPanelView(viewModel);
    editPanel.setTranslateX(320); // Start off-screen

    // Wire chevron icon to close panel
    editPanel.getChevronIcon().setOnMouseClicked(event -> closeEditPanel());

    // Add panel to content pane (on top of existing content)
    contentPane.getChildren().add(editPanel);

    // Show panel with animation
    editPanel.show();
    editPanelOpen = true;

    // Setup click-outside-to-close behavior
    setupClickOutsideToClose();
  }

  /**
   * Closes the edit panel if it's currently open.
   */
  public void closeEditPanel() {
    if (editPanel != null && editPanelOpen) {
      editPanel.hide();
      editPanelOpen = false;

      // Remove panel from content pane after animation completes
      Platform.runLater(() -> {
        try {
          Thread.sleep(200); // Wait for animation to complete
          contentPane.getChildren().remove(editPanel);
          editPanel = null;
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      });
    }
  }

  /**
   * Sets up click-outside-to-close behavior for the edit panel.
   */
  private void setupClickOutsideToClose() {
    contentPane.setOnMouseClicked(event -> {
      if (editPanelOpen && !editPanel.contains(editPanel.sceneToLocal(event.getSceneX(), event.getSceneY()))) {
        closeEditPanel();
      }
    });

    sidebarPane.setOnMouseClicked(event -> {
      if (editPanelOpen) {
        closeEditPanel();
      }
    });
  }
}

// ===== AI-GENERATED END =====
