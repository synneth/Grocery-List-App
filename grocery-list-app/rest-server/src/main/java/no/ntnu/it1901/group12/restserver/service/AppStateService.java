package no.ntnu.it1901.group12.restserver.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import no.ntnu.it1901.group12.core.model.GroceryItem;
import no.ntnu.it1901.group12.core.model.Group;
import no.ntnu.it1901.group12.core.model.GroceryList;
import no.ntnu.it1901.group12.persistence.AppState;
import no.ntnu.it1901.group12.persistence.DataStore;

/**
 * Service layer for managing application state and coordinating persistence.
 *
 * <p>This service acts as the central point for all state operations in the application. It
 * manages in-memory collections of lists and groups, tracks the currently selected list, and
 * automatically persists changes to storage.
 *
 * <p>Responsibilities:
 *
 * <ul>
 *   <li>Maintain runtime state (lists, groups, selected list)
 *   <li>Provide CRUD operations for lists and groups
 *   <li>Enforce business rules (unique names, etc.)
 *   <li>Auto-save state after every mutation
 *   <li>Load existing state on initialization
 * </ul>
 */
public class AppStateService {

  private final DataStore dataStore;
  private final List<GroceryList> ungroupedLists;
  private final List<Group> groups;
  private final List<Object> sidebarItems; // GroceryList or Group, in insertion order
  private GroceryList selectedList;

  /**
   * Creates an AppStateService with the given data store.
   *
   * <p>Automatically loads existing state from the data store during initialization. If no data
   * exists or loading fails, starts with empty state.
   *
   * @param dataStore the data store for persistence
   * @return a new AppStateService instance with loaded state
   * @throws IllegalArgumentException if dataStore is null
   */
  public static AppStateService create(DataStore dataStore) {
    AppStateService service = new AppStateService(dataStore);
    service.loadData();
    return service;
  }

  /**
   * Private constructor to enforce use of static factory method.
   *
   * @param dataStore the data store for persistence
   * @throws IllegalArgumentException if dataStore is null
   */
  private AppStateService(DataStore dataStore) {
    if (dataStore == null) {
      throw new IllegalArgumentException("DataStore cannot be null");
    }
    this.dataStore = dataStore;
    this.ungroupedLists = new ArrayList<>();
    this.groups = new ArrayList<>();
    this.sidebarItems = new ArrayList<>();
    this.selectedList = null;
  }

  /**
   * Loads existing state from the data store.
   *
   * <p>If no data exists or loading fails, the service starts with empty state (no lists, no
   * groups, no selection).
   */
  private void loadData() {
    try {
      AppState state = dataStore.load();
      if (state != null) {
        // Load groups first
        this.groups.addAll(state.getGroups());

        // Separate grouped from ungrouped lists
        List<GroceryList> allLists = state.getLists();
        for (GroceryList list : allLists) {
          boolean isGrouped = false;
          for (Group group : this.groups) {
            // Use name-based matching instead of object identity since Jackson
            // deserialization creates separate object instances for grouped lists
            if (group.getLists().stream()
                .anyMatch(groupedList -> groupedList.getName().equals(list.getName()))) {
              isGrouped = true;
              break;
            }
          }
          if (!isGrouped) {
            this.ungroupedLists.add(list);
          }
        }

        // Rebuild sidebar items in order: ungrouped lists first, then groups
        // Note: This preserves the order from when data was saved, but doesn't
        // track true insertion order across lists/groups. For full insertion order
        // tracking, we'd need to add timestamps or ordering metadata to persistence.
        this.sidebarItems.addAll(this.ungroupedLists);
        this.sidebarItems.addAll(this.groups);
      }
    } catch (IOException e) {
      // Start with empty state if load fails
      System.err.println("Warning: Could not load existing data, starting with empty state: "
          + e.getMessage());
    }
  }

  /**
   * Saves the current state to the data store.
   *
   * <p>Called automatically after every state mutation to ensure data persistence.
   *
   * @throws RuntimeException if save operation fails
   */
  private void saveData() {
    try {
      // Collect all lists (ungrouped + grouped)
      List<GroceryList> allLists = new ArrayList<>(ungroupedLists);
      for (Group group : groups) {
        allLists.addAll(group.getLists());
      }

      AppState state = new AppState(allLists, new ArrayList<>(groups));
      dataStore.save(state);
    } catch (IOException e) {
      throw new RuntimeException("Failed to save application state", e);
    }
  }

  /**
   * Triggers a save of the current application state.
   *
   * <p>This method is exposed publicly to allow external components (like ViewModels) to trigger
   * persistence when the domain model is modified directly. Use this when making changes to
   * GroceryItem or other domain objects that bypass the service layer's automatic save triggers.
   */
  public void saveCurrentState() {
    saveData();
  }

  /**
   * Returns all ungrouped lists in insertion order.
   *
   * @return unmodifiable list of ungrouped lists
   */
  public List<GroceryList> getUngroupedLists() {
    return List.copyOf(ungroupedLists);
  }

  /**
   * Returns all groups in insertion order.
   *
   * @return unmodifiable list of groups
   */
  public List<Group> getGroups() {
    return List.copyOf(groups);
  }

  /**
   * Returns all sidebar items (ungrouped lists and groups) in insertion order.
   *
   * <p>Items are returned in the order they were created, with ungrouped lists and groups
   * interleaved based on creation time. Each item is either a GroceryList or a Group.
   *
   * @return unmodifiable list of sidebar items (GroceryList or Group objects)
   */
  public List<Object> getSidebarItems() {
    return List.copyOf(sidebarItems);
  }

  /**
   * Returns the currently selected list, if any.
   *
   * @return Optional containing the selected list, or empty if no list is selected
   */
  public Optional<GroceryList> getSelectedList() {
    return Optional.ofNullable(selectedList);
  }

  /**
   * Adds a new ungrouped list with the given name.
   *
   * <p>The list name must be unique across all lists (grouped and ungrouped) in the application.
   * State is automatically saved after the list is added.
   *
   * @param name the name for the new list (1-40 characters)
   * @return the newly created GroceryList
   * @throws IllegalArgumentException if name is invalid or not unique
   */
  public GroceryList addList(String name) {
    if (name == null || name.trim().isEmpty()) {
      throw new IllegalArgumentException("List name cannot be empty");
    }
    if (name.length() > 40) {
      throw new IllegalArgumentException("List name cannot exceed 40 characters");
    }
    if (!isListNameUnique(name)) {
      throw new IllegalArgumentException("List name must be unique");
    }

    GroceryList newList = new GroceryList(name);
    ungroupedLists.add(newList);
    sidebarItems.add(newList); // Add to sidebar items in insertion order
    saveData();
    return newList;
  }

  /**
   * Removes the given list from the application.
   *
   * <p>If the list is in a group, it is removed from that group first. If the list is currently
   * selected, the selection is cleared. State is automatically saved after removal.
   *
   * @param list the list to remove
   * @return true if the list was found and removed, false otherwise
   * @throws IllegalArgumentException if list is null
   */
  public boolean removeList(GroceryList list) {
    if (list == null) {
      throw new IllegalArgumentException("List cannot be null");
    }

    boolean removed = false;

    // Try to remove from ungrouped lists
    if (ungroupedLists.remove(list)) {
      removed = true;
    } else {
      // Try to remove from groups
      for (Group group : groups) {
        if (group.removeList(list)) {
          removed = true;
          break;
        }
      }
    }

    // Remove from sidebar items
    if (removed) {
      sidebarItems.remove(list);
    }

    // Clear selection if this was the selected list
    if (removed && list.equals(selectedList)) {
      selectedList = null;
    }

    if (removed) {
      saveData();
    }

    return removed;
  }

  /**
   * Adds a new group with the given name.
   *
   * <p>The group name must be unique across all groups in the application. Groups are created
   * empty. State is automatically saved after the group is added.
   *
   * @param name the name for the new group (1-40 characters)
   * @return the newly created Group
   * @throws IllegalArgumentException if name is invalid or not unique
   */
  public Group addGroup(String name) {
    if (name == null || name.trim().isEmpty()) {
      throw new IllegalArgumentException("Group name cannot be empty");
    }
    if (name.length() > 40) {
      throw new IllegalArgumentException("Group name cannot exceed 40 characters");
    }
    if (!isGroupNameUnique(name)) {
      throw new IllegalArgumentException("Group name must be unique");
    }

    Group newGroup = new Group(name);
    groups.add(newGroup);
    sidebarItems.add(newGroup); // Add to sidebar items in insertion order
    saveData();
    return newGroup;
  }

  /**
   * Removes the given group from the application.
   *
   * <p>A group can only be removed if it is empty (contains no lists). State is automatically
   * saved after removal.
   *
   * @param group the group to remove
   * @return true if the group was found and removed, false otherwise
   * @throws IllegalArgumentException if group is null or not empty
   */
  public boolean removeGroup(Group group) {
    if (group == null) {
      throw new IllegalArgumentException("Group cannot be null");
    }
    if (!group.isEmpty()) {
      throw new IllegalArgumentException("Cannot remove non-empty group. Ungroup lists first.");
    }

    boolean removed = groups.remove(group);
    if (removed) {
      sidebarItems.remove(group); // Remove from sidebar items
      saveData();
    }
    return removed;
  }

  /**
   * Moves a list to the specified group.
   *
   * <p>The list is removed from its current location (ungrouped or another group) and added to
   * the target group. State is automatically saved after the move.
   *
   * @param list the list to move
   * @param targetGroup the group to move the list into
   * @throws IllegalArgumentException if list or targetGroup is null
   */
  public void addListToGroup(GroceryList list, Group targetGroup) {
    if (list == null) {
      throw new IllegalArgumentException("List cannot be null");
    }
    if (targetGroup == null) {
      throw new IllegalArgumentException("Target group cannot be null");
    }

    // Remove from current location
    boolean wasUngrouped = ungroupedLists.remove(list);
    for (Group group : groups) {
      group.removeList(list);
    }

    // Remove from sidebar items if it was ungrouped (now it's inside a group)
    if (wasUngrouped) {
      sidebarItems.remove(list);
    }

    // Add to target group
    targetGroup.addList(list);
    saveData();
  }

  /**
   * Removes all lists from the given group, making them ungrouped.
   *
   * <p>The group is then removed from the application. State is automatically saved.
   *
   * @param group the group to ungroup
   * @throws IllegalArgumentException if group is null
   */
  public void ungroupLists(Group group) {
    if (group == null) {
      throw new IllegalArgumentException("Group cannot be null");
    }

    // Move all lists from group to ungrouped
    List<GroceryList> listsToMove = new ArrayList<>(group.getLists());

    // Find group position in sidebar for inserting ungrouped lists
    int groupIndex = sidebarItems.indexOf(group);

    for (GroceryList list : listsToMove) {
      group.removeList(list);
      ungroupedLists.add(list);
      // Add ungrouped lists to sidebar at group's position (they replace the group)
      if (groupIndex >= 0) {
        sidebarItems.add(groupIndex++, list);
      } else {
        sidebarItems.add(list); // Fallback: add at end
      }
    }

    // Remove the now-empty group
    groups.remove(group);
    sidebarItems.remove(group);
    saveData();
  }

  /**
   * Checks if a list name is unique across all lists in the application.
   *
   * @param name the name to check
   * @return true if the name is unique, false otherwise
   */
  private boolean isListNameUnique(String name) {
    // Check ungrouped lists
    for (GroceryList list : ungroupedLists) {
      if (list.getName().equals(name)) {
        return false;
      }
    }

    // Check lists in groups
    for (Group group : groups) {
      for (GroceryList list : group.getLists()) {
        if (list.getName().equals(name)) {
          return false;
        }
      }
    }

    return true;
  }

  /**
   * Checks if a group name is unique across all groups in the application.
   *
   * @param name the name to check
   * @return true if the name is unique, false otherwise
   */
  private boolean isGroupNameUnique(String name) {
    for (Group group : groups) {
      if (group.getName().equals(name)) {
        return false;
      }
    }
    return true;
  }

  /**
   * Selects the given list as the currently active list.
   *
   * <p>Only one list can be selected at a time. Selecting a new list automatically deselects the
   * previous selection. The selected list determines what content is shown in the main area.
   *
   * @param list the list to select
   * @throws IllegalArgumentException if list is null
   */
  public void selectList(GroceryList list) {
    if (list == null) {
      throw new IllegalArgumentException("List cannot be null");
    }
    this.selectedList = list;
  }

  /**
   * Clears the current list selection.
   *
   * <p>After calling this method, no list is selected and the main content area should show the
   * empty state ("No list selected").
   */
  public void clearSelection() {
    this.selectedList = null;
  }

  /**
   * Renames a grocery list.
   *
   * <p>The new name must meet the same validation requirements as when creating a list: 1-40
   * characters, not empty/whitespace, and unique across all lists. State is automatically saved
   * after successful rename.
   *
   * @param list the list to rename
   * @param newName the new name for the list
   * @return true if rename was successful, false if validation failed
   * @throws IllegalArgumentException if list is null
   */
  public boolean renameList(GroceryList list, String newName) {
    if (list == null) {
      throw new IllegalArgumentException("List cannot be null");
    }

    // Validate new name
    if (newName == null || newName.trim().isEmpty()) {
      return false;
    }
    if (newName.length() > 40) {
      return false;
    }

    // Check uniqueness (excluding the list being renamed)
    String trimmedName = newName.trim();
    for (GroceryList otherList : ungroupedLists) {
      if (otherList != list && otherList.getName().equals(trimmedName)) {
        return false;
      }
    }
    for (Group group : groups) {
      for (GroceryList otherList : group.getLists()) {
        if (otherList != list && otherList.getName().equals(trimmedName)) {
          return false;
        }
      }
    }

    // Apply rename and save
    list.setName(trimmedName);
    saveData();
    return true;
  }

  /**
   * Renames a group.
   *
   * <p>The new name must meet the same validation requirements as when creating a group: 1-40
   * characters, not empty/whitespace, and unique across all groups. State is automatically saved
   * after successful rename.
   *
   * @param group the group to rename
   * @param newName the new name for the group
   * @return true if rename was successful, false if validation failed
   * @throws IllegalArgumentException if group is null
   */
  public boolean renameGroup(Group group, String newName) {
    if (group == null) {
      throw new IllegalArgumentException("Group cannot be null");
    }

    // Validate new name
    if (newName == null || newName.trim().isEmpty()) {
      return false;
    }
    if (newName.length() > 40) {
      return false;
    }

    // Check uniqueness (excluding the group being renamed)
    String trimmedName = newName.trim();
    for (Group otherGroup : groups) {
      if (otherGroup != group && otherGroup.getName().equals(trimmedName)) {
        return false;
      }
    }

    // Apply rename and save
    group.setName(trimmedName);
    saveData();
    return true;
  }

  /**
   * Adds a grocery item to the specified list.
   *
   * <p>The item is added to the end of the list (insertion order). State is automatically saved
   * after the item is added.
   *
   * @param list the list to add the item to
   * @param item the item to add
   * @throws IllegalArgumentException if list or item is null
   * @throws IllegalStateException if the list already contains 500 items
   */
  public void addItemToList(GroceryList list, GroceryItem item) {
    if (list == null) {
      throw new IllegalArgumentException("List cannot be null");
    }
    if (item == null) {
      throw new IllegalArgumentException("Item cannot be null");
    }

    list.addItem(item);
    saveData();
  }

  /**
   * Removes a grocery item from the specified list.
   *
   * <p>State is automatically saved after the item is removed.
   *
   * @param list the list to remove the item from
   * @param item the item to remove
   * @return true if the item was found and removed, false otherwise
   * @throws IllegalArgumentException if list or item is null
   */
  public boolean removeItemFromList(GroceryList list, GroceryItem item) {
    if (list == null) {
      throw new IllegalArgumentException("List cannot be null");
    }
    if (item == null) {
      throw new IllegalArgumentException("Item cannot be null");
    }

    boolean removed = list.removeItem(item);
    if (removed) {
      saveData();
    }
    return removed;
  }

  /**
   * Finds the parent group of the given list, if any.
   *
   * <p>Returns an empty Optional if the list is ungrouped.
   *
   * @param list the list to find the parent group for
   * @return Optional containing the parent group, or empty if list is ungrouped
   * @throws IllegalArgumentException if list is null
   */
  public Optional<Group> findParentGroup(GroceryList list) {
    if (list == null) {
      throw new IllegalArgumentException("List cannot be null");
    }

    for (Group group : groups) {
      if (group.getLists().contains(list)) {
        return Optional.of(group);
      }
    }
    return Optional.empty();
  }

  /**
   * Moves a list to ungrouped (removes from any group it's in).
   *
   * <p>If the list is already ungrouped, this method has no effect. State is automatically saved
   * after the move.
   *
   * @param list the list to move to ungrouped
   * @throws IllegalArgumentException if list is null
   */
  public void moveListToUngrouped(GroceryList list) {
    if (list == null) {
      throw new IllegalArgumentException("List cannot be null");
    }

    // Remove from any group
    boolean wasInGroup = false;
    for (Group group : groups) {
      if (group.removeList(list)) {
        wasInGroup = true;
        break;
      }
    }

    // Add to ungrouped if it was in a group
    if (wasInGroup && !ungroupedLists.contains(list)) {
      ungroupedLists.add(list);
      sidebarItems.add(list);
    }

    if (wasInGroup) {
      saveData();
    }
  }

  /**
   * Removes all checked items from the specified list.
   *
   * <p>This method iterates through all items in the list, collects those that are checked
   * (purchased), and removes them. Unchecked items remain in the list. State is automatically
   * saved after removal.
   *
   * @param list the list to remove checked items from
   * @return list of removed items (useful for UI to check if edit panel item was deleted)
   * @throws IllegalArgumentException if list is null
   */
  public List<GroceryItem> removeCheckedItemsFromList(GroceryList list) {
    if (list == null) {
      throw new IllegalArgumentException("List cannot be null");
    }

    // Collect all checked items
    List<GroceryItem> checkedItems = new ArrayList<>();
    for (GroceryItem item : list.getItems()) {
      if (item.isChecked()) {
        checkedItems.add(item);
      }
    }

    // Remove each checked item
    for (GroceryItem item : checkedItems) {
      list.removeItem(item);
    }

    // Save state if any items were removed
    if (!checkedItems.isEmpty()) {
      saveData();
    }

    return checkedItems;
  }
}
