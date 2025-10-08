package no.ntnu.it1901.group12.core.model;

/**
 * Represents a single grocery item with a name, optional quantity, and checked state.
 *
 * <p>A grocery item is the fundamental unit in a shopping list. It tracks what needs to be
 * purchased, how much, and whether it has been purchased yet.
 *
 * <p>Validation rules:
 * <ul>
 *   <li>Name: Required, 1-80 characters
 *   <li>Name: Does NOT need to be unique (multiple items can have identical names)
 *   <li>Quantity: Optional, free text (allows "2", "1kg", "3 bottles", etc.)
 *   <li>Checked: Defaults to false (unchecked) when item is created
 * </ul>
 */
public class GroceryItem {
  private String name;
  private String quantity;
  private boolean checked;

  /**
   * Default constructor for JSON deserialization.
   *
   * <p>This constructor is required by Jackson for deserializing JSON. After deserialization,
   * setters will be called to populate fields with validation.
   */
  public GroceryItem() {
    // Jackson will use setters to populate fields
  }

  /**
   * Constructs a new GroceryItem with the specified name.
   *
   * @param name the name of the grocery item (required, 1-80 characters)
   * @throws IllegalArgumentException if name is null, empty, or exceeds 80 characters
   */
  public GroceryItem(String name) {
    this(name, null, false);
  }

  /**
   * Constructs a new GroceryItem with the specified name and quantity.
   *
   * @param name the name of the grocery item (required, 1-80 characters)
   * @param quantity the quantity of the item (optional, free text)
   * @throws IllegalArgumentException if name is null, empty, or exceeds 80 characters
   */
  public GroceryItem(String name, String quantity) {
    this(name, quantity, false);
  }

  /**
   * Constructs a new GroceryItem with all fields.
   *
   * @param name the name of the grocery item (required, 1-80 characters)
   * @param quantity the quantity of the item (optional, free text)
   * @param checked whether the item has been purchased
   * @throws IllegalArgumentException if name is null, empty, or exceeds 80 characters
   */
  public GroceryItem(String name, String quantity, boolean checked) {
    validateName(name);
    this.name = name;
    this.quantity = quantity;
    this.checked = checked;
  }

  /**
   * Validates that the name meets requirements.
   *
   * @param name the name to validate
   * @throws IllegalArgumentException if name is null, empty, or exceeds 80 characters
   */
  private void validateName(String name) {
    if (name == null) {
      throw new IllegalArgumentException("Item name cannot be null");
    }
    if (name.trim().isEmpty()) {
      throw new IllegalArgumentException("Item name cannot be empty");
    }
    if (name.length() > 80) {
      throw new IllegalArgumentException("Item name cannot exceed 80 characters");
    }
  }

  /**
   * Returns the name of this grocery item.
   *
   * @return the item name
   */
  public String getName() {
    return name;
  }

  /**
   * Sets the name of this grocery item.
   *
   * @param name the new name (required, 1-80 characters)
   * @throws IllegalArgumentException if name is null, empty, or exceeds 80 characters
   */
  public void setName(String name) {
    validateName(name);
    this.name = name;
  }

  /**
   * Returns the quantity of this grocery item.
   *
   * @return the item quantity, or null if not specified
   */
  public String getQuantity() {
    return quantity;
  }

  /**
   * Sets the quantity of this grocery item.
   *
   * @param quantity the new quantity (optional, free text)
   */
  public void setQuantity(String quantity) {
    this.quantity = quantity;
  }

  /**
   * Returns whether this item has been purchased.
   *
   * @return true if the item is checked/purchased, false otherwise
   */
  public boolean isChecked() {
    return checked;
  }

  /**
   * Sets whether this item has been purchased.
   *
   * @param checked true to mark as purchased, false otherwise
   */
  public void setChecked(boolean checked) {
    this.checked = checked;
  }
}
