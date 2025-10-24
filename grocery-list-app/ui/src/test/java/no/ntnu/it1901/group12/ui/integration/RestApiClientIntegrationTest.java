package no.ntnu.it1901.group12.ui.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import no.ntnu.it1901.group12.restserver.RestServerApplication;
import no.ntnu.it1901.group12.restserver.dto.GroupDto;
import no.ntnu.it1901.group12.restserver.dto.ItemDto;
import no.ntnu.it1901.group12.restserver.dto.ListDto;
import no.ntnu.it1901.group12.ui.client.HttpException;
import no.ntnu.it1901.group12.ui.client.RestApiClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * <p>These tests verify that the actual RestApiClient from the ui module can successfully
 * communicate with the actual Spring Boot REST server. 
 *
 * <p>Unlike RestApiClientTest (WireMock), these tests start a real server
 * and test actual HTTP communication with JSON serialization/deserialization.
 */
@SpringBootTest(
    classes = RestServerApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {
        "spring.main.allow-bean-definition-overriding=true"
    })
class RestApiClientIntegrationTest {

  @LocalServerPort
  private int port;

  private RestApiClient client;

  /**
   * Set up RestApiClient and clean data before each test.
   */
  @BeforeEach
  void setUp() throws Exception {
    // Create client pointing to test server
    client = new RestApiClient("http://localhost:" + port + "/api");

    // Clean up: Delete all existing lists and groups
    List<ListDto> lists = client.getAllLists();
    for (ListDto list : lists) {
      client.deleteList(list.getId());
    }

    List<GroupDto> groups = client.getAllGroups();
    for (GroupDto group : groups) {
      // Ungroup lists first if group has any
      GroupDto fullGroup = client.getGroupById(group.getId());
      if (!fullGroup.getLists().isEmpty()) {
        client.ungroupLists(group.getId());
      }
      client.deleteGroup(group.getId());
    }
  }

  /**
   * Clean up after each test.
   */
  @AfterEach
  void tearDown() throws Exception {
    // Clean up: Delete all lists and groups
    List<ListDto> lists = client.getAllLists();
    for (ListDto list : lists) {
      client.deleteList(list.getId());
    }

    List<GroupDto> groups = client.getAllGroups();
    for (GroupDto group : groups) {
      GroupDto fullGroup = client.getGroupById(group.getId());
      if (!fullGroup.getLists().isEmpty()) {
        client.ungroupLists(group.getId());
      }
      client.deleteGroup(group.getId());
    }
  }

  /**
   * Test complete list workflow: create  add items -> update -> check -> clear -> delete.
   */
  @Test
  void testCompleteListWorkflow() throws Exception {
    // Create list
    ListDto list = client.createList("Groceries");
    assertThat(list.getName()).isEqualTo("Groceries");
    assertThat(list.getId()).isEqualTo("groceries");
    assertThat(list.getItems()).isEmpty();

    String listId = list.getId();

    // Add items
    ItemDto item1 = client.addItem(listId, "Milk", "2 liters");
    assertThat(item1.getName()).isEqualTo("Milk");
    assertThat(item1.getQuantity()).isEqualTo("2 liters");
    assertThat(item1.isChecked()).isFalse();

    ItemDto item2 = client.addItem(listId, "Eggs", "12");
    assertThat(item2.getName()).isEqualTo("Eggs");
    assertThat(item2.getQuantity()).isEqualTo("12");

    // Verify items were added
    List<ItemDto> items = client.getItems(listId);
    assertThat(items).hasSize(2);
    assertThat(items.get(0).getName()).isEqualTo("Milk");
    assertThat(items.get(1).getName()).isEqualTo("Eggs");

    // Update item (change quantity and check it)
    ItemDto updatedItem = client.updateItem(listId, 0, "Milk", "3 liters", true);
    assertThat(updatedItem.getName()).isEqualTo("Milk");
    assertThat(updatedItem.getQuantity()).isEqualTo("3 liters");
    assertThat(updatedItem.isChecked()).isTrue();

    // Verify update persisted
    items = client.getItems(listId);
    assertThat(items.get(0).getQuantity()).isEqualTo("3 liters");
    assertThat(items.get(0).isChecked()).isTrue();

    // Clear checked items
    int deletedCount = client.clearCheckedItems(listId);
    assertThat(deletedCount).isEqualTo(1);

    // Verify only unchecked item remains
    items = client.getItems(listId);
    assertThat(items).hasSize(1);
    assertThat(items.get(0).getName()).isEqualTo("Eggs");

    // Delete item
    client.deleteItem(listId, 0);
    items = client.getItems(listId);
    assertThat(items).isEmpty();

    // Delete list
    client.deleteList(listId);

    // Verify list is gone
    HttpException exception = assertThrows(HttpException.class,
        () -> client.getListById(listId));
    assertThat(exception.getStatusCode()).isEqualTo(404);
  }

  /**
   * Test group workflow: create group -> add list to group -> remove -> ungroup -> delete.
   */
  @Test
  void testGroupWorkflow() throws Exception {
    // Create group
    GroupDto group = client.createGroup("Weekly Shopping");
    assertThat(group.getName()).isEqualTo("Weekly Shopping");
    assertThat(group.getId()).isEqualTo("weekly-shopping");
    assertThat(group.getLists()).isEmpty();

    String groupId = group.getId();

    // Create two lists
    ListDto list1 = client.createList("Groceries");
    ListDto list2 = client.createList("Hardware");
    String list1Id = list1.getId();
    String list2Id = list2.getId();

    // Add lists to group
    client.addListToGroup(groupId, list1Id);
    client.addListToGroup(groupId, list2Id);

    // Verify lists are in group
    GroupDto updatedGroup = client.getGroupById(groupId);
    assertThat(updatedGroup.getLists()).hasSize(2);
    assertThat(updatedGroup.getLists())
        .extracting("name")
        .containsExactlyInAnyOrder("Groceries", "Hardware");

    // Remove one list from group
    client.removeListFromGroup(groupId, list1Id);

    // Verify list was removed
    updatedGroup = client.getGroupById(groupId);
    assertThat(updatedGroup.getLists()).hasSize(1);
    assertThat(updatedGroup.getLists().get(0).getName()).isEqualTo("Hardware");

    // Verify removed list still exists as ungrouped
    ListDto ungroupedList = client.getListById(list1Id);
    assertThat(ungroupedList.getName()).isEqualTo("Groceries");
    assertThat(ungroupedList.getGroupId()).isNull();

    // Ungroup remaining lists (this deletes the group and moves lists to ungrouped)
    client.ungroupLists(groupId);

    // Verify group is gone (ungroupLists deletes the group)
    HttpException exception = assertThrows(HttpException.class,
        () -> client.getGroupById(groupId));
    assertThat(exception.getStatusCode()).isEqualTo(404);

    // Verify lists still exist as ungrouped
    ListDto list = client.getListById(list2Id);
    assertThat(list.getName()).isEqualTo("Hardwaree");
    assertThat(list.getGroupId()).isNull();
  }

  /**
   * Test error handling: verify client properly handles 404 and 400 errors.
   */
  @Test
  void testErrorHandling() throws Exception {
    // Test 404: Get non-existent list
    HttpException exception = assertThrows(HttpException.class,
        () -> client.getListById("nonexistent"));
    assertThat(exception.getStatusCode()).isEqualTo(404);

    // Test 400: Create list with empty name
    exception = assertThrows(HttpException.class,
        () -> client.createList(""));
    assertThat(exception.getStatusCode()).isEqualTo(400);

    // Create a valid list for further tests
    ListDto list = client.createList("Test List");
    String listId = list.getId();

    // Test 400: Create duplicate list name
    exception = assertThrows(HttpException.class,
        () -> client.createList("Test List"));
    assertThat(exception.getStatusCode()).isEqualTo(400);

    // Test 404: Add item to non-existent list
    exception = assertThrows(HttpException.class,
        () -> client.addItem("nonexistent", "Item", ""));
    assertThat(exception.getStatusCode()).isEqualTo(404);

    // Test 404: Update non-existent item
    exception = assertThrows(HttpException.class,
        () -> client.updateItem(listId, 999, "Item", "", false));
    assertThat(exception.getStatusCode()).isEqualTo(404);

    // Test 404: Delete non-existent item
    exception = assertThrows(HttpException.class,
        () -> client.deleteItem(listId, 999));
    assertThat(exception.getStatusCode()).isEqualTo(404);

    // Test 404: Get non-existent group
    exception = assertThrows(HttpException.class,
        () -> client.getGroupById("nonexistent"));
    assertThat(exception.getStatusCode()).isEqualTo(404);

    // Test 400: Create group with empty name
    exception = assertThrows(HttpException.class,
        () -> client.createGroup(""));
    assertThat(exception.getStatusCode()).isEqualTo(400);
  }

  /**
   * Test data persistence: verify changes persist across multiple operations.
   */
  @Test
  void testDataPersistence() throws Exception {
    // Create list with items
    ListDto list = client.createList("Shopping List");
    String listId = list.getId();

    client.addItem(listId, "Bread", "1 loaf");
    client.addItem(listId, "Butter", "200g");
    client.addItem(listId, "Jam", "1 jar");

    // Rename list
    ListDto renamedList = client.renameList(listId, "Grocery Shopping");
    assertThat(renamedList.getName()).isEqualTo("Grocery Shopping");
    String newListId = renamedList.getId(); // ID changes with name

    // Verify items are still there after rename
    List<ItemDto> items = client.getItems(newListId);
    assertThat(items).hasSize(3);
    assertThat(items).extracting("name")
        .containsExactly("Bread", "Butter", "Jam");

    // Update middle item
    ItemDto updatedItem = client.updateItem(newListId, 1, "Butter", "250g", true);
    assertThat(updatedItem.getName()).isEqualTo("Butter");
    assertThat(updatedItem.getQuantity()).isEqualTo("250g");
    assertThat(updatedItem.isChecked()).isTrue();

    // Get list again and verify update persisted
    ListDto retrievedList = client.getListById(newListId);
    assertThat(retrievedList.getName()).isEqualTo("Grocery Shopping");
    assertThat(retrievedList.getItems()).hasSize(3);
    assertThat(retrievedList.getItems().get(1).getQuantity()).isEqualTo("250g");
    assertThat(retrievedList.getItems().get(1).isChecked()).isTrue();

    // Create group and add list
    GroupDto group = client.createGroup("Weekly");
    client.addListToGroup(group.getId(), newListId);

    // Verify list still has all items after being added to group
    items = client.getItems(newListId);
    assertThat(items).hasSize(3);

    // Verify group contains the list with correct details
    GroupDto retrievedGroup = client.getGroupById(group.getId());
    assertThat(retrievedGroup.getLists()).hasSize(1);
    assertThat(retrievedGroup.getLists().get(0).getName()).isEqualTo("Grocery Shopping");
  }
}
