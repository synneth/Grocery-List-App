package no.ntnu.it1901.group12.ui.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import no.ntnu.it1901.group12.ui.FontAwesomeIcon;
import no.ntnu.it1901.group12.ui.FontAwesomeIcons;

// ===== AI-GENERATED START =====
/**
 * A custom JavaFX component that displays a single grocery item.
 *
 * <p>This component shows:
 * <ul>
 *   <li>Checkbox icon (circle when unchecked, circle-check when checked)
 *   <li>Item name in the middle
 *   <li>Quantity on the right (if present)
 *   <li>Gray color with strikethrough when item is checked
 * </ul>
 *
 * <p>This component was created through iterative collaboration with Claude Code,
 * refining the layout and styling through back-and-forth discussion.
 */
public class ItemRowView extends HBox {

  private final Label checkboxIcon;
  private final Label nameLabel;
  private final Label quantityLabel;
  private boolean checked;

  /**
   * Creates a new item row view.
   *
   * @param name the name of the grocery item
   * @param quantity the quantity (can be empty string if not specified)
   * @param checked whether the item is checked/purchased
   */
  public ItemRowView(String name, String quantity, boolean checked) {
    this.checked = checked;

    // Checkbox icon on the left
    checkboxIcon = FontAwesomeIcon.createIcon(
        checked ? FontAwesomeIcons.CIRCLE_CHECK : FontAwesomeIcons.CIRCLE,
        18.0
    );
    checkboxIcon.setStyle("-fx-text-fill: #606060;");

    // Item name in the middle
    nameLabel = new Label(name);
    nameLabel.setStyle("-fx-font-size: 14px;");
    HBox.setHgrow(nameLabel, Priority.ALWAYS);

    // Spacer to push quantity to the right
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    // Quantity on the right (only add if not empty)
    quantityLabel = new Label(quantity);
    quantityLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #606060;");

    // Build layout
    getChildren().addAll(checkboxIcon, nameLabel, spacer);
    if (quantity != null && !quantity.trim().isEmpty()) {
      getChildren().add(quantityLabel);
    }

    setAlignment(Pos.CENTER_LEFT);
    setSpacing(12);
    setPadding(new Insets(8, 16, 8, 16));
    setStyle("-fx-background-color: #ffffff;");

    // Apply checked state styling
    updateVisualState();
  }

  /**
   * Sets the checked state of this item and updates visual appearance.
   *
   * @param checked true if item is checked/purchased, false otherwise
   */
  public void setChecked(boolean checked) {
    this.checked = checked;

    // Update checkbox icon
    checkboxIcon.setText(
        checked ? FontAwesomeIcons.CIRCLE_CHECK : FontAwesomeIcons.CIRCLE
    );

    updateVisualState();
  }

  /**
   * Updates the visual appearance based on checked state.
   */
  private void updateVisualState() {
    if (checked) {
      // Gray with strikethrough for checked items
      nameLabel.setStyle(
          "-fx-font-size: 14px; -fx-text-fill: #a0a0a0; -fx-strikethrough: true;"
      );
      quantityLabel.setStyle(
          "-fx-font-size: 14px; -fx-text-fill: #a0a0a0; -fx-strikethrough: true;"
      );
    } else {
      // Normal styling for unchecked items
      nameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #202020;");
      quantityLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #606060;");
    }
  }
}
// ===== AI-GENERATED END =====
