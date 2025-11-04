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
import no.ntnu.it1901.group12.ui.FontAwesomeIcon;
import no.ntnu.it1901.group12.ui.FontAwesomeIcons;

// ===== AI-GENERATED START =====
/**
 * A custom JavaFX component that displays a single grocery list in the sidebar.
 *
 * <p>When selected, the component displays a light blue background highlight.
 *
 * <p>This component was created through iterative collaboration with Claude Code,
 * refining the layout and styling through back-and-forth discussion.
 */
public class ListItemView extends HBox {
  private static final String NORMAL_STYLE =
      "-fx-background-color: white; -fx-border-color: #e0e0e0; "
      + "-fx-border-width: 0 0 1 0; -fx-cursor: hand;";
  private static final String SELECTED_STYLE =
      "-fx-background-color: #d0e8ff; -fx-border-color: #e0e0e0; "
      + "-fx-border-width: 0 0 1 0; -fx-cursor: hand;";

  private boolean selected = false;
  private Label nameLabel;
  private TextField nameField;
  private Label countLabel;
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

  /**
   * Constructs a new ListItemView with the specified list name and item count.
   *
   * @param listName the name of the grocery list
   * @param itemCount the total number of items in the list
   */
  @SuppressFBWarnings(
      value = "MC_OVERRIDABLE_METHOD_CALL_IN_CONSTRUCTOR",
      justification = "Calling getChildren() in constructor is standard JavaFX pattern")
  public ListItemView(String listName, int itemCount) {
    this.currentName = listName;

    // Layout configuration
    setAlignment(Pos.CENTER_LEFT);
    setPadding(new Insets(12, 16, 12, 16));
    setSpacing(12);
    setStyle(NORMAL_STYLE);

    // Icon
    Label iconLabel = FontAwesomeIcon.createIcon(FontAwesomeIcons.LIST, 14);
    iconLabel.setStyle("-fx-text-fill: #606060;");

    // List name label (shown when not editing)
    nameLabel = new Label(listName);
    nameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #202020;");
    nameLabel.setOnMouseClicked(e -> {
      if (e.getButton() == javafx.scene.input.MouseButton.PRIMARY) {
        e.consume(); // Prevent event from bubbling to parent
        startEditing();
      }
    });

    // List name text field (shown when editing)
    nameField = new TextField(listName);
    nameField.setStyle("-fx-font-size: 14px;");
    nameField.setVisible(false);
    nameField.setManaged(false);
    setHgrow(nameField, Priority.ALWAYS);

    // Set up text field event handlers
    nameField.setOnKeyPressed(e -> {
      if (e.getCode() == KeyCode.ENTER) {
        finishEditing(true);
      } else if (e.getCode() == KeyCode.ESCAPE) {
        finishEditing(false);
      }
    });

    // Spacer to push count to the right
    Region spacer = new Region();
    setHgrow(spacer, Priority.ALWAYS);

    // Item count
    countLabel = new Label(String.valueOf(itemCount));
    countLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #808080;");

    getChildren().addAll(iconLabel, nameLabel, nameField, spacer, countLabel);
  }

  /**
   * Sets the selected state of this list item.
   *
   * @param selected true to highlight this item, false to remove highlight
   */
  public void setSelected(boolean selected) {
    this.selected = selected;
    setStyle(selected ? SELECTED_STYLE : NORMAL_STYLE);
  }

  /**
   * Returns whether this list item is currently selected.
   *
   * @return true if selected, false otherwise
   */
  public boolean isSelected() {
    return selected;
  }
  // ===== AI-GENERATED END =====

  /**
   * Sets the callback to invoke when the list name is renamed.
   *
   * @param callback function that receives (oldName, newName)
   */
  public void setOnRename(BiConsumer<String, String> callback) {
    this.renameCallback = callback;
  }

  /**
   * Updates the displayed item count.
   *
   * @param newCount the new item count to display
   */
  public void updateCount(int newCount) {
    countLabel.setText(String.valueOf(newCount));
  }

  /**
   * Sets the callback to invoke when the context menu should be shown.
   *
   * @param callback function that receives this ListItemView to build the context menu
   */
  public void setContextMenuHandler(Consumer<ListItemView> callback) {
    // Set up right-click handler
    this.setOnContextMenuRequested(event -> {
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
   * Starts inline editing mode for the list name.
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
   * Sets the name to use when entering edit mode (may differ from display name).
   *
   * <p>This is useful when the display name includes additional context
   * (e.g., "List Name (in "Group")") but only the actual name should be editable.
   *
   * @param editName the name to populate the edit field with
   */
  public void setEditName(String editName) {
    this.currentName = editName;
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
