package no.ntnu.it1901.group12.ui.components;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.function.BiConsumer;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;

/**
 * A component that displays the selected list's name at the top of the content area.
 *
 * <p>This header shows the list name as large text, positioned 16px from the left edge. It has no
 * background box or container, blending directly into the main content area background.
 *
 * <p>Supports inline editing: click on the name to edit it directly.
 */
public class ListHeaderView extends HBox {

  private final Label nameLabel;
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
  /**
   * Creates a new list header view.
   *
   * <p>This layout and styling was created through iterative collaboration with Claude Code,
   * refining the visual design through back-and-forth discussion.
   *
   * @param listName the name of the grocery list to display
   */
  @SuppressFBWarnings(
      value = "MC_OVERRIDABLE_METHOD_CALL_IN_CONSTRUCTOR",
      justification = "Calling getChildren() in constructor is standard JavaFX pattern")
  public ListHeaderView(String listName) {
    this.currentName = listName;

    // Name label (shown when not editing)
    nameLabel = new Label(listName);
    nameLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; "
        + "-fx-text-fill: #202020; -fx-cursor: hand;");
    nameLabel.setOnMouseClicked(e -> {
      e.consume(); // Prevent event from bubbling to parent
      startEditing();
    });

    // Name text field (shown when editing)
    nameField = new TextField(listName);
    nameField.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
    nameField.setPrefColumnCount(20); // Limit width to ~20 characters
    nameField.setVisible(false);
    nameField.setManaged(false);

    // Set up text field event handlers
    nameField.setOnKeyPressed(e -> {
      if (e.getCode() == KeyCode.ENTER) {
        finishEditing(true);
      } else if (e.getCode() == KeyCode.ESCAPE) {
        finishEditing(false);
      }
    });

    getChildren().addAll(nameLabel, nameField);
    setPadding(new Insets(16, 0, 16, 16)); // 16px from left
  }
  // ===== AI-GENERATED END =====

  /**
   * Updates the list name displayed in the header.
   *
   * @param name the new list name
   */
  public void setListName(String name) {
    nameLabel.setText(name);
  }

  /**
   * Sets the callback to invoke when the list name is renamed.
   *
   * @param callback function that receives (oldName, newName)
   */
  public void setOnRename(BiConsumer<String, String> callback) {
    this.renameCallback = callback;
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

    final String newName = nameField.getText().trim();

    // If committing and name changed, invoke callback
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
