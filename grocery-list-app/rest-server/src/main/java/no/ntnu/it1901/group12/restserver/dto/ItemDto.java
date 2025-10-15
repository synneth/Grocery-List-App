package no.ntnu.it1901.group12.restserver.dto;

import no.ntnu.it1901.group12.core.model.GroceryItem;

/**
 * Data Transfer Object for GroceryItem in REST API.
 *
 * <p>This DTO represents a grocery item in JSON format for HTTP requests and responses.
 * It contains the same fields as the domain model but is specifically designed for
 * REST API communication.
 *
 * <p>Jackson automatically serializes/deserializes this class to/from JSON.
 */
public class ItemDto {

  private String name;
  private String quantity;
  private boolean checked;

  /**
   * Default constructor for Jackson deserialization.
   */
  public ItemDto() {
  }

  /**
   * Constructs an ItemDto with all fields.
   *
   * @param name the item name
   * @param quantity the item quantity (optional)
   * @param checked whether the item is checked/purchased
   */
  public ItemDto(String name, String quantity, boolean checked) {
    this.name = name;
    this.quantity = quantity;
    this.checked = checked;
  }

  /**
   * Converts a domain model GroceryItem to a DTO.
   *
   * @param item the domain model item
   * @return the DTO representation
   * @throws IllegalArgumentException if item is null
   */
  public static ItemDto fromDomain(GroceryItem item) {
    if (item == null) {
      throw new IllegalArgumentException("Item cannot be null");
    }
    return new ItemDto(item.getName(), item.getQuantity(), item.isChecked());
  }

  /**
   * Converts this DTO to a domain model GroceryItem.
   *
   * @return the domain model item
   */
  public GroceryItem toDomain() {
    return new GroceryItem(name, quantity, checked);
  }

  /**
   * Gets the item name.
   *
   * @return the item name
   */
  public String getName() {
    return name;
  }

  /**
   * Sets the item name.
   *
   * @param name the item name
   */
  public void setName(String name) {
    this.name = name;
  }

  /**
   * Gets the item quantity.
   *
   * @return the item quantity (may be null)
   */
  public String getQuantity() {
    return quantity;
  }

  /**
   * Sets the item quantity.
   *
   * @param quantity the item quantity
   */
  public void setQuantity(String quantity) {
    this.quantity = quantity;
  }

  /**
   * Gets whether the item is checked.
   *
   * @return true if checked, false otherwise
   */
  public boolean isChecked() {
    return checked;
  }

  /**
   * Sets whether the item is checked.
   *
   * @param checked true if checked, false otherwise
   */
  public void setChecked(boolean checked) {
    this.checked = checked;
  }
}
