package no.ntnu.it1901.group12.ui;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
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
import no.ntnu.it1901.group12.restserver.service.AppStateService;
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
  private final Map<GroceryItem, ItemRowView> itemRowViewMap = new HashMap<>();
  private ContextMenu currentContextMenu; // Track currently open context menu

  // Edit panel for grocery items
  private EditPanelView editPanel;
  private boolean editPanelOpen = false;
  private HBox mainLayout; // Wrapper for content and edit panel
  private VBox itemsContainer; // Container for item rows (for dynamic updates)

  // Track checked item count for reactive button state
  private IntegerProperty checkedItemCount;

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
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "Service is intentionally stored for dependency injection pattern")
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
   * Only scrolls if the node is currently outside the visible viewport.
   */
  private void scrollToNode(javafx.scene.Node node) {
    double contentHeight = sidebarScrollPane.getContent().getBoundsInLocal().getHeight();
    double viewportHeight = sidebarScrollPane.getViewportBounds().getHeight();
    double maxScroll = contentHeight - viewportHeight;

    // Get current viewport scroll position
    double currentVvalue = sidebarScrollPane.getVvalue();
    double currentScrollTop = currentVvalue * maxScroll;
    double currentScrollBottom = currentScrollTop + viewportHeight;

    // Get node position relative to the scroll pane's content (sidebarPane)
    // This handles both top-level items and items nested inside groups
    javafx.geometry.Bounds nodeBoundsInContent = sidebarPane.sceneToLocal(node.localToScene(node.getBoundsInLocal()));
    double nodeTop = nodeBoundsInContent.getMinY();
    double nodeBottom = nodeBoundsInContent.getMaxY();

    // Check if node is already fully visible
    if (nodeTop >= currentScrollTop && nodeBottom <= currentScrollBottom) {
      // Node is already visible - don't scroll
      return;
    }

    // Node is outside viewport - scroll to make it visible
    double targetScroll;
    if (nodeBottom > currentScrollBottom) {
      // Node is below viewport - scroll to show it at bottom
      targetScroll = nodeBottom - viewportHeight;
    } else {
      // Node is above viewport - scroll to show it at top
      targetScroll = nodeTop;
    }

    // Clamp to valid range [0, maxScroll]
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

        // Set up context menu callback
        groupView.setContextMenuHandler(view -> buildGroupContextMenu(group, view));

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

    // Set up click handler for list selection (left-click only)
    listView.setOnMouseClicked(event -> {
      if (event.getButton() == javafx.scene.input.MouseButton.PRIMARY) {
        handleListSelection(list);
      }
    });

    // Set up rename callback
    listView.setOnRename((oldName, newName) -> handleListRename(list, listView, oldName, newName));

    // Set up context menu callback
    listView.setContextMenuHandler(view -> buildListContextMenu(list, view));

    return listView;
  }

  /**
   * Handles list selection when a list is clicked.
   */
  private void handleListSelection(GroceryList list) {
    // Close edit panel when switching to a different list
    if (editPanelOpen) {
      closeEditPanel();
    }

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
    itemRowViewMap.clear(); // Clear item row view tracking when rebuilding UI

    if (appStateService.getSelectedList().isEmpty()) {
      // No list selected - show empty state wrapped in HBox for consistency
      mainLayout = new HBox(0);
      EmptyStateView emptyState = new EmptyStateView();
      HBox.setHgrow(emptyState, Priority.ALWAYS);
      mainLayout.getChildren().add(emptyState);
      contentPane.getChildren().add(mainLayout);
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
    // Create main layout wrapper (for content + edit panel)
    mainLayout = new HBox(0); // No spacing between content and panel

    // Create container for content
    VBox contentContainer = new VBox(10); // 10px spacing
    HBox.setHgrow(contentContainer, Priority.ALWAYS); // Content expands to fill available space

    // Add list header
    ListHeaderView header = new ListHeaderView(list.getName());
    header.setOnRename((oldName, newName) -> handleListHeaderRename(list, header, oldName, newName));

    // Create scrollable area for items
    this.itemsContainer = new VBox(5); // 5px spacing between items (store reference for dynamic updates)

    // Initialize checked item count for reactive button state
    int initialCheckedCount = 0;
    for (GroceryItem item : list.getItems()) {
      if (item.isChecked()) {
        initialCheckedCount++;
      }
    }
    this.checkedItemCount = new SimpleIntegerProperty(initialCheckedCount);

    for (GroceryItem item : list.getItems()) {
      // Get or create ViewModel for this item (shared with EditPanelView)
      GroceryItemViewModel viewModel = itemViewModelMap.computeIfAbsent(
          item,
          i -> new GroceryItemViewModel(i, appStateService)
      );

      // Add listener to track checked state changes for button reactivity
      viewModel.checkedProperty().addListener((obs, wasChecked, isChecked) -> {
        if (isChecked && !wasChecked) {
          checkedItemCount.set(checkedItemCount.get() + 1);
        } else if (!isChecked && wasChecked) {
          checkedItemCount.set(checkedItemCount.get() - 1);
        }
      });

      // Create ItemRowView with ViewModel (auto-binds for live updates)
      ItemRowView itemView = new ItemRowView(viewModel);

      // Wire click handler to open edit panel (left-click only, excluding checkbox clicks)
      itemView.setOnMouseClicked(event -> {
        // Only respond to left-clicks (not right-clicks for context menu)
        if (event.getButton() != javafx.scene.input.MouseButton.PRIMARY) {
          return;
        }
        // Don't open panel if click was on checkbox (checkbox handles its own click via ViewModel)
        if (event.getTarget() == itemView.getCheckboxIcon()) {
          return; // Checkbox click already handled by ViewModel
        }
        openEditPanelForItem(item, list);
        event.consume();
      });

      // Wire context menu handler
      itemView.setContextMenuHandler(view -> buildItemContextMenu(item, list, view));

      itemsContainer.getChildren().add(itemView);
      itemRowViewMap.put(item, itemView); // Track for dynamic updates
    }

    ScrollPane scrollPane = new ScrollPane(itemsContainer);
    scrollPane.setFitToWidth(true);
    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
    scrollPane.setFocusTraversable(false); // Prevent focus border on empty scroll area
    scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"); // Remove default border
    VBox.setVgrow(scrollPane, Priority.ALWAYS); // Let scrollPane expand to fill available space

    // Create button bar with "Add item" and "Clear completed" buttons
    Button addItemButton = createActionButton(
        FontAwesomeIcons.CIRCLE_PLUS,
        "Add item",
        () -> handleAddItem(list)
    );

    Button clearCompletedButton = createActionButton(
        FontAwesomeIcons.CIRCLE_MINUS,
        "Clear completed",
        () -> handleClearCompleted(list)
    );

    // Bind button disable property to checked item count (disabled when count == 0)
    clearCompletedButton.disableProperty().bind(checkedItemCount.isEqualTo(0));

    // Add disabled styling
    clearCompletedButton.disabledProperty().addListener((obs, wasDisabled, isDisabled) -> {
      if (isDisabled) {
        clearCompletedButton.setStyle(
            "-fx-background-color: #f5f5f5; " +
            "-fx-border-color: #e0e0e0; " +
            "-fx-border-radius: 4; " +
            "-fx-background-radius: 4; " +
            "-fx-padding: 8 16; " +
            "-fx-opacity: 0.5; " +
            "-fx-cursor: default;"
        );
      } else {
        clearCompletedButton.setStyle(
            "-fx-background-color: white; " +
            "-fx-border-color: #d0d0d0; " +
            "-fx-border-radius: 4; " +
            "-fx-background-radius: 4; " +
            "-fx-padding: 8 16; " +
            "-fx-cursor: hand;"
        );
      }
    });

    // Create HBox to hold both buttons with equal widths
    HBox buttonBar = new HBox(10, addItemButton, clearCompletedButton);
    HBox.setHgrow(addItemButton, Priority.ALWAYS);
    HBox.setHgrow(clearCompletedButton, Priority.ALWAYS);
    addItemButton.setMaxWidth(Double.MAX_VALUE);
    clearCompletedButton.setMaxWidth(Double.MAX_VALUE);

    contentContainer.getChildren().addAll(header, scrollPane, buttonBar);

    // Add content container to main layout
    mainLayout.getChildren().add(contentContainer);

    // Add main layout to contentPane
    contentPane.getChildren().add(mainLayout);
  }

  /**
   * Handles rename request for a list.
   */
  @SuppressWarnings("PMD.UnusedFormalParameter")
  private void handleListRename(GroceryList list, ListItemView listView, String oldName,
      String newName) {
    boolean success = appStateService.renameList(list, newName);
    if (success) {
      // Update UI to reflect new name
      listView.updateName(list.getName());
      // Refresh content area if this list is selected (to update header)
      // Skip refresh if edit panel is open to avoid destroying it
      if (appStateService.getSelectedList().isPresent()
          && appStateService.getSelectedList().get().equals(list)
          && !editPanelOpen) {
        refreshContentArea();
      }
    }
    // If rename failed (validation error), listView will revert to old name automatically
  }

  /**
   * Handles rename request for a group.
   */
  @SuppressWarnings("PMD.UnusedFormalParameter")
  private void handleGroupRename(Group group, GroupItemView groupView, String oldName,
      String newName) {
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
  @SuppressWarnings("PMD.UnusedFormalParameter")
  private void handleListHeaderRename(GroceryList list, ListHeaderView headerView,
      String oldName, String newName) {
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
   * Handles adding a new item to a list.
   *
   * @param list the list to add the item to
   */
  private void handleAddItem(GroceryList list) {
    // Create new item with default name
    GroceryItem newItem = new GroceryItem("New item");

    // Add to list via service
    appStateService.addItemToList(list, newItem);

    // Update sidebar item count
    updateListItemCount(list);

    if (editPanelOpen) {
      // Panel is open - add item row dynamically and switch to new item
      addItemRowView(newItem, list);
      openEditPanelForItem(newItem, list);
    } else {
      // Panel is closed - refresh UI to show new item, then open panel
      refreshContentArea();
      openEditPanelForItem(newItem, list);
    }
  }

  /**
   * Handles clearing all completed items from a list.
   *
   * @param list the list to clear completed items from
   */
  private void handleClearCompleted(GroceryList list) {
    // Count checked items
    int checkedCount = 0;
    for (GroceryItem item : list.getItems()) {
      if (item.isChecked()) {
        checkedCount++;
      }
    }

    // If no checked items, do nothing
    if (checkedCount == 0) {
      return;
    }

    // Show confirmation dialog
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle("Clear Completed");
    alert.setHeaderText(null);
    alert.setContentText("Remove " + checkedCount + " completed item" + (checkedCount > 1 ? "s" : "") + "?");

    // Customize button text
    ButtonType cancelButton = new ButtonType("Cancel");
    ButtonType removeButton = new ButtonType("Remove");
    alert.getButtonTypes().setAll(cancelButton, removeButton);

    // Show dialog and wait for user response
    alert.showAndWait().ifPresent(response -> {
      if (response == removeButton) {
        // User confirmed - remove checked items
        java.util.List<GroceryItem> removedItems = appStateService.removeCheckedItemsFromList(list);

        // Update sidebar item count
        updateListItemCount(list);

        // Remove item rows from UI dynamically (preserves edit panel)
        for (GroceryItem removedItem : removedItems) {
          removeItemRowView(removedItem);
        }

        // Reset checked count to 0 (all checked items have been removed)
        checkedItemCount.set(0);

        // Close edit panel ONLY if the edited item was deleted
        if (editPanelOpen && removedItems.contains(editPanel.getViewModel().getItem())) {
          closeEditPanel();
        }
      }
      // If user clicked Cancel, do nothing
    });
  }

  /**
   * Handles deletion of a grocery item with confirmation dialog.
   *
   * @param item the item to delete
   * @param list the list containing the item
   */
  private void handleDeleteItem(GroceryItem item, GroceryList list) {
    // Show confirmation dialog
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle("Delete Item");
    alert.setHeaderText(null);
    alert.setContentText("Delete '" + item.getName() + "'?");

    // Customize button text
    ButtonType cancelButton = new ButtonType("Cancel");
    ButtonType deleteButton = new ButtonType("Delete");
    alert.getButtonTypes().setAll(cancelButton, deleteButton);

    // Show dialog and wait for user response
    alert.showAndWait().ifPresent(response -> {
      if (response == deleteButton) {
        // User confirmed deletion
        removeItemRowView(item);
        appStateService.removeItemFromList(list, item);
        updateListItemCount(list);

        // Only close edit panel if we're deleting the item currently being edited
        if (editPanelOpen && editPanel.getViewModel().getItem().equals(item)) {
          closeEditPanel();
        }
      }
      // If user clicked Cancel, do nothing
    });
  }

  /**
   * Opens the edit panel for the given grocery item.
   *
   * @param item the item to edit
   * @param list the list containing the item
   */
  public void openEditPanelForItem(GroceryItem item, GroceryList list) {
    // Get or create ViewModel for this item
    GroceryItemViewModel viewModel = itemViewModelMap.computeIfAbsent(
        item,
        i -> new GroceryItemViewModel(i, appStateService)
    );

    if (editPanelOpen) {
      // Panel already open - just swap the ViewModel (instant switching)
      editPanel.setViewModel(viewModel);

      // Re-wire trash icon for the new item
      editPanel.getTrashIcon().setOnMouseClicked(event -> handleDeleteItem(item, list));
    } else {
      // Panel not open - create and show it with animation
      editPanel = new EditPanelView(viewModel);
      editPanel.setTranslateX(320); // Start off-screen to the right

      // Wire chevron icon to close panel
      editPanel.getChevronIcon().setOnMouseClicked(event -> closeEditPanel());

      // Wire trash icon to delete item
      editPanel.getTrashIcon().setOnMouseClicked(event -> handleDeleteItem(item, list));

      // Add panel to main layout (content shrinks automatically)
      mainLayout.getChildren().add(editPanel);

      // Show panel with animation
      editPanel.show();
      editPanelOpen = true;
    }
  }

  /**
   * Closes the edit panel if it's currently open.
   */
  public void closeEditPanel() {
    if (editPanel != null && editPanelOpen) {
      editPanel.hide();
      editPanelOpen = false;

      // Remove panel from main layout after animation completes
      Platform.runLater(() -> {
        try {
          Thread.sleep(200); // Wait for animation to complete
          mainLayout.getChildren().remove(editPanel);
          editPanel = null;
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      });
    }
  }

  /**
   * Updates the item count for a specific list in the sidebar.
   *
   * @param list the list whose count should be updated
   */
  private void updateListItemCount(GroceryList list) {
    for (Map.Entry<ListItemView, GroceryList> entry : listViewMap.entrySet()) {
      if (entry.getValue().equals(list)) {
        entry.getKey().updateCount(list.getItemCount());
        return;
      }
    }
  }

  /**
   * Adds a new item row to the UI without full refresh.
   *
   * <p>This method dynamically creates and adds an ItemRowView for the given item,
   * enabling instant visual updates when items are added while the edit panel is open.
   *
   * @param item the item to add to the UI
   * @param list the list containing the item
   */
  private void addItemRowView(GroceryItem item, GroceryList list) {
    // Get or create ViewModel for this item (shared with EditPanelView)
    GroceryItemViewModel viewModel = itemViewModelMap.computeIfAbsent(
        item,
        i -> new GroceryItemViewModel(i, appStateService)
    );

    // Add listener to track checked state changes for button reactivity
    viewModel.checkedProperty().addListener((obs, wasChecked, isChecked) -> {
      if (isChecked && !wasChecked) {
        checkedItemCount.set(checkedItemCount.get() + 1);
      } else if (!isChecked && wasChecked) {
        checkedItemCount.set(checkedItemCount.get() - 1);
      }
    });

    // Create ItemRowView with ViewModel (auto-binds for live updates)
    ItemRowView itemView = new ItemRowView(viewModel);

    // Wire click handler to open edit panel (left-click only, excluding checkbox clicks)
    itemView.setOnMouseClicked(event -> {
      // Only respond to left-clicks (not right-clicks for context menu)
      if (event.getButton() != javafx.scene.input.MouseButton.PRIMARY) {
        return;
      }
      // Don't open panel if click was on checkbox (checkbox handles its own click via ViewModel)
      if (event.getTarget() == itemView.getCheckboxIcon()) {
        return; // Checkbox click already handled by ViewModel
      }
      openEditPanelForItem(item, list);
      event.consume();
    });

    // Wire context menu handler
    itemView.setContextMenuHandler(view -> buildItemContextMenu(item, list, view));

    // Add to container and track in map
    itemsContainer.getChildren().add(itemView);
    itemRowViewMap.put(item, itemView);
  }

  /**
   * Removes an item row from the UI without full refresh.
   *
   * <p>This method dynamically removes the ItemRowView for the given item,
   * enabling instant visual updates when items are deleted.
   *
   * @param item the item to remove from the UI
   */
  private void removeItemRowView(GroceryItem item) {
    ItemRowView itemView = itemRowViewMap.get(item);
    if (itemView != null) {
      // Adjust checked count if removing a checked item
      if (item.isChecked() && checkedItemCount != null) {
        checkedItemCount.set(checkedItemCount.get() - 1);
      }

      // Remove from container
      itemsContainer.getChildren().remove(itemView);

      // Clean up maps
      itemRowViewMap.remove(item);
      itemViewModelMap.remove(item);
    }
  }

  /**
   * Builds and shows the context menu for a list item.
   */
  private void buildListContextMenu(GroceryList list, ListItemView listView) {
    // Close any existing context menu first
    if (currentContextMenu != null && currentContextMenu.isShowing()) {
      currentContextMenu.hide();
    }

    ContextMenu contextMenu = new ContextMenu();
    currentContextMenu = contextMenu;

    // Rename menu item
    MenuItem renameItem = new MenuItem("Rename");
    Label renameIcon = FontAwesomeIcon.createIcon(FontAwesomeIcons.EDIT, 14);
    renameIcon.setStyle("-fx-text-fill: #606060;");
    renameItem.setGraphic(renameIcon);
    renameItem.setOnAction(e -> listView.triggerRename());

    // Move to Group submenu
    Menu moveMenu = new Menu("Move to Group");
    Label moveIcon = FontAwesomeIcon.createIcon(FontAwesomeIcons.MOVE_LIST, 14);
    moveIcon.setStyle("-fx-text-fill: #606060;");
    moveMenu.setGraphic(moveIcon);

    // Build move submenu items
    Optional<Group> currentParent = appStateService.findParentGroup(list);

    // Add "Ungrouped" option if list is currently in a group
    if (currentParent.isPresent()) {
      MenuItem ungroupedItem = new MenuItem("Ungrouped");
      ungroupedItem.setOnAction(e -> {
        appStateService.moveListToUngrouped(list);
        loadSidebar();
        // Defer scrolling until after UI layout completes
        Platform.runLater(() -> Platform.runLater(() -> scrollToList(list)));
      });
      moveMenu.getItems().add(ungroupedItem);
    }

    // Add all groups except current parent
    for (Group group : appStateService.getGroups()) {
      if (currentParent.isEmpty() || !currentParent.get().equals(group)) {
        MenuItem groupItem = new MenuItem(group.getName());
        groupItem.setOnAction(e -> {
          appStateService.addListToGroup(list, group);
          groupExpandedState.put(group, true); // Auto-expand target group
          loadSidebar();
          // Defer scrolling until after UI layout completes
          Platform.runLater(() -> Platform.runLater(() -> scrollToList(list)));
        });
        moveMenu.getItems().add(groupItem);
      }
    }

    // Delete menu item
    MenuItem deleteItem = new MenuItem("Delete");
    Label deleteIcon = FontAwesomeIcon.createIcon(FontAwesomeIcons.TRASH_CAN, 14);
    deleteIcon.setStyle("-fx-text-fill: #606060;");
    deleteItem.setGraphic(deleteIcon);
    deleteItem.setOnAction(e -> handleDeleteList(list));

    contextMenu.getItems().addAll(renameItem, moveMenu, deleteItem);
    contextMenu.show(listView, javafx.geometry.Side.BOTTOM, 0, 0);
  }

  /**
   * Handles delete list with confirmation dialog.
   */
  private void handleDeleteList(GroceryList list) {
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle("Delete List");
    alert.setHeaderText(null);
    alert.setContentText("Delete '" + list.getName() + "' and all its items?");

    ButtonType result = alert.showAndWait().orElse(ButtonType.CANCEL);
    if (result == ButtonType.OK) {
      // Check if we're deleting the currently selected list
      boolean isDeletingSelectedList = appStateService.getSelectedList()
          .map(selected -> selected.equals(list))
          .orElse(false);

      appStateService.removeList(list);
      loadSidebar();

      // Only refresh content area if we deleted the selected list
      if (isDeletingSelectedList) {
        refreshContentArea();
      }
    }
  }

  /**
   * Builds and shows the context menu for an item row.
   */
  private void buildItemContextMenu(GroceryItem item, GroceryList list, ItemRowView itemView) {
    // Close any existing context menu first
    if (currentContextMenu != null && currentContextMenu.isShowing()) {
      currentContextMenu.hide();
    }

    ContextMenu contextMenu = new ContextMenu();
    currentContextMenu = contextMenu;

    // Edit menu item
    MenuItem editItem = new MenuItem("Edit");
    Label editIcon = FontAwesomeIcon.createIcon(FontAwesomeIcons.EDIT, 14);
    editIcon.setStyle("-fx-text-fill: #606060;");
    editItem.setGraphic(editIcon);
    editItem.setOnAction(e -> openEditPanelForItem(item, list));

    // Delete menu item
    MenuItem deleteItem = new MenuItem("Delete");
    Label deleteIcon = FontAwesomeIcon.createIcon(FontAwesomeIcons.TRASH_CAN, 14);
    deleteIcon.setStyle("-fx-text-fill: #606060;");
    deleteItem.setGraphic(deleteIcon);
    deleteItem.setOnAction(e -> handleDeleteItem(item, list));

    contextMenu.getItems().addAll(editItem, deleteItem);
    contextMenu.show(itemView, javafx.geometry.Side.BOTTOM, 0, 0);
  }

  /**
   * Builds and shows the context menu for a group item.
   */
  private void buildGroupContextMenu(Group group, GroupItemView groupView) {
    // Close any existing context menu first
    if (currentContextMenu != null && currentContextMenu.isShowing()) {
      currentContextMenu.hide();
    }

    ContextMenu contextMenu = new ContextMenu();
    currentContextMenu = contextMenu;

    // Rename menu item
    MenuItem renameItem = new MenuItem("Rename");
    Label renameIcon = FontAwesomeIcon.createIcon(FontAwesomeIcons.EDIT, 14);
    renameIcon.setStyle("-fx-text-fill: #606060;");
    renameItem.setGraphic(renameIcon);
    renameItem.setOnAction(e -> groupView.triggerRename());

    // New List in Group menu item
    MenuItem newListItem = new MenuItem("New list");
    Label newListIcon = FontAwesomeIcon.createIcon(FontAwesomeIcons.PLUS_LIST, 14);
    newListIcon.setStyle("-fx-text-fill: #606060;");
    newListItem.setGraphic(newListIcon);
    newListItem.setOnAction(e -> handleNewListInGroup(group));

    contextMenu.getItems().addAll(renameItem, newListItem);

    // Add Delete or Ungroup option based on whether group is empty
    if (group.isEmpty()) {
      // Empty group: show Delete option
      MenuItem deleteItem = new MenuItem("Delete");
      Label deleteIcon = FontAwesomeIcon.createIcon(FontAwesomeIcons.TRASH_CAN, 14);
      deleteIcon.setStyle("-fx-text-fill: #606060;");
      deleteItem.setGraphic(deleteIcon);
      deleteItem.setOnAction(e -> handleDeleteGroup(group));
      contextMenu.getItems().add(deleteItem);
    } else {
      // Non-empty group: show Ungroup option
      MenuItem ungroupItem = new MenuItem("Ungroup");
      Label ungroupIcon = FontAwesomeIcon.createIcon(FontAwesomeIcons.UNGROUP, 14);
      ungroupIcon.setStyle("-fx-text-fill: #606060;");
      ungroupItem.setGraphic(ungroupIcon);
      ungroupItem.setOnAction(e -> handleUngroupLists(group));
      contextMenu.getItems().add(ungroupItem);
    }

    contextMenu.show(groupView, javafx.geometry.Side.BOTTOM, 0, 0);
  }

  /**
   * Handles creating a new list within a group.
   */
  private void handleNewListInGroup(Group group) {
    String name = generateUntitledListName();
    GroceryList newList = appStateService.addList(name);
    appStateService.addListToGroup(newList, group);
    appStateService.selectList(newList);

    // Expand group if collapsed
    groupExpandedState.put(group, true);

    loadSidebar();
    refreshContentArea();

    // Defer scrolling and inline edit trigger until after UI layout completes
    Platform.runLater(() -> Platform.runLater(() -> {
      scrollToList(newList);
      // Trigger inline editing on the new list
      for (Map.Entry<ListItemView, GroceryList> entry : listViewMap.entrySet()) {
        if (entry.getValue().equals(newList)) {
          entry.getKey().triggerRename();
          break;
        }
      }
    }));
  }

  /**
   * Handles delete group with confirmation dialog (empty groups only).
   */
  private void handleDeleteGroup(Group group) {
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle("Delete Group");
    alert.setHeaderText(null);
    alert.setContentText("Delete group '" + group.getName() + "'?");

    ButtonType result = alert.showAndWait().orElse(ButtonType.CANCEL);
    if (result == ButtonType.OK) {
      appStateService.removeGroup(group);
      groupExpandedState.remove(group);
      loadSidebar();
    }
  }

  /**
   * Handles ungrouping all lists from a group.
   */
  private void handleUngroupLists(Group group) {
    appStateService.ungroupLists(group);
    groupExpandedState.remove(group);
    loadSidebar();
  }
}

// ===== AI-GENERATED END =====
