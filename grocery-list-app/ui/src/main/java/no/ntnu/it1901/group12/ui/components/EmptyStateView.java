package no.ntnu.it1901.group12.ui.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

// ===== AI-GENERATED START =====
/**
 * A simple centered text component shown when no list is selected.
 *
 * <p>This component displays a gray "No list selected" message in the center of the content area,
 * providing visual feedback when no grocery list is currently active.
 *
 * <p>This component was created through iterative collaboration with Claude Code,
 * refining the layout and styling through back-and-forth discussion.
 */
public class EmptyStateView extends StackPane {

  /**
   * Creates a new empty state view with centered text.
   */
  public EmptyStateView() {
    Label label = new Label("No list selected");
    label.setStyle("-fx-font-size: 24px; -fx-text-fill: #808080;");
    getChildren().add(label);
    StackPane.setAlignment(label, Pos.CENTER);
  }
}
// ===== AI-GENERATED END =====
