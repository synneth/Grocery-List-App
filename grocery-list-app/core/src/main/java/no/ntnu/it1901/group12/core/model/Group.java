package no.ntnu.it1901.group12.core.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a group that organizes multiple grocery lists.
 *
 * <p>A group is a named collection of grocery lists used to organize lists into categories
 * (e.g., "Weekly Shopping", "Party Supplies"). Groups cannot be nested and can be expanded
 * or collapsed in the UI.
 *
 * <p>Validation rules:
 * <ul>
 *   <li>Name: Required, 1-40 characters
 *   <li>Name: Must be unique application-wide
 *   <li>Capacity: 0-50 lists per group
 *   <li>Lists: Ordered by insertion (new lists added to bottom)
 *   <li>Groups cannot be nested (no groups within groups)
 *   <li>Deletion: Only empty groups can be deleted
 *   <li>Ungroup: Non-empty groups can be ungrouped (lists become ungrouped)
 * </ul>
 */
public class Group {
  private String name;
  private List<GroceryList> lists;

  /**
   * Default constructor for JSON deserialization.
   *
   * <p>This constructor is required by Jackson for deserializing JSON. After deserialization,
   * setters will be called to populate fields with validation.
   */
  public Group() {
    this.lists = new ArrayList<>();
  }

  /**
   * Constructs a new empty Group with the specified name.
   *
   * @param name the name of the group (required, 1-40 characters)
   * @throws IllegalArgumentException if name is null, empty, or exceeds 40 characters
   */
  public Group(String name) {
    validateName(name);
    this.name = name;
    this.lists = new ArrayList<>();
  }

  /**
   * Validates that the name meets requirements.
   *
   * @param name the name to validate
   * @throws IllegalArgumentException if name is null, empty, or exceeds 40 characters
   */
  private void validateName(String name) {
    if (name == null) {
      throw new IllegalArgumentException("Group name cannot be null");
    }
    if (name.trim().isEmpty()) {
      throw new IllegalArgumentException("Group name cannot be empty");
    }
    if (name.length() > 40) {
      throw new IllegalArgumentException("Group name cannot exceed 40 characters");
    }
  }

  /**
   * Returns the name of this group.
   *
   * @return the group name
   */
  public String getName() {
    return name;
  }

  /**
   * Sets the name of this group.
   *
   * @param name the new name (required, 1-40 characters)
   * @throws IllegalArgumentException if name is null, empty, or exceeds 40 characters
   */
  public void setName(String name) {
    validateName(name);
    this.name = name;
  }

  /**
   * Returns an unmodifiable view of the lists in this group.
   *
   * @return unmodifiable list of grocery lists in insertion order
   */
  public List<GroceryList> getLists() {
    return Collections.unmodifiableList(lists);
  }

  /**
   * Adds a list to the end of this group.
   *
   * @param list the list to add
   * @throws IllegalArgumentException if list is null
   * @throws IllegalStateException if group already contains 50 lists
   */
  public void addList(GroceryList list) {
    if (list == null) {
      throw new IllegalArgumentException("List cannot be null");
    }
    if (lists.size() >= 50) {
      throw new IllegalStateException("Group cannot contain more than 50 lists");
    }
    lists.add(list);
  }

  /**
   * Removes a list from this group.
   *
   * @param list the list to remove
   * @return true if the list was removed, false if not found
   */
  public boolean removeList(GroceryList list) {
    return lists.remove(list);
  }

  /**
   * Returns the number of lists in this group.
   *
   * @return the list count
   */
  @JsonIgnore
  public int getListCount() {
    return lists.size();
  }

  /**
   * Returns whether this group is empty.
   *
   * @return true if the group contains no lists, false otherwise
   */
  @JsonIgnore
  public boolean isEmpty() {
    return lists.isEmpty();
  }

  /**
   * Removes all lists from this group.
   */
  public void clear() {
    lists.clear();
  }
}
