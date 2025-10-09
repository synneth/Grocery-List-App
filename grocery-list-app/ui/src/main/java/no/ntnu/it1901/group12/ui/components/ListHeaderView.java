package no.ntnu.it1901.group12.ui.components;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

// ===== AI-GENERATED START =====
/**
 * A component that displays the selected list's name at the top of the content area.
 *
 * <p>This header shows the list name as large text, positioned 16px from the left edge. It has no
 * background box or container, blending directly into the main content area background.
 *
 * <p>This component was created through iterative collaboration with Claude Code,
 * refining the layout and styling through back-and-forth discussion.
 */
public class ListHeaderView extends HBox {

  private final Label nameLabel;

  /**
   * Creates a new list header view.
   *
   * @param listName the name of the grocery list to display
   */
  public ListHeaderView(String listName) {
    nameLabel = new Label(listName);
    nameLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #202020;");
    getChildren().add(nameLabel);
    setPadding(new Insets(16, 0, 16, 16)); // 16px from left
  }

  /**
   * Updates the list name displayed in the header.
   *
   * @param name the new list name
   */
  public void setListName(String name) {
    nameLabel.setText(name);
  }
}
// ===== AI-GENERATED END =====
