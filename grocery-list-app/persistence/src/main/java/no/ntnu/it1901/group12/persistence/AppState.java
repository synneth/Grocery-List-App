package no.ntnu.it1901.group12.persistence;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import no.ntnu.it1901.group12.core.model.Group;
import no.ntnu.it1901.group12.core.model.GroceryList;

/**
 * Represents the complete application state for serialization.
 *
 * <p>This class wraps all application data (grocery lists and groups) for JSON
 * serialization/deserialization. It serves as the root object for persisting the entire
 * application state.
 */
public class AppState {

  private List<GroceryList> lists;
  private List<Group> groups;

  /**
   * Constructs an empty application state.
   *
   * <p>Creates a new AppState with empty lists and groups collections.
   */
  public AppState() {
    this.lists = new ArrayList<>();
    this.groups = new ArrayList<>();
  }

  /**
   * Constructs an application state with the given lists and groups.
   *
   * @param lists the grocery lists
   * @param groups the groups
   * @throws IllegalArgumentException if lists or groups is null
   */
  public AppState(List<GroceryList> lists, List<Group> groups) {
    if (lists == null) {
      throw new IllegalArgumentException("Lists cannot be null");
    }
    if (groups == null) {
      throw new IllegalArgumentException("Groups cannot be null");
    }
    this.lists = new ArrayList<>(lists);
    this.groups = new ArrayList<>(groups);
  }

  /**
   * Returns an unmodifiable view of the grocery lists.
   *
   * @return unmodifiable list of grocery lists
   */
  public List<GroceryList> getLists() {
    return Collections.unmodifiableList(lists);
  }

  /**
   * Sets the grocery lists.
   *
   * @param lists the grocery lists to set
   * @throws IllegalArgumentException if lists is null
   */
  public void setLists(List<GroceryList> lists) {
    if (lists == null) {
      throw new IllegalArgumentException("Lists cannot be null");
    }
    this.lists = new ArrayList<>(lists);
  }

  /**
   * Returns an unmodifiable view of the groups.
   *
   * @return unmodifiable list of groups
   */
  public List<Group> getGroups() {
    return Collections.unmodifiableList(groups);
  }

  /**
   * Sets the groups.
   *
   * @param groups the groups to set
   * @throws IllegalArgumentException if groups is null
   */
  public void setGroups(List<Group> groups) {
    if (groups == null) {
      throw new IllegalArgumentException("Groups cannot be null");
    }
    this.groups = new ArrayList<>(groups);
  }
}
