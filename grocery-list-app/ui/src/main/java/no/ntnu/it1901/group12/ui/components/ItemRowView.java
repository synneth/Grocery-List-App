package no.ntnu.it1901.group12.ui.components;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import no.ntnu.it1901.group12.ui.FontAwesomeIcon;
import no.ntnu.it1901.group12.ui.FontAwesomeIcons;
import no.ntnu.it1901.group12.ui.viewmodel.GroceryItemViewModel;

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
  private Consumer<Boolean> checkboxClickCallback;
  private GroceryItemViewModel viewModel;

  /**
   * Creates a new item row view.
   *
   * @param name the name of the grocery item
   * @param quantity the quantity (can be empty string if not specified)
   * @param checked whether the item is checked/purchased
   */
  @SuppressFBWarnings(
      value = "MC_OVERRIDABLE_METHOD_CALL_IN_CONSTRUCTOR",
      justification = "Calling getChildren() in constructor is standard JavaFX pattern")
  public ItemRowView(String name, String quantity, boolean checked) {
    this.checked = checked;

    // Checkbox icon on the left
    checkboxIcon = FontAwesomeIcon.createIcon(
        checked ? FontAwesomeIcons.CIRCLE_CHECK : FontAwesomeIcons.CIRCLE,
        18.0
    );
    checkboxIcon.setStyle("-fx-text-fill: #606060; -fx-cursor: hand;");

    // Make checkbox clickable
    checkboxIcon.setOnMouseClicked(event -> {
      if (checkboxClickCallback != null) {
        checkboxClickCallback.accept(!this.checked);
      }
      event.consume(); // Prevent event from bubbling to parent row
    });

    // Item name in the middle
    nameLabel = new Label(name);
    nameLabel.setStyle("-fx-font-size: 14px;");
    setHgrow(nameLabel, Priority.ALWAYS);

    // Spacer to push quantity to the right
    Region spacer = new Region();
    setHgrow(spacer, Priority.ALWAYS);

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
   * Creates a new item row view bound to a ViewModel.
   *
   * <p>This constructor enables live editing where changes in the ViewModel automatically update
   * the UI, and vice versa.
   *
   * @param viewModel the ViewModel wrapping the grocery item
   * @throws IllegalArgumentException if viewModel is null
   */
  @SuppressFBWarnings(
      value = {"EI_EXPOSE_REP2", "MC_OVERRIDABLE_METHOD_CALL_IN_CONSTRUCTOR"},
      justification = "ViewModel is intentionally stored for MVVM pattern. Calling getChildren() in "
          + "constructor is standard JavaFX pattern.")
  public ItemRowView(GroceryItemViewModel viewModel) {
    if (viewModel == null) {
      throw new IllegalArgumentException("ViewModel cannot be null");
    }

    this.viewModel = viewModel;
    this.checked = viewModel.isChecked();

    // Checkbox icon on the left
    checkboxIcon = FontAwesomeIcon.createIcon(
        checked ? FontAwesomeIcons.CIRCLE_CHECK : FontAwesomeIcons.CIRCLE,
        18.0
    );
    checkboxIcon.setStyle("-fx-text-fill: #606060; -fx-cursor: hand;");

    // Make checkbox clickable - updates ViewModel directly
    checkboxIcon.setOnMouseClicked(event -> {
      viewModel.checkedProperty().set(!viewModel.isChecked());
      event.consume(); // Prevent event from bubbling to parent row
    });

    // Item name in the middle
    nameLabel = new Label(viewModel.getName());
    nameLabel.setStyle("-fx-font-size: 14px;");
    setHgrow(nameLabel, Priority.ALWAYS);

    // Spacer to push quantity to the right
    Region spacer = new Region();
    setHgrow(spacer, Priority.ALWAYS);

    // Quantity on the right (only add if not empty)
    quantityLabel = new Label(viewModel.getQuantity());
    quantityLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #606060;");

    // Build layout
    getChildren().addAll(checkboxIcon, nameLabel, spacer);
    if (viewModel.getQuantity() != null && !viewModel.getQuantity().trim().isEmpty()) {
      getChildren().add(quantityLabel);
    }

    setAlignment(Pos.CENTER_LEFT);
    setSpacing(12);
    setPadding(new Insets(8, 16, 8, 16));
    setStyle("-fx-background-color: #ffffff;");

    // Apply checked state styling
    updateVisualState();

    // Bind to ViewModel for live updates
    setupViewModelBindings();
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
   * Sets the callback to invoke when the checkbox is clicked.
   *
   * @param callback function that receives the new checked state
   */
  public void setOnCheckboxClick(Consumer<Boolean> callback) {
    this.checkboxClickCallback = callback;
  }

  /**
   * Returns the checkbox icon Label (for click detection).
   *
   * @return the checkbox icon Label
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "Icon label is intentionally exposed for parent component to attach handlers")
  public Label getCheckboxIcon() {
    return checkboxIcon;
  }

  /**
   * Sets the callback to invoke when the context menu should be shown.
   *
   * @param callback function that receives this ItemRowView to build the context menu
   */
  public void setContextMenuHandler(Consumer<ItemRowView> callback) {
    // Set up right-click handler
    this.setOnContextMenuRequested(event -> {
      if (callback != null) {
        callback.accept(this);
      }
    });
  }

  /**
   * Updates the visual appearance based on checked state.
   */
  private void updateVisualState() {
    if (checked) {
      // Gray with strikethrough for checked items
      // Note: -fx-strikethrough applies to Labeled nodes (Label, Button, etc.)
      nameLabel.setStyle(
          "-fx-font-size: 14px; "
          + "-fx-text-fill: #a0a0a0; "
          + "-fx-strikethrough: true;"
      );
      quantityLabel.setStyle(
          "-fx-font-size: 14px; "
          + "-fx-text-fill: #a0a0a0; "
          + "-fx-strikethrough: true;"
      );
    } else {
      // Normal styling for unchecked items
      nameLabel.setStyle(
          "-fx-font-size: 14px; "
          + "-fx-text-fill: #202020;"
      );
      quantityLabel.setStyle(
          "-fx-font-size: 14px; "
          + "-fx-text-fill: #606060;"
      );
    }
  }
  // ===== AI-GENERATED END =====
  
  /**
   * Sets up live bindings to the ViewModel properties.
   *
   * <p>Listens to ViewModel property changes and updates the UI automatically. This enables
   * true live editing where changes in the edit panel instantly reflect in the item row.
   */
  private void setupViewModelBindings() {
    // Listen to name changes
    viewModel.nameProperty().addListener((observable, oldValue, newValue) -> {
      nameLabel.setText(newValue);
    });

    // Listen to quantity changes
    viewModel.quantityProperty().addListener((observable, oldValue, newValue) -> {
      quantityLabel.setText(newValue);
      // Update visibility - add/remove quantity label based on whether it's empty
      if (newValue == null || newValue.trim().isEmpty()) {
        getChildren().remove(quantityLabel);
      } else if (!getChildren().contains(quantityLabel)) {
        getChildren().add(quantityLabel);
      }
    });

    // Listen to checked property changes
    viewModel.checkedProperty().addListener((observable, oldValue, newValue) -> {
      setChecked(newValue);
    });
  }
}

