package no.ntnu.it1901.group12.ui.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import no.ntnu.it1901.group12.ui.FontAwesomeIcon;
import no.ntnu.it1901.group12.ui.FontAwesomeIcons;

// ===== AI-GENERATED START =====
/**
 * A custom JavaFX component that displays a collapsible group containing grocery lists.
 *
 * <p>When expanded, child ListItemView components are shown below, indented to the right.
 *
 * <p>This component was created through iterative collaboration with Claude Code,
 * refining the layout and styling through back-and-forth discussion.
 */
public class GroupItemView extends VBox {
  private final HBox headerRow;
  private final Label chevronLabel;
  private final VBox childrenContainer;
  private boolean expanded = false;

  /**
   * Constructs a new GroupItemView with the specified group name.
   *
   * @param groupName the name of the group
   */
  public GroupItemView(String groupName) {
    setSpacing(0);

    // Header row (folder icon, group name, chevron)
    headerRow = new HBox();
    headerRow.setAlignment(Pos.CENTER_LEFT);
    headerRow.setPadding(new Insets(12, 16, 12, 16));
    headerRow.setSpacing(12);
    headerRow.setStyle(
        "-fx-background-color: white; -fx-border-color: #e0e0e0; -fx-border-width: 0 0 1 0; -fx-cursor: hand;");

    // Folder icon
    Label folderIcon = FontAwesomeIcon.createIcon(FontAwesomeIcons.FOLDER, 14);
    folderIcon.setStyle("-fx-text-fill: #606060;");

    // Group name
    Label nameLabel = new Label(groupName);
    nameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #202020;");

    // Spacer to push chevron to the right
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    // Chevron icon (starts collapsed)
    chevronLabel = FontAwesomeIcon.createIcon(FontAwesomeIcons.CHEVRON_RIGHT, 12);
    chevronLabel.setStyle("-fx-text-fill: #808080;");

    headerRow.getChildren().addAll(folderIcon, nameLabel, spacer, chevronLabel);

    // Container for child list items (starts hidden)
    childrenContainer = new VBox();
    childrenContainer.setVisible(false);
    childrenContainer.setManaged(false);
    childrenContainer.setPadding(new Insets(0, 0, 0, 28)); // Indent child lists

    // Click handler to toggle expand/collapse
    headerRow.setOnMouseClicked(event -> setExpanded(!expanded));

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
}
// ===== AI-GENERATED END =====
