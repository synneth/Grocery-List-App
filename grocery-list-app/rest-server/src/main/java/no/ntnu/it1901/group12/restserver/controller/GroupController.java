package no.ntnu.it1901.group12.restserver.controller;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import no.ntnu.it1901.group12.core.model.Group;
import no.ntnu.it1901.group12.core.model.GroceryList;
import no.ntnu.it1901.group12.restserver.dto.GroupDto;
import no.ntnu.it1901.group12.restserver.exception.ResourceNotFoundException;
import no.ntnu.it1901.group12.restserver.service.AppStateService;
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
 * REST controller for managing grocery list groups.
 *
 * <p>Provides endpoints for CRUD operations on groups, as well as specialized operations like
 * ungrouping lists and moving lists between groups.
 *
 * <p>Base path: /api/groups
 */
@RestController
@RequestMapping("/api/groups")
public class GroupController {

  private final AppStateService appStateService;

  /**
   * Constructs a GroupController with the given service.
   *
   * @param appStateService the application state service
   */
  public GroupController(AppStateService appStateService) {
    this.appStateService = appStateService;
  }

  /**
   * Gets all groups in the application.
   *
   * <p>Returns a list of GroupDto objects, each containing the group's ID, name, and nested lists.
   * Returns an empty array if no groups exist.
   *
   * @return ResponseEntity with list of GroupDto objects and 200 OK status
   */
  @GetMapping
  public ResponseEntity<List<GroupDto>> getAllGroups() {
    List<GroupDto> groupDtos = appStateService.getGroups().stream()
        .map(GroupDto::fromDomain)
        .collect(Collectors.toList());
    return ResponseEntity.ok(groupDtos);
  }

  /**
   * Gets a single group by its ID.
   *
   * <p>The ID is generated from the group name (lowercase with hyphens instead of spaces).
   * @param id the URL-friendly group ID
   * @return ResponseEntity with GroupDto and 200 OK status
   * @throws ResourceNotFoundException if no group with the given ID exists
   */
  @GetMapping("/{id}")
  public ResponseEntity<GroupDto> getGroupById(@PathVariable String id) {
    Group group = findGroupById(id);
    GroupDto groupDto = GroupDto.fromDomain(group);
    return ResponseEntity.ok(groupDto);
  }

  /**
   * Creates a new group with the given name.
   *
   * <p>Request body format: {"name": "Group Name"}
   *
   * <p>The group name must be 1-40 characters and unique across all groups.
   *
   * @param request the request body containing the group name
   * @return ResponseEntity with created GroupDto and 201 Created status
   * @throws IllegalArgumentException if name is invalid or not unique
   */
  @PostMapping
  public ResponseEntity<GroupDto> createGroup(@RequestBody CreateGroupRequest request) {
    Group newGroup = appStateService.addGroup(request.getName());
    GroupDto groupDto = GroupDto.fromDomain(newGroup);
    return ResponseEntity.status(HttpStatus.CREATED).body(groupDto);
  }

  /**
   * Renames an existing group.
   *
   * <p>Request body format: {"name": "New Group Name"}
   *
   * <p>The new name must be 1-40 characters and unique across all groups (excluding the group
   * being renamed).
   *
   * @param id the URL-friendly group ID
   * @param request the request body containing the new name
   * @return ResponseEntity with updated GroupDto and 200 OK status
   * @throws ResourceNotFoundException if no group with the given ID exists
   * @throws IllegalArgumentException if new name is invalid or not unique
   */
  @PutMapping("/{id}")
  public ResponseEntity<GroupDto> renameGroup(
      @PathVariable String id,
      @RequestBody RenameGroupRequest request) {
    Group group = findGroupById(id);
    boolean success = appStateService.renameGroup(group, request.getName());
    if (!success) {
      throw new IllegalArgumentException("Group name must be unique and valid");
    }
    GroupDto groupDto = GroupDto.fromDomain(group);
    return ResponseEntity.ok(groupDto);
  }

  /**
   * Deletes an empty group.
   *
   * <p>A group can only be deleted if it contains no lists. To delete a group with lists, first
   * ungroup the lists using the ungroup endpoint.
   *
   * @param id the URL-friendly group ID
   * @return ResponseEntity with 204 No Content status
   * @throws ResourceNotFoundException if no group with the given ID exists
   * @throws IllegalArgumentException if group is not empty
   */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteGroup(@PathVariable String id) {
    Group group = findGroupById(id);
    appStateService.removeGroup(group);
    return ResponseEntity.noContent().build();
  }

  /**
   * Ungroups all lists from a group.
   *
   * <p>Removes all lists from the group and makes them ungrouped. The group itself is then
   * deleted. This operation can be performed on groups with any number of lists.
   *
   * @param id the URL-friendly group ID
   * @return ResponseEntity with 204 No Content status
   * @throws ResourceNotFoundException if no group with the given ID exists
   */
  @PostMapping("/{id}/ungroup")
  public ResponseEntity<Void> ungroupLists(@PathVariable String id) {
    Group group = findGroupById(id);
    appStateService.ungroupLists(group);
    return ResponseEntity.noContent().build();
  }

  /**
   * Adds a list to a group.
   *
   * <p>The list is removed from its current location (ungrouped or another group) and added to
   * the specified group. The list retains its name and items.
   *
   * @param groupId the URL-friendly group ID
   * @param listId the URL-friendly list ID
   * @return ResponseEntity with 204 No Content status
   * @throws ResourceNotFoundException if group or list doesn't exist
   */
  @PostMapping("/{groupId}/lists/{listId}")
  public ResponseEntity<Void> addListToGroup(
      @PathVariable String groupId,
      @PathVariable String listId) {
    Group group = findGroupById(groupId);
    GroceryList list = findListById(listId);
    appStateService.addListToGroup(list, group);
    return ResponseEntity.noContent().build();
  }

  /**
   * Removes a list from a group.
   *
   * <p>The list is removed from the group and becomes ungrouped. The list retains its name and
   * items.
   *
   * @param groupId the URL-friendly group ID
   * @param listId the URL-friendly list ID
   * @return ResponseEntity with 204 No Content status
   * @throws ResourceNotFoundException if group or list doesn't exist, or list is not in the group
   */
  @DeleteMapping("/{groupId}/lists/{listId}")
  public ResponseEntity<Void> removeListFromGroup(
      @PathVariable String groupId,
      @PathVariable String listId) {
    Group group = findGroupById(groupId);
    GroceryList list = findListById(listId);

    // Verify list is actually in this group
    if (!group.getLists().contains(list)) {
      throw new ResourceNotFoundException(
          "List '" + listId + "' is not in group '" + groupId + "'");
    }

    appStateService.moveListToUngrouped(list);
    return ResponseEntity.noContent().build();
  }

  /**
   * Finds a group by its ID.
   *
   * <p>Searches through all groups and finds the one whose generated ID matches the provided ID.
   *
   * @param id the URL-friendly group ID
   * @return the matching Group
   * @throws ResourceNotFoundException if no group with the given ID exists
   */
  private Group findGroupById(String id) {
    return appStateService.getGroups().stream()
        .filter(g -> GroupDto.generateId(g.getName()).equals(id))
        .findFirst()
        .orElseThrow(() -> new ResourceNotFoundException("Group not found: " + id));
  }

  /**
   * Finds a list by its ID.
   *
   * <p>Searches through all ungrouped lists and all lists within groups to find the one whose
   * generated ID matches the provided ID.
   *
   * @param id the URL-friendly list ID
   * @return the matching GroceryList
   * @throws ResourceNotFoundException if no list with the given ID exists
   */
  private GroceryList findListById(String id) {
    // Search ungrouped lists
    Optional<GroceryList> ungroupedMatch = appStateService.getUngroupedLists().stream()
        .filter(list -> generateListId(list.getName()).equals(id))
        .findFirst();
    if (ungroupedMatch.isPresent()) {
      return ungroupedMatch.get();
    }

    // Search lists in groups
    for (Group group : appStateService.getGroups()) {
      Optional<GroceryList> groupedMatch = group.getLists().stream()
          .filter(list -> generateListId(list.getName()).equals(id))
          .findFirst();
      if (groupedMatch.isPresent()) {
        return groupedMatch.get();
      }
    }

    throw new ResourceNotFoundException("List not found: " + id);
  }

  /**
   * Generates a URL-friendly ID from a list name.
   *
   * <p>Converts to lowercase and replaces whitespace with hyphens. 
   *
   * @param name the list name
   * @return the URL-friendly ID
   */
  private String generateListId(String name) {
    return name.toLowerCase(Locale.ROOT).replaceAll("\\s+", "-");
  }

  /** Request body for creating a group. */
  public static class CreateGroupRequest {
    private String name;

    public CreateGroupRequest() {
    }

    public String getName() {
      return name;
    }

    public void setName(String name) {
      this.name = name;
    }
  }

  /** Request body for renaming a group. */
  public static class RenameGroupRequest {
    private String name;

    public RenameGroupRequest() {
    }

    public String getName() {
      return name;
    }

    public void setName(String name) {
      this.name = name;
    }
  }
}
