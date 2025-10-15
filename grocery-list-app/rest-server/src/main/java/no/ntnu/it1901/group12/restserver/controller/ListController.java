package no.ntnu.it1901.group12.restserver.controller;

import no.ntnu.it1901.group12.core.model.Group;
import no.ntnu.it1901.group12.core.model.GroceryList;
import no.ntnu.it1901.group12.restserver.service.AppStateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for grocery list operations.
 *
 * <p>This controller handles HTTP requests for CRUD operations on grocery lists.
 * It provides endpoints for creating, reading, updating, and deleting lists.
 */
@RestController
@RequestMapping("/api/lists")
public class ListController {

  private final AppStateService appStateService;

  /**
   * Constructs a ListController with the given AppStateService.
   *
   * @param appStateService the service for managing application state
   */
  @Autowired
  public ListController(AppStateService appStateService) {
    this.appStateService = appStateService;
  }

  /**
   * Generates a URL-friendly ID from a name.
   *
   * <p>Converts to lowercase and replaces whitespace with hyphens.
   *
   * @param name the name to convert
   * @return the URL-friendly ID
   */
  private String generateId(String name) {
    return name.toLowerCase().replaceAll("\\s+", "-");
  }

  /**
   * Finds a grocery list by its ID.
   *
   * <p>Searches both ungrouped lists and lists within groups.
   *
   * @param id the URL-friendly ID of the list
   * @return the GroceryList if found, null otherwise
   */
  private GroceryList findListById(String id) {
    // Search ungrouped lists
    for (GroceryList list : appStateService.getUngroupedLists()) {
      if (generateId(list.getName()).equals(id)) {
        return list;
      }
    }

    // Search lists in groups
    for (Group group : appStateService.getGroups()) {
      for (GroceryList list : group.getLists()) {
        if (generateId(list.getName()).equals(id)) {
          return list;
        }
      }
    }

    return null;
  }

  /**
   * Determines the group ID for a given list.
   *
   * <p>Returns the URL-friendly ID of the group containing the list,
   * or null if the list is ungrouped.
   *
   * @param list the list to check
   * @return the group ID if the list is in a group, null otherwise
   */
  private String getGroupIdForList(GroceryList list) {
    for (Group group : appStateService.getGroups()) {
      if (group.getLists().contains(list)) {
        return generateId(group.getName());
      }
    }
    return null;
  }
}
