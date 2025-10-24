package no.ntnu.it1901.group12.ui.components;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import no.ntnu.it1901.group12.ui.FontAwesomeIcon;
import no.ntnu.it1901.group12.ui.FontAwesomeIcons;

/**
 * A custom JavaFX component that displays a collapsible group containing grocery lists.
 *
 * <p>When expanded, child ListItemView components are shown below, indented to the right.
 */
public class GroupItemView extends VBox {
  private Label nameLabel;
  private TextField nameField;
  private String currentName;
  private BiConsumer<String, String> renameCallback; // (oldName, newName) -> void
  private boolean isEditing = false;

  // Focus listener for auto-save when clicking elsewhere
  private final ChangeListener<Boolean> focusListener = (obs, wasFocused, isNowFocused) -> {
    if (wasFocused && !isNowFocused && isEditing) {
      // Lost focus while editing - auto-save
      finishEditing(true);
    }
  };

  // ===== AI-GENERATED START =====
  // This layout and styling was created through iterative collaboration with Claude Code,
  // refining the visual design through back-and-forth discussion.
  private final HBox headerRow;
  private final Label chevronLabel;
  private final VBox childrenContainer;
  private boolean expanded = false;

  /**
   * Constructs a new GroupItemView with the specified group name.
   *
   * @param groupName the name of the group
   */
  @SuppressFBWarnings(
      value = "MC_OVERRIDABLE_METHOD_CALL_IN_CONSTRUCTOR",
      justification = "Calling getChildren() in constructor is standard JavaFX pattern")
  public GroupItemView(String groupName) {
    this.currentName = groupName;
    setSpacing(0);

    // Header row (folder icon, group name, chevron)
    headerRow = new HBox();
    headerRow.setAlignment(Pos.CENTER_LEFT);
    headerRow.setPadding(new Insets(12, 16, 12, 16));
    headerRow.setSpacing(12);
    headerRow.setStyle(
        "-fx-background-color: white; -fx-border-color: #e0e0e0; "
        + "-fx-border-width: 0 0 1 0; -fx-cursor: hand;");

    // Folder icon
    Label folderIcon = FontAwesomeIcon.createIcon(FontAwesomeIcons.FOLDER, 14);
    folderIcon.setStyle("-fx-text-fill: #606060;");

    // Group name label (shown when not editing)
    nameLabel = new Label(groupName);
    nameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #202020;");
    nameLabel.setOnMouseClicked(e -> {
      if (e.getButton() == javafx.scene.input.MouseButton.PRIMARY) {
        e.consume(); // Prevent expand/collapse when clicking name
        startEditing();
      }
    });

    // Group name text field (shown when editing)
    nameField = new TextField(groupName);
    nameField.setStyle("-fx-font-size: 14px;");
    nameField.setVisible(false);
    nameField.setManaged(false);
    HBox.setHgrow(nameField, Priority.ALWAYS);

    // Set up text field event handlers
    nameField.setOnKeyPressed(e -> {
      if (e.getCode() == KeyCode.ENTER) {
        finishEditing(true);
      } else if (e.getCode() == KeyCode.ESCAPE) {
        finishEditing(false);
      }
    });

    // Spacer to push chevron to the right
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    // Chevron icon (starts collapsed)
    chevronLabel = FontAwesomeIcon.createIcon(FontAwesomeIcons.CHEVRON_RIGHT, 12);
    chevronLabel.setStyle("-fx-text-fill: #808080;");

    headerRow.getChildren().addAll(folderIcon, nameLabel, nameField, spacer, chevronLabel);

    // Container for child list items (starts hidden)
    childrenContainer = new VBox();
    childrenContainer.setVisible(false);
    childrenContainer.setManaged(false);
    childrenContainer.setPadding(new Insets(0, 0, 0, 28)); // Indent child lists

    // Click handler to toggle expand/collapse (only on non-name elements and left-click only)
    headerRow.setOnMouseClicked(event -> {
      if (event.getButton() == javafx.scene.input.MouseButton.PRIMARY
          && !isEditing
          && event.getTarget() != nameLabel
          && event.getTarget() != nameField) {
        setExpanded(!expanded);
      }
    });

    getChildren().addAll(headerRow, childrenContainer);
  }

  /**
   * Sets the expanded state of this group.
   *
   * @param expanded true to show child lists, false to hide them
   */
  public void setExpanded(boolean expanded) {
    this.expanded = expanded;

    // Update chevron icon
    chevronLabel.setText(expanded ? FontAwesomeIcons.CHEVRON_DOWN : FontAwesomeIcons.CHEVRON_RIGHT);

    // Show/hide children
    childrenContainer.setVisible(expanded);
    childrenContainer.setManaged(expanded);
  }

  /**
   * Returns whether this group is currently expanded.
   *
   * @return true if expanded, false otherwise
   */
  public boolean isExpanded() {
    return expanded;
  }

  /**
   * Returns the header row component for context menu positioning.
   *
   * @return the header HBox
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "Header row must be exposed for context menu positioning")
  public HBox getHeaderRow() {
    return headerRow;
  }

  /**
   * Adds a ListItemView to this group.
   *
   * @param listItem the list item to add
   */
  public void addListItem(ListItemView listItem) {
    childrenContainer.getChildren().add(listItem);
  }

  /**
   * Removes all child list items from this group.
   */
  public void clearListItems() {
    childrenContainer.getChildren().clear();
  }
  // ===== AI-GENERATED END =====

  /**
   * Sets the callback to invoke when the group name is renamed.
   *
   * @param callback function that receives (oldName, newName)
   */
  public void setOnRename(BiConsumer<String, String> callback) {
    this.renameCallback = callback;
  }

  /**
   * Sets the callback to invoke when the context menu should be shown.
   *
   * @param callback function that receives this GroupItemView to build the context menu
   */
  public void setContextMenuHandler(Consumer<GroupItemView> callback) {
    // Set up right-click handler on header row
    headerRow.setOnContextMenuRequested(event -> {
      if (callback != null) {
        callback.accept(this);
      }
    });
  }

  /**
   * Triggers the inline editing mode for renaming (called from context menu).
   */
  public void triggerRename() {
    startEditing();
  }

  /**
   * Starts inline editing mode for the group name.
   */
  private void startEditing() {
    if (isEditing) {
      return; // Already editing
    }

    isEditing = true;
    nameLabel.setVisible(false);
    nameLabel.setManaged(false);
    nameField.setText(currentName);
    nameField.setVisible(true);
    nameField.setManaged(true);
    nameField.selectAll();
    nameField.requestFocus();

    // Add focus listener for auto-save when clicking elsewhere
    nameField.focusedProperty().addListener(focusListener);
  }

  /**
   * Finishes inline editing mode.
   *
   * @param commit true to save changes, false to cancel
   */
  private void finishEditing(boolean commit) {
    if (!isEditing) {
      return; // Not editing
    }

    isEditing = false;

    // Remove focus listener to prevent double-firing
    nameField.focusedProperty().removeListener(focusListener);

    // Switch back to label
    nameField.setVisible(false);
    nameField.setManaged(false);
    nameLabel.setVisible(true);
    nameLabel.setManaged(true);

    // If committing and name changed, invoke callback
    final String newName = nameField.getText().trim();
    if (commit && !newName.equals(currentName) && renameCallback != null) {
      String oldName = currentName;
      renameCallback.accept(oldName, newName);
      // Note: callback should update currentName and nameLabel if rename succeeds
    }
  }

  /**
   * Updates the displayed name (called by controller after successful rename).
   *
   * @param newName the new name to display
   */
  public void updateName(String newName) {
    this.currentName = newName;
    this.nameLabel.setText(newName);
  }
}
