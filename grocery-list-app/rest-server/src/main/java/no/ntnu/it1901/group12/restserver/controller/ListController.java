package no.ntnu.it1901.group12.restserver.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import no.ntnu.it1901.group12.core.model.Group;
import no.ntnu.it1901.group12.core.model.GroceryList;
import no.ntnu.it1901.group12.restserver.dto.GroupDto;
import no.ntnu.it1901.group12.restserver.dto.ListDto;
import no.ntnu.it1901.group12.restserver.exception.ResourceNotFoundException;
import no.ntnu.it1901.group12.restserver.service.AppStateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
    return name.toLowerCase(Locale.ROOT).replaceAll("\\s+", "-");
  }

  /**
   * Finds a grocery list by its ID.
   *
   * <p>Searches both ungrouped lists and lists within groups.
   *
   * @param id the URL-friendly ID of the list
   * @return the GroceryList if found
   * @throws ResourceNotFoundException if no list with the given ID exists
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

    throw new ResourceNotFoundException("List not found: " + id);
  }

  /**
   * Gets all grocery lists (ungrouped and grouped).
   *
   * @return response with list of all ListDto objects
   */
  @GetMapping
  public ResponseEntity<List<ListDto>> getAllLists() {
    // Get ungrouped lists
    List<GroceryList> ungroupedLists = appStateService.getUngroupedLists();

    // Get all groups and extract their lists
    List<Group> groups = appStateService.getGroups();

    // Combine all lists
    List<GroceryList> allLists = new ArrayList<>(ungroupedLists);
    for (Group group : groups) {
      allLists.addAll(group.getLists());
    }

    // Convert to DTOs
    List<ListDto> dtos = new ArrayList<>();
    for (GroceryList list : allLists) {
      // Find the group ID for this list (null if ungrouped)
      String groupId = null;
      for (Group group : groups) {
        if (group.getLists().contains(list)) {
          groupId = GroupDto.generateId(group.getName());
          break;
        }
      }
      dtos.add(ListDto.fromDomain(list, groupId));
    }

    return ResponseEntity.ok(dtos);
  }

  /**
   * Gets a specific grocery list by ID.
   *
   * @param id the URL-friendly list ID
   * @return response with the ListDto
   */
  @GetMapping("/{id}")
  public ResponseEntity<ListDto> getListById(@PathVariable String id) {
    GroceryList list = findListById(id);

    // Find group ID (null if ungrouped)
    String groupId = null;
    for (Group group : appStateService.getGroups()) {
      if (group.getLists().contains(list)) {
        groupId = GroupDto.generateId(group.getName());
        break;
      }
    }

    ListDto dto = ListDto.fromDomain(list, groupId);
    return ResponseEntity.ok(dto);
  }

  /**
   * Creates a new ungrouped grocery list.
   *
   * @param request the create list request with name
   * @return response with the created ListDto
   */
  @PostMapping
  public ResponseEntity<ListDto> createList(@RequestBody CreateListRequest request) {
    // Validate request
    if (request.getName() == null || request.getName().trim().isEmpty()) {
      throw new IllegalArgumentException("List name cannot be empty");
    }

    // Create list (AppStateService validates name and uniqueness)
    GroceryList newList = appStateService.addList(request.getName());

    // Convert to DTO (groupId is null for new ungrouped list)
    ListDto dto = ListDto.fromDomain(newList, null);

    return ResponseEntity.status(HttpStatus.CREATED).body(dto);
  }

  /**
   * Renames an existing grocery list.
   *
   * @param id the URL-friendly list ID
   * @param request the rename request with new name
   * @return response with the updated ListDto
   */
  @PutMapping("/{id}")
  public ResponseEntity<ListDto> renameList(
      @PathVariable String id,
      @RequestBody RenameListRequest request) {

    // Find list
    GroceryList list = findListById(id);

    // Validate new name
    if (request.getName() == null || request.getName().trim().isEmpty()) {
      throw new IllegalArgumentException("List name cannot be empty");
    }

    // Rename (AppStateService validates uniqueness)
    boolean success = appStateService.renameList(list, request.getName());
    if (!success) {
      throw new IllegalArgumentException("List name must be unique and valid");
    }

    // Find group ID
    String groupId = null;
    for (Group group : appStateService.getGroups()) {
      if (group.getLists().contains(list)) {
        groupId = GroupDto.generateId(group.getName());
        break;
      }
    }

    ListDto dto = ListDto.fromDomain(list, groupId);
    return ResponseEntity.ok(dto);
  }

  /**
   * Deletes a grocery list and all its items.
   *
   * @param id the URL-friendly list ID
   * @return response with no content
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteList(@PathVariable String id) {
    GroceryList list = findListById(id);
    appStateService.removeList(list);
    return ResponseEntity.noContent().build();
  }

  /** Request body for creating a list. */
  public static class CreateListRequest {
    private String name;

    public CreateListRequest() {}

    public String getName() {
      return name;
    }

    public void setName(String name) {
      this.name = name;
    }
  }

  /** Request body for renaming a list. */
  public static class RenameListRequest {
    private String name;

    public RenameListRequest() {}

    public String getName() {
      return name;
    }

    public void setName(String name) {
      this.name = name;
    }
  }
}
