package no.ntnu.it1901.group12.ui.viewmodel;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import no.ntnu.it1901.group12.core.model.GroceryItem;

/**
 * ViewModel for GroceryItem that bridges the JavaFX UI and domain model.
 *
 * <p>This ViewModel implements the MVVM (Model-View-ViewModel) pattern by wrapping a GroceryItem
 * domain object and exposing JavaFX observable properties. This allows the UI to bind to and
 * observe changes while keeping the domain model free of JavaFX dependencies.
 *
 * <p>Key responsibilities:
 * <ul>
 *   <li>Expose JavaFX properties (nameProperty, quantityProperty, checkedProperty)
 *   <li>Sync changes bidirectionally between properties and domain model
 *   <li>Validate changes before applying to domain model
 *   <li>Trigger persistence saves when domain model is modified
 * </ul>
 *
 * <p>Usage:
 * <pre>
 * GroceryItemViewModel viewModel = new GroceryItemViewModel(item, () -> saveToServer());
 * textField.textProperty().bindBidirectional(viewModel.nameProperty());
 * // Changes in textField automatically update the domain model and trigger save callback
 * </pre>
 */
public class GroceryItemViewModel {

  private final GroceryItem item;
  private final Runnable onSave;

  private final StringProperty name;
  private final StringProperty quantity;
  private final BooleanProperty checked;

  /**
   * Constructs a ViewModel for the given GroceryItem.
   *
   * @param item the domain model item to wrap
   * @param onSave callback to invoke when item changes (for persistence)
   * @throws IllegalArgumentException if item or onSave is null
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "ViewModel intentionally holds references to mutable domain objects and "
          + "callbacks for MVVM pattern. This is the design - the ViewModel acts as a bridge.")
  public GroceryItemViewModel(GroceryItem item, Runnable onSave) {
    if (item == null) {
      throw new IllegalArgumentException("Item cannot be null");
    }
    if (onSave == null) {
      throw new IllegalArgumentException("Save callback cannot be null");
    }

    this.item = item;
    this.onSave = onSave;

    // Initialize properties with current item values
    this.name = new SimpleStringProperty(item.getName());
    this.quantity = new SimpleStringProperty(item.getQuantity());
    this.checked = new SimpleBooleanProperty(item.isChecked());

    // Set up listeners to sync property changes back to domain model
    setupPropertyListeners();
  }

  /**
   * Sets up listeners that sync property changes to the domain model.
   *
   * <p>When a property changes, the listener validates the change, updates the domain model, and
   * triggers the save callback.
   */
  private void setupPropertyListeners() {
    // Name property listener - validates before updating domain
    name.addListener((observable, oldValue, newValue) -> {
      if (newValue != null && isValidName(newValue)) {
        item.setName(newValue);
        onSave.run();
      }
    });

    // Quantity property listener - no validation needed (free text)
    quantity.addListener((observable, oldValue, newValue) -> {
      item.setQuantity(newValue);
      onSave.run();
    });

    // Checked property listener
    checked.addListener((observable, oldValue, newValue) -> {
      item.setChecked(newValue);
      onSave.run();
    });
  }

  /**
   * Validates that a name meets the domain requirements.
   *
   * @param name the name to validate
   * @return true if name is valid (not empty, 1-80 chars), false otherwise
   */
  private boolean isValidName(String name) {
    if (name == null || name.trim().isEmpty()) {
      return false;
    }
    return name.length() <= 80;
  }

  /**
   * Returns the name property for binding.
   *
   * @return the name property
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "JavaFX properties must be exposed for data binding in FXML and UI components")
  public StringProperty nameProperty() {
    return name;
  }

  /**
   * Returns the quantity property for binding.
   *
   * @return the quantity property
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "JavaFX properties must be exposed for data binding in FXML and UI components")
  public StringProperty quantityProperty() {
    return quantity;
  }

  /**
   * Returns the checked property for binding.
   *
   * @return the checked property
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "JavaFX properties must be exposed for data binding in FXML and UI components")
  public BooleanProperty checkedProperty() {
    return checked;
  }

  /**
   * Returns the underlying domain model item.
   *
   * @return the GroceryItem
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "ViewModel intentionally exposes domain model for MVVM pattern")
  public GroceryItem getItem() {
    return item;
  }

  /**
   * Returns the current name value.
   *
   * @return the item name
   */
  public String getName() {
    return name.get();
  }

  /**
   * Returns the current quantity value.
   *
   * @return the item quantity
   */
  public String getQuantity() {
    return quantity.get();
  }

  /**
   * Returns the current checked value.
   *
   * @return true if item is checked/purchased
   */
  public boolean isChecked() {
    return checked.get();
  }
}
