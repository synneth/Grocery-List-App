package no.ntnu.it1901.group12.restserver.controller;

import no.ntnu.it1901.group12.core.model.GroceryList;
import no.ntnu.it1901.group12.core.model.Group;
import no.ntnu.it1901.group12.restserver.service.AppStateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for grocery item operations.
 *
 * <p>This controller handles all HTTP requests for managing items within grocery lists.
 * Items are nested resources under lists, so all endpoints follow the pattern:
 * /api/lists/{listId}/items
 */
@RestController
@RequestMapping("/api/lists/{listId}/items")
public class ItemController {

  private final AppStateService appStateService;

  /**
   * Constructs an ItemController with the given AppStateService.
   *
   * @param appStateService the service for managing application state
   */
  @Autowired
  public ItemController(AppStateService appStateService) {
    this.appStateService = appStateService;
  }

  /**
   * Finds a grocery list by its ID.
   *
   * <p>Searches both ungrouped lists and lists within groups. The ID is generated
   * from the list name by converting to lowercase and replacing spaces with hyphens.
   *
   * @param listId the list ID (derived from list name)
   * @return the grocery list, or null if not found
   */
  private GroceryList findListById(String listId) {
    // Search ungrouped lists
    for (GroceryList list : appStateService.getUngroupedLists()) {
      if (generateId(list.getName()).equals(listId)) {
        return list;
      }
    }

    // Search lists in groups
    for (Group group : appStateService.getGroups()) {
      for (GroceryList list : group.getLists()) {
        if (generateId(list.getName()).equals(listId)) {
          return list;
        }
      }
    }

    return null;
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
}
