package no.ntnu.it1901.group12.restserver.dto;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import no.ntnu.it1901.group12.core.model.GroceryList;

/**
 * Data Transfer Object for GroceryList.
 *
 * <p>This class represents a grocery list in JSON format for REST API requests and responses.
 * It includes an ID generated from the list name for URL-friendly resource identification.
 */
public class ListDto {
  private String id;
  private String name;
  private List<ItemDto> items;
  private String groupId;

  /**
   * Default constructor for JSON deserialization.
   */
  public ListDto() {
    // Required by Jackson for JSON deserialization
  }

  /**
   * Constructs a ListDto with all fields.
   *
   * @param id the URL-friendly ID
   * @param name the list name
   * @param items the list of items
   * @param groupId the parent group ID (null if ungrouped)
   */
  public ListDto(String id, String name, List<ItemDto> items, String groupId) {
    this.id = id;
    this.name = name;
    this.items = items;
    this.groupId = groupId;
  }

  /**
   * Converts a domain model GroceryList to a ListDto.
   *
   * @param list the domain model list
   * @param groupId the parent group ID (null if ungrouped)
   * @return the corresponding ListDto
   */
  public static ListDto fromDomain(GroceryList list, String groupId) {
    String id = generateId(list.getName());
    List<ItemDto> items = list.getItems().stream()
        .map(ItemDto::fromDomain)
        .collect(Collectors.toList());
    return new ListDto(id, list.getName(), items, groupId);
  }

  /**
   * Converts this ListDto to a domain model GroceryList.
   *
   * @return a new GroceryList with this DTO's values
   */
  public GroceryList toDomain() {
    GroceryList list = new GroceryList(name);
    if (items != null) {
      for (ItemDto itemDto : items) {
        list.addItem(itemDto.toDomain());
      }
    }
    return list;
  }

  /**
   * Generates a URL-friendly ID from a list name.
   *
   * <p>Converts to lowercase and replaces whitespace with hyphens.
   * Example: "My Grocery List" → "my-grocery-list"
   *
   * @param name the list name
   * @return the URL-friendly ID
   */
  private static String generateId(String name) {
    return name.toLowerCase(Locale.ROOT).replaceAll("\\s+", "-");
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public List<ItemDto> getItems() {
    return items;
  }

  public void setItems(List<ItemDto> items) {
    this.items = items;
  }

  public String getGroupId() {
    return groupId;
  }

  public void setGroupId(String groupId) {
    this.groupId = groupId;
  }
}
