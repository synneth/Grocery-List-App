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
 * A custom JavaFX component that displays a single grocery list in the sidebar.
 *
 * <p>When selected, the component displays a light blue background highlight.
 *
 * <p>This component was created through iterative collaboration with Claude Code,
 * refining the layout and styling through back-and-forth discussion.
 */
public class ListItemView extends HBox {
  private static final String NORMAL_STYLE =
      "-fx-background-color: white; -fx-border-color: #e0e0e0; -fx-border-width: 0 0 1 0; -fx-cursor: hand;";
  private static final String SELECTED_STYLE =
      "-fx-background-color: #d0e8ff; -fx-border-color: #e0e0e0; -fx-border-width: 0 0 1 0; -fx-cursor: hand;";

  private boolean selected = false;

  /**
   * Constructs a new ListItemView with the specified list name and item count.
   *
   * @param listName the name of the grocery list
   * @param itemCount the total number of items in the list
   */
  public ListItemView(String listName, int itemCount) {
    // Layout configuration
    setAlignment(Pos.CENTER_LEFT);
    setPadding(new Insets(12, 16, 12, 16));
    setSpacing(12);
    setStyle(NORMAL_STYLE);

    // Icon
    Label iconLabel = FontAwesomeIcon.createIcon(FontAwesomeIcons.LIST, 14);
    iconLabel.setStyle("-fx-text-fill: #606060;");

    // List name
    Label nameLabel = new Label(listName);
    nameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #202020;");

    // Spacer to push count to the right
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    // Item count
    Label countLabel = new Label(String.valueOf(itemCount));
    countLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #808080;");

    getChildren().addAll(iconLabel, nameLabel, spacer, countLabel);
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
}
// ===== AI-GENERATED END =====
