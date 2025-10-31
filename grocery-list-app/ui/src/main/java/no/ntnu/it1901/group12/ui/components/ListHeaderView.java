package no.ntnu.it1901.group12.ui.components;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.function.BiConsumer;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import no.ntnu.it1901.group12.ui.FontAwesomeIcon;
import no.ntnu.it1901.group12.ui.FontAwesomeIcons;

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
  private MenuButton optionsButton;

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
   * @param listName the name of the grocery list to display (null/empty shows "No list selected")
   */
  @SuppressFBWarnings(
      value = "MC_OVERRIDABLE_METHOD_CALL_IN_CONSTRUCTOR",
      justification = "Calling getChildren() in constructor is standard JavaFX pattern")
  public ListHeaderView(String listName) {
    this.currentName = listName;
    final boolean hasListName = listName != null && !listName.trim().isEmpty();

    // Name label - always visible
    // Shows list name (bold, clickable) OR "No list selected" (gray, non-clickable)
    String displayText = hasListName ? listName : "No list selected";
    nameLabel = new Label(displayText);

    if (hasListName) {
      // List name style: bold, dark, clickable
      nameLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; "
          + "-fx-text-fill: #202020; -fx-cursor: hand;");
      nameLabel.setOnMouseClicked(e -> {
        e.consume(); // Prevent event from bubbling to parent
        startEditing();
      });
    } else {
      // "No list selected" style: normal weight, gray, non-clickable
      nameLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: normal; "
          + "-fx-text-fill: #808080; -fx-cursor: default;");
      // No click handler for "No list selected"
    }

    // Always push menu button to the right
    setHgrow(nameLabel, Priority.ALWAYS);
    nameLabel.setMaxWidth(Double.MAX_VALUE); // Allow label to fill available space

    // Name text field (shown when editing) - only used when hasListName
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

    // Create more options menu button (three-dot icon)
    Label menuIcon = FontAwesomeIcon.createIcon(FontAwesomeIcons.MORE_OPTIONS, 14);
    menuIcon.setStyle("-fx-text-fill: #606060;");
    optionsButton = new MenuButton();
    optionsButton.setGraphic(menuIcon);
    optionsButton.setStyle(
        "-fx-background-color: white; "
        + "-fx-border-color: #d0d0d0; "
        + "-fx-border-radius: 4; "
        + "-fx-background-radius: 4; "
        + "-fx-padding: 6 10; "
        + "-fx-cursor: hand;"
    );

    // Set hover style
    optionsButton.setOnMouseEntered(e -> {
      if (!optionsButton.isDisabled()) {
        optionsButton.setStyle(
            "-fx-background-color: #f5f5f5; "
            + "-fx-border-color: #b0b0b0; "
            + "-fx-border-radius: 4; "
            + "-fx-background-radius: 4; "
            + "-fx-padding: 6 10; "
            + "-fx-cursor: hand;"
        );
      }
    });
    optionsButton.setOnMouseExited(e -> {
      if (!optionsButton.isDisabled()) {
        optionsButton.setStyle(
            "-fx-background-color: white; "
            + "-fx-border-color: #d0d0d0; "
            + "-fx-border-radius: 4; "
            + "-fx-background-radius: 4; "
            + "-fx-padding: 6 10; "
            + "-fx-cursor: hand;"
        );
      }
    });

    // Update style when disabled property changes
    optionsButton.disabledProperty().addListener((obs, wasDisabled, isDisabled) -> {
      if (isDisabled) {
        optionsButton.setStyle(
            "-fx-background-color: #f5f5f5; "
            + "-fx-border-color: #e0e0e0; "
            + "-fx-border-radius: 4; "
            + "-fx-background-radius: 4; "
            + "-fx-padding: 6 10; "
            + "-fx-opacity: 0.5; "
            + "-fx-cursor: default;"
        );
      } else {
        optionsButton.setStyle(
            "-fx-background-color: white; "
            + "-fx-border-color: #d0d0d0; "
            + "-fx-border-radius: 4; "
            + "-fx-background-radius: 4; "
            + "-fx-padding: 6 10; "
            + "-fx-cursor: hand;"
        );
      }
    });

    // No spacer needed - nameLabel always pushes button to the right
    getChildren().addAll(nameLabel, nameField, optionsButton);
    setAlignment(Pos.CENTER_LEFT); // Align items vertically center
    setPadding(new Insets(16, 16, 16, 16)); // 16px padding all sides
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

  /**
   * Sets the menu items for the options menu.
   *
   * <p>This method allows future features to add their own menu items
   * to the more options menu.
   *
   * @param items the menu items to display
   */
  public void setOptionsMenuItems(MenuItem... items) {
    optionsButton.getItems().clear();
    optionsButton.getItems().addAll(items);
  }

  /**
   * Sets whether the options menu is disabled.
   *
   * @param disabled true to disable the menu, false to enable it
   */
  public void setMenuDisabled(boolean disabled) {
    optionsButton.setDisable(disabled);
  }
}
