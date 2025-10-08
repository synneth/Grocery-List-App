package no.ntnu.it1901.group12.core.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a grocery shopping list containing multiple items.
 *
 * <p>A grocery list is a named collection of grocery items. Lists can be organized into groups
 * or remain ungrouped. Items within a list maintain insertion order.
 *
 * <p>Validation rules:
 * <ul>
 *   <li>Name: Required, 1-40 characters
 *   <li>Name: Must be unique application-wide
 *   <li>Capacity: 0-500 items per list
 *   <li>Items: Ordered by insertion (new items added to bottom)
 *   <li>Deletable: Always, regardless of item count
 * </ul>
 */
public class GroceryList {
  private String name;
  private List<GroceryItem> items;

  /**
   * Default constructor for JSON deserialization.
   *
   * <p>This constructor is required by Jackson for deserializing JSON. After deserialization,
   * setters will be called to populate fields with validation.
   */
  public GroceryList() {
    this.items = new ArrayList<>();
  }

  /**
   * Constructs a new empty GroceryList with the specified name.
   *
   * @param name the name of the list (required, 1-40 characters)
   * @throws IllegalArgumentException if name is null, empty, or exceeds 40 characters
   */
  public GroceryList(String name) {
    validateName(name);
    this.name = name;
    this.items = new ArrayList<>();
  }

  /**
   * Validates that the name meets requirements.
   *
   * @param name the name to validate
   * @throws IllegalArgumentException if name is null, empty, or exceeds 40 characters
   */
  private void validateName(String name) {
    if (name == null) {
      throw new IllegalArgumentException("List name cannot be null");
    }
    if (name.trim().isEmpty()) {
      throw new IllegalArgumentException("List name cannot be empty");
    }
    if (name.length() > 40) {
      throw new IllegalArgumentException("List name cannot exceed 40 characters");
    }
  }

  /**
   * Returns the name of this list.
   *
   * @return the list name
   */
  public String getName() {
    return name;
  }

  /**
   * Sets the name of this list.
   *
   * @param name the new name (required, 1-40 characters)
   * @throws IllegalArgumentException if name is null, empty, or exceeds 40 characters
   */
  public void setName(String name) {
    validateName(name);
    this.name = name;
  }

  /**
   * Returns an unmodifiable view of the items in this list.
   *
   * @return unmodifiable list of grocery items in insertion order
   */
  public List<GroceryItem> getItems() {
    return Collections.unmodifiableList(items);
  }

  /**
   * Adds an item to the end of this list.
   *
   * @param item the item to add
   * @throws IllegalArgumentException if item is null
   * @throws IllegalStateException if list already contains 500 items
   */
  public void addItem(GroceryItem item) {
    if (item == null) {
      throw new IllegalArgumentException("Item cannot be null");
    }
    if (items.size() >= 500) {
      throw new IllegalStateException("List cannot contain more than 500 items");
    }
    items.add(item);
  }

  /**
   * Removes an item from this list.
   *
   * @param item the item to remove
   * @return true if the item was removed, false if not found
   */
  public boolean removeItem(GroceryItem item) {
    return items.remove(item);
  }

  /**
   * Returns the number of items in this list.
   *
   * @return the item count
   */
  @JsonIgnore
  public int getItemCount() {
    return items.size();
  }

  /**
   * Removes all items from this list.
   */
  public void clear() {
    items.clear();
  }
}
