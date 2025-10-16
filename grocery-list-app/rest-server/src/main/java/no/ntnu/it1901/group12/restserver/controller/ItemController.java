package no.ntnu.it1901.group12.restserver.controller;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import no.ntnu.it1901.group12.core.model.GroceryItem;
import no.ntnu.it1901.group12.core.model.GroceryList;
import no.ntnu.it1901.group12.core.model.Group;
import no.ntnu.it1901.group12.restserver.dto.ItemDto;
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
  public ItemController(AppStateService appStateService) {
    this.appStateService = appStateService;
  }

  /**
   * Gets all items in a list.
   *
   * <p>Returns all grocery items in the specified list as an array of ItemDto objects.
   *
   * @param listId the list ID (derived from list name)
   * @return 200 OK with array of ItemDto
   * @throws ResourceNotFoundException if list doesn't exist
   */
  @GetMapping
  public ResponseEntity<List<ItemDto>> getItems(@PathVariable String listId) {
    GroceryList list = findListById(listId);

    List<ItemDto> items = list.getItems().stream()
        .map(ItemDto::fromDomain)
        .collect(Collectors.toList());

    return ResponseEntity.ok(items);
  }

  /**
   * Adds a new item to a list.
   *
   * <p>Creates a new grocery item with the provided name and quantity, and adds it to the
   * specified list. The item is added to the end of the list.
   *
   * @param listId the list ID (derived from list name)
   * @param request the item data (name and quantity)
   * @return 201 Created with the new ItemDto
   * @throws ResourceNotFoundException if list doesn't exist
   * @throws IllegalArgumentException if validation fails or list is full
   */
  @PostMapping
  public ResponseEntity<ItemDto> addItem(
      @PathVariable String listId,
      @RequestBody AddItemRequest request) {

    GroceryList list = findListById(listId);

    // Validate request
    if (request.getName() == null || request.getName().trim().isEmpty()) {
      throw new IllegalArgumentException("Item name cannot be empty");
    }

    // Check list size limit (500 items)
    if (list.getItems().size() >= 500) {
      throw new IllegalArgumentException("List cannot contain more than 500 items");
    }

    // Create item
    GroceryItem newItem = new GroceryItem(
        request.getName(),
        request.getQuantity(),
        false  // New items start unchecked
    );

    // Add to list
    appStateService.addItemToList(list, newItem);

    // Convert to DTO
    ItemDto dto = ItemDto.fromDomain(newItem);

    return ResponseEntity.status(HttpStatus.CREATED).body(dto);
  }

  /**
   * Updates an existing item in a list.
   *
   * <p>Replaces the item at the specified index with new data. All fields (name, quantity,
   * checked) are updated.
   *
   * @param listId the list ID (derived from list name)
   * @param index the item index (0-based)
   * @param request the updated item data
   * @return 200 OK with updated ItemDto
   * @throws ResourceNotFoundException if list or index doesn't exist
   * @throws IllegalArgumentException if validation fails
   */
  @PutMapping("/{index}")
  public ResponseEntity<ItemDto> updateItem(
      @PathVariable String listId,
      @PathVariable int index,
      @RequestBody UpdateItemRequest request) {

    GroceryList list = findListById(listId);

    // Validate index
    if (index < 0 || index >= list.getItems().size()) {
      throw new ResourceNotFoundException(
          "Item at index " + index + " not found in list " + listId);
    }

    // Validate request
    if (request.getName() == null || request.getName().trim().isEmpty()) {
      throw new IllegalArgumentException("Item name cannot be empty");
    }

    // Get the item at the index
    GroceryItem item = list.getItems().get(index);

    // Update item fields
    item.setName(request.getName());
    item.setQuantity(request.getQuantity());
    item.setChecked(request.isChecked());

    // Save changes
    appStateService.saveCurrentState();

    // Convert to DTO
    ItemDto dto = ItemDto.fromDomain(item);

    return ResponseEntity.ok(dto);
  }

  /**
   * Deletes an item from a list.
   *
   * <p>Removes the item at the specified index from the list.
   *
   * @param listId the list ID (derived from list name)
   * @param index the item index (0-based)
   * @return 204 No Content if successful
   * @throws ResourceNotFoundException if list or index doesn't exist
   */
  @DeleteMapping("/{index}")
  public ResponseEntity<Void> deleteItem(
      @PathVariable String listId,
      @PathVariable int index) {

    GroceryList list = findListById(listId);

    // Validate index
    if (index < 0 || index >= list.getItems().size()) {
      throw new ResourceNotFoundException(
          "Item at index " + index + " not found in list " + listId);
    }

    // Get the item at the index and remove it
    GroceryItem item = list.getItems().get(index);
    appStateService.removeItemFromList(list, item);

    return ResponseEntity.noContent().build();
  }

  /**
   * Deletes all checked items from a list.
   *
   * <p>Removes all items that have been marked as checked/purchased from the list.
   *
   * @param listId the list ID (derived from list name)
   * @return 200 OK with count of deleted items
   * @throws ResourceNotFoundException if list doesn't exist
   */
  @DeleteMapping("/checked")
  public ResponseEntity<ClearCheckedResponse> clearCheckedItems(@PathVariable String listId) {
    GroceryList list = findListById(listId);

    // Count items before deletion
    int countBefore = list.getItems().size();

    // Remove checked items
    appStateService.removeCheckedItemsFromList(list);

    // Count items after deletion
    int countAfter = list.getItems().size();
    int deletedCount = countBefore - countAfter;

    // Return count of deleted items
    ClearCheckedResponse response = new ClearCheckedResponse(deletedCount);
    return ResponseEntity.ok(response);
  }

  /**
   * Finds a grocery list by its ID.
   *
   * <p>Searches both ungrouped lists and lists within groups. The ID is generated
   * from the list name by converting to lowercase and replacing spaces with hyphens.
   *
   * @param listId the list ID (derived from list name)
   * @return the matching GroceryList
   * @throws ResourceNotFoundException if no list with the given ID exists
   */
  private GroceryList findListById(String listId) {
    // Search ungrouped lists
    Optional<GroceryList> ungroupedMatch = appStateService.getUngroupedLists().stream()
        .filter(list -> generateId(list.getName()).equals(listId))
        .findFirst();
    if (ungroupedMatch.isPresent()) {
      return ungroupedMatch.get();
    }

    // Search lists in groups
    for (Group group : appStateService.getGroups()) {
      Optional<GroceryList> groupedMatch = group.getLists().stream()
          .filter(list -> generateId(list.getName()).equals(listId))
          .findFirst();
      if (groupedMatch.isPresent()) {
        return groupedMatch.get();
      }
    }

    throw new ResourceNotFoundException("List not found: " + listId);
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

  /** Request body for adding an item. */
  public static class AddItemRequest {
    private String name;
    private String quantity;

    public AddItemRequest() {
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
  }

  /** Request body for updating an item. */
  public static class UpdateItemRequest {
    private String name;
    private String quantity;
    private boolean checked;

    public UpdateItemRequest() {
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

  /** Response body for clearing checked items. */
  public static class ClearCheckedResponse {
    private int deletedCount;

    public ClearCheckedResponse() {
    }

    public ClearCheckedResponse(int deletedCount) {
      this.deletedCount = deletedCount;
    }

    public int getDeletedCount() {
      return deletedCount;
    }

    public void setDeletedCount(int deletedCount) {
      this.deletedCount = deletedCount;
    }
  }
}
