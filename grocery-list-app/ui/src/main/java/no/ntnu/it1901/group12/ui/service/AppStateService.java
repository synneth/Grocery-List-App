package no.ntnu.it1901.group12.ui.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
  private GroceryList selectedList;

  /**
   * Constructs an AppStateService with the given data store.
   *
   * <p>Automatically loads existing state from the data store during initialization. If no data
   * exists or loading fails, starts with empty state.
   *
   * @param dataStore the data store for persistence
   * @throws IllegalArgumentException if dataStore is null
   */
  public AppStateService(DataStore dataStore) {
    if (dataStore == null) {
      throw new IllegalArgumentException("DataStore cannot be null");
    }
    this.dataStore = dataStore;
    this.ungroupedLists = new ArrayList<>();
    this.groups = new ArrayList<>();
    this.selectedList = null;

    loadData();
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
            if (group.getLists().contains(list)) {
              isGrouped = true;
              break;
            }
          }
          if (!isGrouped) {
            this.ungroupedLists.add(list);
          }
        }
      }
    } catch (IOException e) {
      // Start with empty state if load fails
      // TODO: Consider logging this error in future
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
   * Returns the currently selected list, if any.
   *
   * @return Optional containing the selected list, or empty if no list is selected
   */
  public Optional<GroceryList> getSelectedList() {
    return Optional.ofNullable(selectedList);
  }
}
