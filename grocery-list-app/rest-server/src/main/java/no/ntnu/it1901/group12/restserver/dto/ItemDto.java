package no.ntnu.it1901.group12.restserver.dto;

import no.ntnu.it1901.group12.core.model.GroceryItem;

/**
 * Data Transfer Object for GroceryItem.
 *
 * <p>This class represents a grocery item in JSON format for REST API requests and responses.
 */
public class ItemDto {
  private String name;
  private String quantity;
  private boolean checked;

  /**
   * Default constructor for JSON deserialization.
   */
  public ItemDto() {
    // Required by Jackson for JSON deserialization
  }

  /**
   * Constructs an ItemDto with all fields.
   *
   * @param name the item name
   * @param quantity the item quantity (optional)
   * @param checked whether the item is checked
   */
  public ItemDto(String name, String quantity, boolean checked) {
    this.name = name;
    this.quantity = quantity;
    this.checked = checked;
  }

  /**
   * Converts a domain model GroceryItem to an ItemDto.
   *
   * @param item the domain model item
   * @return the corresponding ItemDto
   */
  public static ItemDto fromDomain(GroceryItem item) {
    return new ItemDto(item.getName(), item.getQuantity(), item.isChecked());
  }

  /**
   * Converts this ItemDto to a domain model GroceryItem.
   *
   * @return a new GroceryItem with this DTO's values
   */
  public GroceryItem toDomain() {
    return new GroceryItem(name, quantity, checked);
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getQuantity() {
    return quantity;
  }

  public void setQuantity(String quantity) {
    this.quantity = quantity;
  }

  public boolean isChecked() {
    return checked;
  }

  public void setChecked(boolean checked) {
    this.checked = checked;
  }
}
