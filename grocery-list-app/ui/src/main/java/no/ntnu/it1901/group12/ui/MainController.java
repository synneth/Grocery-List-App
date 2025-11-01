package no.ntnu.it1901.group12.ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import no.ntnu.it1901.group12.core.model.GroceryItem;
import no.ntnu.it1901.group12.core.model.GroceryList;
import no.ntnu.it1901.group12.core.model.Group;
import no.ntnu.it1901.group12.restserver.dto.GroupDto;
import no.ntnu.it1901.group12.restserver.dto.ListDto;
import no.ntnu.it1901.group12.ui.client.HttpException;
import no.ntnu.it1901.group12.ui.client.RestApiClient;
import no.ntnu.it1901.group12.ui.components.EditPanelView;
import no.ntnu.it1901.group12.ui.components.GroupItemView;
import no.ntnu.it1901.group12.ui.components.ItemRowView;
import no.ntnu.it1901.group12.ui.components.ListHeaderView;
import no.ntnu.it1901.group12.ui.components.ListItemView;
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

  private RestApiClient apiClient;

  // Track currently selected list ID for UI state
  private String selectedListId;

  // Track UI components and their corresponding model objects
  private final Map<ListItemView, GroceryList> listViewMap = new HashMap<>();
  private final Map<GroupItemView, Group> groupViewMap = new HashMap<>();
  private final Map<String, Boolean> groupExpandedState = new HashMap<>();
  private ContextMenu currentContextMenu; // Track currently open context menu

  // Temporary cache of ViewModels for the currently displayed list
  // This ensures ItemRowView and EditPanelView share the same ViewModel instance
  private final Map<GroceryItem, GroceryItemViewModel> currentListViewModels = new HashMap<>();

  // Edit panel for grocery items
  private EditPanelView editPanel;
  private boolean editPanelOpen = false;
  private HBox mainLayout; // Wrapper for content and edit panel

  // Store current list to reuse instances when opening edit panel
  private GroceryList currentList;

  // Track checked item count for reactive button state
  private IntegerProperty checkedItemCount;

  // Item search field
  private TextField itemSearchField;

  // Search result indicator label
  private Label searchResultLabel;

  /**
   * Initializes the controller after FXML elements have been injected.
   *
   * <p>This method is automatically called by the FXMLLoader after the FXML file has been loaded
   * and all @FXML annotated fields have been populated.
   */
  @FXML
  public void initialize() {
    // Initialize REST API client
    this.apiClient = new RestApiClient("http://localhost:8080/api");

    // Setup UI components
    setupSidebarButtons();
    setupEditPanel();

    // Allow clicking empty space to end inline editing
    makeBackgroundFocusable(contentPane);
    makeBackgroundFocusable(sidebarPane);

    // Load initial data from REST API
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
    try {
      String name = generateUntitledListName();
      ListDto newListDto = apiClient.createList(name);
      selectedListId = newListDto.getId();
      rebuildUI();
      // Defer scrolling and rename trigger until after UI layout completes
      Platform.runLater(() -> Platform.runLater(() -> scrollToSelectedList(true)));
    } catch (IOException | InterruptedException e) {
      handleNetworkError(e);
    } catch (HttpException e) {
      handleHttpError(e);
    }
  }

  /**
   * Handles "New Group" button click - creates a new group.
   */
  private void handleNewGroup() {
    try {
      String name = generateUntitledGroupName();
      GroupDto newGroupDto = apiClient.createGroup(name);
      String newGroupName = newGroupDto.getName();
      rebuildUI();
      // Defer scrolling and rename trigger until after UI layout completes
      Platform.runLater(() -> Platform.runLater(() -> scrollToGroup(newGroupName)));
    } catch (IOException | InterruptedException e) {
      handleNetworkError(e);
    } catch (HttpException e) {
      handleHttpError(e);
    }
  }

  /**
   * Generates a unique "Untitled list X" name.
   */
  private String generateUntitledListName() {
    try {
      Pattern pattern = Pattern.compile("^Untitled list (\\d+)$");
      int maxNumber = 0;

      // Fetch all lists from REST API
      List<ListDto> allLists = apiClient.getAllLists();

      for (ListDto listDto : allLists) {
        Matcher matcher = pattern.matcher(listDto.getName());
        if (matcher.matches()) {
          maxNumber = Math.max(maxNumber, Integer.parseInt(matcher.group(1)));
        }
      }

      return "Untitled list " + (maxNumber + 1);
    } catch (IOException | InterruptedException | HttpException e) {
      // If we can't fetch lists, just return default name
      return "Untitled list 1";
    }
  }

  /**
   * Generates a unique "Untitled group X" name.
   */
  private String generateUntitledGroupName() {
    try {
      Pattern pattern = Pattern.compile("^Untitled group (\\d+)$");
      int maxNumber = 0;

      // Fetch all groups from REST API
      List<GroupDto> allGroups = apiClient.getAllGroups();

      for (GroupDto groupDto : allGroups) {
        Matcher matcher = pattern.matcher(groupDto.getName());
        if (matcher.matches()) {
          maxNumber = Math.max(maxNumber, Integer.parseInt(matcher.group(1)));
        }
      }

      return "Untitled group " + (maxNumber + 1);
    } catch (IOException | InterruptedException | HttpException e) {
      // If we can't fetch groups, just return default name
      return "Untitled group 1";
    }
  }

  /**
   * Scrolls sidebar to make the currently selected list visible.
   *
   * @param triggerRename whether to trigger inline rename after scrolling
   */
  private void scrollToSelectedList(boolean triggerRename) {
    if (selectedListId == null) {
      return;
    }

    for (Map.Entry<ListItemView, GroceryList> entry : listViewMap.entrySet()) {
      String listId = ListDto.generateId(entry.getValue().getName());
      if (listId.equals(selectedListId)) {
        scrollToNode(entry.getKey());
        // Trigger inline rename after scrolling if requested
        if (triggerRename) {
          Platform.runLater(() -> entry.getKey().triggerRename());
        }
        return;
      }
    }
  }

  /**
   * Scrolls sidebar to make the given group visible.
   *
   * @param groupName the name of the group to scroll to
   */
  private void scrollToGroup(String groupName) {
    for (Map.Entry<GroupItemView, Group> entry : groupViewMap.entrySet()) {
      if (entry.getValue().getName().equals(groupName)) {
        scrollToNode(entry.getKey());
        // Trigger inline rename after scrolling
        Platform.runLater(() -> entry.getKey().triggerRename());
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
   * Loads the sidebar with all lists and groups from REST API.
   */
  private void loadSidebar() {
    try {
      sidebarPane.getChildren().clear();
      listViewMap.clear();
      groupViewMap.clear();

      // Fetch all lists and groups from REST API
      List<ListDto> allListDtos = apiClient.getAllLists();
      List<GroupDto> allGroupDtos = apiClient.getAllGroups();

      // Convert DTOs to domain models (preserve insertion order from server)
      Map<String, GroceryList> listsByName = new HashMap<>();
      for (ListDto dto : allListDtos) {
        GroceryList list = dto.toDomain();
        listsByName.put(list.getName(), list);
      }

      // First, add all groups (iterate DTOs directly to preserve server order)
      for (GroupDto groupDto : allGroupDtos) {
        Group group = groupDto.toDomain();
        GroupItemView groupView = new GroupItemView(group.getName());

        // Add lists within this group
        for (GroceryList list : group.getLists()) {
          ListItemView listView = createListItemView(list);
          groupView.addListItem(listView);
          listViewMap.put(listView, list);
        }

        // Restore expanded state (defaults to collapsed)
        boolean expanded = groupExpandedState.getOrDefault(group.getName(), false);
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

      // Then add ungrouped lists (lists not in any group)
      for (ListDto dto : allListDtos) {
        if (dto.getGroupId() == null) {
          GroceryList list = listsByName.get(dto.getName());
          ListItemView listView = createListItemView(list);
          sidebarPane.getChildren().add(listView);
          listViewMap.put(listView, list);
        }
      }

      // Update selection highlighting
      updateSelectionHighlight();
    } catch (IOException | InterruptedException e) {
      handleNetworkError(e);
    } catch (HttpException e) {
      handleHttpError(e);
    }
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

    selectedListId = ListDto.generateId(list.getName());
    updateSelectionHighlight();
    refreshContentArea();
  }

  /**
   * Handles group expand/collapse toggle.
   */
  private void handleGroupToggle(GroupItemView groupView, Group group) {
    boolean newState = !groupView.isExpanded();
    groupView.setExpanded(newState);
    groupExpandedState.put(group.getName(), newState);
  }

  /**
   * Updates the selection highlight in the sidebar.
   */
  private void updateSelectionHighlight() {
    for (Map.Entry<ListItemView, GroceryList> entry : listViewMap.entrySet()) {
      String listId = ListDto.generateId(entry.getValue().getName());
      boolean isSelected = listId.equals(selectedListId);
      entry.getKey().setSelected(isSelected);
    }
  }

  /**
   * Rebuilds the entire UI by reloading sidebar and content area.
   *
   * <p>This is the standard method to call after any operation that modifies data.
   * It ensures UI is fully synchronized with the server state.
   */
  private void rebuildUI() {
    // Close edit panel if open (will be recreated if needed)
    if (editPanelOpen) {
      closeEditPanel();
    }

    loadSidebar();
    refreshContentArea();
  }

  /**
   * Refreshes the content area based on the currently selected list.
   */
  private void refreshContentArea() {
    contentPane.getChildren().clear();
    currentListViewModels.clear(); // Clear ViewModel cache when switching lists

    if (selectedListId == null) {
      // No list selected - show header with "No list selected" text + empty content area
      mainLayout = new HBox(0);
      VBox contentContainer = new VBox(0); // No spacing for tight layout
      HBox.setHgrow(contentContainer, Priority.ALWAYS);

      // Header shows "No list selected" (ListHeaderView handles null as "No list selected")
      ListHeaderView header = new ListHeaderView(null);
      header.setMenuDisabled(false); // Menu enabled even without list (for future features)

      // Create disabled item search field
      HBox searchField = createItemSearchField();
      itemSearchField.setDisable(true);

      contentContainer.getChildren().addAll(header, searchField);
      // No EmptyStateView - just empty space below search field
      mainLayout.getChildren().add(contentContainer);
      contentPane.getChildren().add(mainLayout);
    } else {
      // List selected - fetch and show its contents
      try {
        ListDto listDto = apiClient.getListById(selectedListId);
        GroceryList list = listDto.toDomain();
        displayListContent(list);
      } catch (IOException | InterruptedException e) {
        handleNetworkError(e);
        selectedListId = null; // Clear selection on error
      } catch (HttpException e) {
        handleHttpError(e);
        selectedListId = null; // Clear selection on error
      }
    }
  }

  /**
   * Creates the item search field with clear button.
   *
   * @return HBox containing the search field
   */
  private HBox createItemSearchField() {
    HBox searchContainer = new HBox(8); // 8px spacing between field and clear button
    searchContainer.setAlignment(Pos.CENTER_LEFT);
    searchContainer.setPadding(new Insets(0, 16, 5, 16)); // 16px horizontal, 5px bottom

    // Create search text field
    itemSearchField = new TextField();
    itemSearchField.setPromptText("Search items...");
    itemSearchField.setStyle(
        "-fx-font-size: 13px; "
        + "-fx-background-color: white; "
        + "-fx-border-color: #d0d0d0; "
        + "-fx-border-radius: 4; "
        + "-fx-background-radius: 4; "
        + "-fx-padding: 6 10; "
        + "-fx-prompt-text-fill: #a0a0a0;"
    );

    // Add focus styling for better UX
    itemSearchField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
      if (itemSearchField.isDisabled()) {
        return; // Don't apply focus styles when disabled
      }
      if (isNowFocused) {
        itemSearchField.setStyle(
            "-fx-font-size: 13px; "
            + "-fx-background-color: white; "
            + "-fx-border-color: #909090; "
            + "-fx-border-radius: 4; "
            + "-fx-background-radius: 4; "
            + "-fx-padding: 6 10; "
            + "-fx-prompt-text-fill: #a0a0a0;"
        );
      } else {
        itemSearchField.setStyle(
            "-fx-font-size: 13px; "
            + "-fx-background-color: white; "
            + "-fx-border-color: #d0d0d0; "
            + "-fx-border-radius: 4; "
            + "-fx-background-radius: 4; "
            + "-fx-padding: 6 10; "
            + "-fx-prompt-text-fill: #a0a0a0;"
        );
      }
    });

    // Add disabled styling
    itemSearchField.disabledProperty().addListener((obs, wasDisabled, isDisabled) -> {
      if (isDisabled) {
        itemSearchField.setStyle(
            "-fx-font-size: 13px; "
            + "-fx-background-color: #f8f8f8; "
            + "-fx-border-color: #e0e0e0; "
            + "-fx-border-radius: 4; "
            + "-fx-background-radius: 4; "
            + "-fx-padding: 6 10; "
            + "-fx-prompt-text-fill: #c0c0c0; "
            + "-fx-opacity: 1.0;"
        );
      } else {
        itemSearchField.setStyle(
            "-fx-font-size: 13px; "
            + "-fx-background-color: white; "
            + "-fx-border-color: #d0d0d0; "
            + "-fx-border-radius: 4; "
            + "-fx-background-radius: 4; "
            + "-fx-padding: 6 10; "
            + "-fx-prompt-text-fill: #a0a0a0;"
        );
      }
    });

    HBox.setHgrow(itemSearchField, Priority.ALWAYS);

    // Create clear button (×)
    Label clearIcon = new Label("×");
    clearIcon.setStyle(
        "-fx-font-size: 20px; "
        + "-fx-font-weight: normal; "
        + "-fx-text-fill: #909090; "
        + "-fx-cursor: hand; "
        + "-fx-padding: 2 6; "
        + "-fx-background-color: transparent; "
        + "-fx-background-radius: 3;"
    );

    // Clear button hover effect
    clearIcon.setOnMouseEntered(e -> clearIcon.setStyle(
        "-fx-font-size: 20px; "
        + "-fx-font-weight: normal; "
        + "-fx-text-fill: #303030; "
        + "-fx-cursor: hand; "
        + "-fx-padding: 2 6; "
        + "-fx-background-color: #f0f0f0; "
        + "-fx-background-radius: 3;"
    ));
    clearIcon.setOnMouseExited(e -> clearIcon.setStyle(
        "-fx-font-size: 20px; "
        + "-fx-font-weight: normal; "
        + "-fx-text-fill: #909090; "
        + "-fx-cursor: hand; "
        + "-fx-padding: 2 6; "
        + "-fx-background-color: transparent; "
        + "-fx-background-radius: 3;"
    ));

    // Clear button click handler
    clearIcon.setOnMouseClicked(e -> {
      itemSearchField.clear();
      itemSearchField.requestFocus();
    });

    // Initially hide clear button
    clearIcon.setVisible(false);
    clearIcon.setManaged(false);

    // Show/hide clear button based on text field content
    itemSearchField.textProperty().addListener((obs, oldText, newText) -> {
      boolean hasText = newText != null && !newText.isEmpty();
      clearIcon.setVisible(hasText);
      clearIcon.setManaged(hasText);
    });

    searchContainer.getChildren().addAll(itemSearchField, clearIcon);
    return searchContainer;
  }

  /**
   * Displays the content of the given list in the content area.
   */
  private void displayListContent(GroceryList list) {
    // Store current list for reusing instances when opening edit panel
    this.currentList = list;

    // Create main layout wrapper (for content + edit panel)
    mainLayout = new HBox(0); // No spacing between content and panel

    // Create container for content
    VBox contentContainer = new VBox(0); // No spacing for tight layout
    HBox.setHgrow(contentContainer, Priority.ALWAYS); // Content expands to fill available space

    // Add list header
    ListHeaderView header = new ListHeaderView(list.getName());
    header.setOnRename((oldName, newName) -> handleListHeaderRename(list, header, oldName, newName));

    // Menu is enabled when list is selected
    header.setMenuDisabled(false);

    // Create item search field
    HBox searchField = createItemSearchField();
    itemSearchField.setDisable(false); // Enable when list is selected

    // Create search result indicator label
    searchResultLabel = new Label();
    searchResultLabel.setStyle(
        "-fx-font-size: 12px; "
        + "-fx-font-style: italic; "
        + "-fx-text-fill: #707070; "
        + "-fx-padding: 0 16 5 16; "
        + "-fx-background-color: transparent;"
    );
    searchResultLabel.setVisible(false); // Hidden by default
    searchResultLabel.setManaged(false); // Don't take up space when hidden

    // Create scrollable area for items
    VBox itemsContainer = new VBox(5); // 5px spacing between items
    itemsContainer.setPadding(new Insets(0, 16, 0, 16)); // 16px horizontal padding to align with header

    // Initialize checked item count for reactive button state
    int initialCheckedCount = 0;
    for (GroceryItem item : list.getItems()) {
      if (item.isChecked()) {
        initialCheckedCount++;
      }
    }
    this.checkedItemCount = new SimpleIntegerProperty(initialCheckedCount);

    // Build item views map for filtering and preserve insertion order
    Map<ItemRowView, GroceryItem> itemViewsMap = new HashMap<>();
    List<ItemRowView> itemViewsInOrder = new ArrayList<>();

    for (GroceryItem item : list.getItems()) {
      // Get or create ViewModel for this item (cached for this list)
      GroceryItemViewModel viewModel = currentListViewModels.computeIfAbsent(
          item,
          i -> new GroceryItemViewModel(i, () -> saveItemToServer(i, list))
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
      itemViewsMap.put(itemView, item);
      itemViewsInOrder.add(itemView); // Preserve insertion order for restoring later
    }

    // Add real-time filtering listener to search field
    itemSearchField.textProperty().addListener((obs, oldText, newText) -> {
      String searchTerm = (newText == null) ? "" : newText.trim().toLowerCase(Locale.ROOT);
      int totalItems = itemViewsMap.size();

      if (searchTerm.isEmpty()) {
        // No search term - restore all items in original insertion order, hide result label
        itemsContainer.getChildren().clear();
        for (ItemRowView itemView : itemViewsInOrder) {
          itemView.setVisible(true);
          itemView.setManaged(true);
          itemsContainer.getChildren().add(itemView);
        }
        searchResultLabel.setVisible(false);
        searchResultLabel.setManaged(false);
      } else {
        // Filter and sort items by search term (case-insensitive partial match)
        List<Map.Entry<ItemRowView, GroceryItem>> matchingEntries = new ArrayList<>();

        for (Map.Entry<ItemRowView, GroceryItem> entry : itemViewsMap.entrySet()) {
          GroceryItem item = entry.getValue();
          if (item.getName().toLowerCase(Locale.ROOT).contains(searchTerm)) {
            matchingEntries.add(entry);
          }
        }

        // Sort matching items alphabetically (A-Z)
        matchingEntries.sort((e1, e2) ->
            e1.getValue().getName().compareToIgnoreCase(e2.getValue().getName()));

        // Hide all items first
        for (ItemRowView itemView : itemViewsMap.keySet()) {
          itemView.setVisible(false);
          itemView.setManaged(false);
        }

        // Reorder and show matching items
        itemsContainer.getChildren().clear();
        for (Map.Entry<ItemRowView, GroceryItem> entry : matchingEntries) {
          ItemRowView itemView = entry.getKey();
          itemView.setVisible(true);
          itemView.setManaged(true);
          itemsContainer.getChildren().add(itemView);
        }

        // Update result label
        int matchCount = matchingEntries.size();
        if (matchCount == 0) {
          searchResultLabel.setText("No items found matching '" + newText.trim() + "'");
        } else {
          searchResultLabel.setText("Showing " + matchCount + " of " + totalItems + " items");
        }
        searchResultLabel.setVisible(true);
        searchResultLabel.setManaged(true);
      }
    });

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

    contentContainer.getChildren().addAll(header, searchField, searchResultLabel, scrollPane, buttonBar);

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
    try {
      String listId = ListDto.generateId(oldName);
      ListDto updatedDto = apiClient.renameList(listId, newName);

      // Update selectedListId if this is the selected list (ID changes with name)
      if (listId.equals(selectedListId)) {
        selectedListId = updatedDto.getId();
      }

      rebuildUI();
    } catch (IOException | InterruptedException e) {
      handleNetworkError(e);
      listView.updateName(oldName); // Revert on error
    } catch (HttpException e) {
      handleHttpError(e);
      listView.updateName(oldName); // Revert on error
    }
  }

  /**
   * Handles rename request for a group.
   */
  @SuppressWarnings("PMD.UnusedFormalParameter")
  private void handleGroupRename(Group group, GroupItemView groupView, String oldName,
      String newName) {
    try {
      String groupId = GroupDto.generateId(oldName);
      apiClient.renameGroup(groupId, newName);

      // Update groupExpandedState map key (old name → new name)
      Boolean expandedState = groupExpandedState.remove(oldName);
      if (expandedState != null) {
        groupExpandedState.put(newName, expandedState);
      }

      rebuildUI();
    } catch (IOException | InterruptedException e) {
      handleNetworkError(e);
      groupView.updateName(oldName); // Revert on error
    } catch (HttpException e) {
      handleHttpError(e);
      groupView.updateName(oldName); // Revert on error
    }
  }

  /**
   * Handles rename request for a list from the header in the main content area.
   */
  @SuppressWarnings("PMD.UnusedFormalParameter")
  private void handleListHeaderRename(GroceryList list, ListHeaderView headerView,
      String oldName, String newName) {
    try {
      String listId = ListDto.generateId(oldName);
      ListDto updatedDto = apiClient.renameList(listId, newName);

      // Update selectedListId (ID changes with name)
      selectedListId = updatedDto.getId();

      rebuildUI();
    } catch (IOException | InterruptedException e) {
      handleNetworkError(e);
      headerView.updateName(oldName); // Revert on error
    } catch (HttpException e) {
      handleHttpError(e);
      headerView.updateName(oldName); // Revert on error
    }
  }

  /**
   * Handles adding a new item to a list.
   *
   * @param list the list to add the item to
   */
  @SuppressWarnings("PMD.EmptyCatchBlock")
  private void handleAddItem(GroceryList list) {
    try {
      String listId = ListDto.generateId(list.getName());
      apiClient.addItem(listId, "New item", "");

      rebuildUI();

      // Open edit panel for the new item after UI rebuilds (new item is at the end)
      Platform.runLater(() -> {
        // Use currentList which has the fresh item instances from rebuildUI()
        // This ensures ItemRowView and EditPanel share the same ViewModel instance
        if (currentList != null && !currentList.getItems().isEmpty()) {
          List<GroceryItem> items = currentList.getItems();
          GroceryItem lastItem = items.get(items.size() - 1);
          openEditPanelForItem(lastItem, currentList);
        }
      });
    } catch (IOException | InterruptedException e) {
      handleNetworkError(e);
    } catch (HttpException e) {
      handleHttpError(e);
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
        try {
          // User confirmed - remove checked items via REST API
          String listId = ListDto.generateId(list.getName());
          apiClient.clearCheckedItems(listId);

          rebuildUI();
        } catch (IOException | InterruptedException e) {
          handleNetworkError(e);
        } catch (HttpException e) {
          handleHttpError(e);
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
        try {
          // User confirmed deletion - find item index and delete via REST API
          String listId = ListDto.generateId(list.getName());
          int itemIndex = list.getItems().indexOf(item);
          if (itemIndex >= 0) {
            apiClient.deleteItem(listId, itemIndex);
            rebuildUI();
          }
        } catch (IOException | InterruptedException e) {
          handleNetworkError(e);
        } catch (HttpException e) {
          handleHttpError(e);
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
    // Get or create ViewModel for this item (use cached instance to share with ItemRowView)
    GroceryItemViewModel viewModel = currentListViewModels.computeIfAbsent(
        item,
        i -> new GroceryItemViewModel(i, () -> saveItemToServer(i, list))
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
   * Builds and shows the context menu for a list item.
   */
  @SuppressWarnings("PMD.EmptyCatchBlock")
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
    // Fetch current group from server
    Group currentParent = null;
    try {
      String listId = ListDto.generateId(list.getName());
      ListDto listDto = apiClient.getListById(listId);
      if (listDto.getGroupId() != null) {
        GroupDto groupDto = apiClient.getGroupById(listDto.getGroupId());
        currentParent = groupDto.toDomain();
      }
    } catch (IOException | InterruptedException | HttpException ex) {
      // On error, assume ungrouped
      // Intentional: Fallback to treating list as ungrouped if server query fails
    }

    // Add "Ungrouped" option if list is currently in a group
    Group finalCurrentParent = currentParent;
    if (currentParent != null) {
      MenuItem ungroupedItem = new MenuItem("Ungrouped");
      ungroupedItem.setOnAction(e -> {
        try {
          String groupId = GroupDto.generateId(finalCurrentParent.getName());
          String listId = ListDto.generateId(list.getName());
          apiClient.removeListFromGroup(groupId, listId);
          rebuildUI();
          // Defer scrolling until after UI layout completes
          Platform.runLater(() -> Platform.runLater(() -> scrollToSelectedList(false)));
        } catch (IOException | InterruptedException ex) {
          handleNetworkError(ex);
        } catch (HttpException ex) {
          handleHttpError(ex);
        }
      });
      moveMenu.getItems().add(ungroupedItem);
    }

    // Add all groups except current parent
    for (Group group : getAllGroups()) {
      if (currentParent == null || !currentParent.getName().equals(group.getName())) {
        MenuItem groupItem = new MenuItem(group.getName());
        groupItem.setOnAction(e -> {
          try {
            String groupId = GroupDto.generateId(group.getName());
            String listId = ListDto.generateId(list.getName());
            apiClient.addListToGroup(groupId, listId);

            // Set group to expanded
            groupExpandedState.put(group.getName(), true);

            rebuildUI();

            // Defer scrolling until after UI layout completes
            Platform.runLater(() -> Platform.runLater(() -> scrollToSelectedList(false)));
          } catch (IOException | InterruptedException ex) {
            handleNetworkError(ex);
          } catch (HttpException ex) {
            handleHttpError(ex);
          }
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
      try {
        String listId = ListDto.generateId(list.getName());

        // Clear selection if we're deleting the currently selected list
        if (listId.equals(selectedListId)) {
          selectedListId = null;
        }

        apiClient.deleteList(listId);
        rebuildUI();
      } catch (IOException | InterruptedException e) {
        handleNetworkError(e);
      } catch (HttpException e) {
        handleHttpError(e);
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

    contextMenu.show(groupView.getHeaderRow(), javafx.geometry.Side.BOTTOM, 0, 0);
  }

  /**
   * Handles creating a new list within a group.
   */
  private void handleNewListInGroup(Group group) {
    try {
      String name = generateUntitledListName();
      ListDto newListDto = apiClient.createList(name);

      // Add list to group
      String groupId = GroupDto.generateId(group.getName());
      String listId = newListDto.getId();
      apiClient.addListToGroup(groupId, listId);

      // Set group to expanded and select the new list
      groupExpandedState.put(group.getName(), true);
      selectedListId = listId;

      rebuildUI();

      // Defer scrolling and rename trigger until after UI layout completes
      Platform.runLater(() -> Platform.runLater(() -> scrollToSelectedList(true)));
    } catch (IOException | InterruptedException e) {
      handleNetworkError(e);
    } catch (HttpException e) {
      handleHttpError(e);
    }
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
      try {
        String groupId = GroupDto.generateId(group.getName());
        apiClient.deleteGroup(groupId);
        groupExpandedState.remove(group.getName());
        rebuildUI();
      } catch (IOException | InterruptedException e) {
        handleNetworkError(e);
      } catch (HttpException e) {
        handleHttpError(e);
      }
    }
  }

  /**
   * Handles ungrouping all lists from a group.
   */
  private void handleUngroupLists(Group group) {
    try {
      String groupId = GroupDto.generateId(group.getName());
      apiClient.ungroupLists(groupId);
      groupExpandedState.remove(group.getName());
      rebuildUI();
    } catch (IOException | InterruptedException e) {
      handleNetworkError(e);
    } catch (HttpException e) {
      handleHttpError(e);
    }
  }

  // ===== REST API Helper Methods =====

  /**
   * Saves an item to the server via REST API.
   *
   * <p>This method is called by the ViewModel when an item's properties change
   * (name, quantity, or checked state). It updates the item on the server.
   *
   * @param item the item to save (already modified in memory)
   * @param list the list containing the item
   */
  private void saveItemToServer(GroceryItem item, GroceryList list) {
    try {
      String listId = ListDto.generateId(list.getName());
      int index = list.getItems().indexOf(item);
      if (index >= 0) {
        apiClient.updateItem(listId, index,
            item.getName(), item.getQuantity(), item.isChecked());
      }
    } catch (IOException | InterruptedException e) {
      handleNetworkError(e);
    } catch (HttpException e) {
      handleHttpError(e);
    }
  }



  /**
   * Gets all groups from REST API.
   *
   * @return list of all groups, or empty list on error
   */
  private List<Group> getAllGroups() {
    try {
      List<GroupDto> groupDtos = apiClient.getAllGroups();
      List<Group> groups = new ArrayList<>();
      for (GroupDto dto : groupDtos) {
        groups.add(dto.toDomain());
      }
      return groups;
    } catch (IOException | InterruptedException | HttpException e) {
      return new ArrayList<>();
    }
  }

  // ===== REST API Error Handling =====

  /**
   * Shows an error dialog to the user.
   *
   * @param title the dialog title
   * @param message the error message
   */
  private void showErrorDialog(String title, String message) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
  }

  /**
   * Handles network errors (IOException, InterruptedException).
   *
   * @param e the exception
   */
  private void handleNetworkError(Exception e) {
    String message = "Cannot connect to server. Please ensure the server is running.";
    showErrorDialog("Connection Error", message);
    e.printStackTrace(); // Log for debugging
  }

  /**
   * Handles HTTP errors from the REST API.
   *
   * @param e the HTTP exception
   */
  private void handleHttpError(HttpException e) {
    String message;
    switch (e.getStatusCode()) {
      case 400:
        message = "Invalid request: " + e.getMessage();
        break;
      case 404:
        message = "Resource not found";
        break;
      case 500:
        message = "Server error occurred. Please try again.";
        break;
      default:
        message = "An error occurred: " + e.getMessage();
    }
    showErrorDialog("Error", message);
    e.printStackTrace(); // Log for debugging
  }
}

// ===== AI-GENERATED END =====
