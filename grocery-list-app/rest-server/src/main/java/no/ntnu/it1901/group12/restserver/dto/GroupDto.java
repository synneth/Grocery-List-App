package no.ntnu.it1901.group12.restserver.dto;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import no.ntnu.it1901.group12.core.model.Group;
import no.ntnu.it1901.group12.core.model.GroceryList;

/**
 * Data Transfer Object for Group in the REST API.
 *
 * <p>This class represents a group as JSON for REST API responses and requests. Groups are
 * identified by an ID generated from the group name (lowercase with hyphens instead of spaces).
 */
public class GroupDto {

  private String id;
  private String name;
  private List<ListDto> lists;

  /**
   * Default constructor for Jackson deserialization.
   */
  public GroupDto() {
    // Jackson will use setters to populate fields
  }

  /**
   * Constructs a GroupDto with all fields.
   *
   * @param id the group ID (generated from name)
   * @param name the group name
   * @param lists the lists in this group
   */
  public GroupDto(String id, String name, List<ListDto> lists) {
    this.id = id;
    this.name = name;
    this.lists = lists;
  }

  /**
   * Converts a domain Group to a GroupDto.
   *
   * @param group the domain model group to convert
   * @return GroupDto representing the same data
   */
  public static GroupDto fromDomain(Group group) {
    String groupId = generateId(group.getName());
    List<ListDto> listDtos = group.getLists().stream()
        .map(list -> ListDto.fromDomain(list, groupId))
        .collect(Collectors.toList());
    return new GroupDto(groupId, group.getName(), listDtos);
  }

  /**
   * Converts this GroupDto to a domain Group.
   *
   * @return Group with the same data
   */
  public Group toDomain() {
    Group group = new Group(name);
    if (lists != null) {
      for (ListDto listDto : lists) {
        GroceryList list = listDto.toDomain();
        group.addList(list);
      }
    }
    return group;
  }

  /**
   * Generates a URL-friendly ID from a group name.
   *
   * <p>Converts name to lowercase and replaces spaces with hyphens.
   *
   * @param name the group name
   * @return URL-friendly ID
   */
  public static String generateId(String name) {
    return name.toLowerCase(Locale.ROOT).replaceAll("\\s+", "-");
  }

  /**
   * Returns the group ID.
   *
   * @return the ID
   */
  public String getId() {
    return id;
  }

  /**
   * Sets the group ID.
   *
   * @param id the ID
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Returns the group name.
   *
   * @return the name
   */
  public String getName() {
    return name;
  }

  /**
   * Sets the group name.
   *
   * @param name the name
   */
  public void setName(String name) {
    this.name = name;
  }

  /**
   * Returns the lists in this group.
   *
   * @return the lists
   */
  public List<ListDto> getLists() {
    return lists;
  }

  /**
   * Sets the lists in this group.
   *
   * @param lists the lists
   */
  public void setLists(List<ListDto> lists) {
    this.lists = lists;
  }
}
