package no.ntnu.it1901.group12.ui.client;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.delete;
import static com.github.tomakehurst.wiremock.client.WireMock.deleteRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.put;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import java.util.List;
import no.ntnu.it1901.group12.restserver.dto.GroupDto;
import no.ntnu.it1901.group12.restserver.dto.ItemDto;
import no.ntnu.it1901.group12.restserver.dto.ListDto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RestApiClientTest {

  private WireMockServer wireMockServer;
  private RestApiClient client;

  @BeforeEach
  void setUp() {
    wireMockServer = new WireMockServer(WireMockConfiguration.options().port(8089));
    wireMockServer.start();

    client = new RestApiClient("http://localhost:8089/api");
  }

  @AfterEach
  void tearDown() {
    wireMockServer.stop();
  }

  // List operations tests

  @Test
  void testGetAllLists_ReturnsListsSuccessfully() throws Exception {
    wireMockServer.stubFor(get(urlEqualTo("/api/lists"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("[{\"id\":\"groceries\",\"name\":\"Groceries\","
                + "\"items\":[],\"groupId\":null}]")));

    List<ListDto> lists = client.getAllLists();

    assertNotNull(lists);
    assertEquals(1, lists.size());
    assertEquals("Groceries", lists.get(0).getName());
    assertEquals("groceries", lists.get(0).getId());
  }

  @Test
  void testGetListById_ReturnsListSuccessfully() throws Exception {
    wireMockServer.stubFor(get(urlEqualTo("/api/lists/groceries"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"id\":\"groceries\",\"name\":\"Groceries\","
                + "\"items\":[],\"groupId\":null}")));

    ListDto list = client.getListById("groceries");

    assertNotNull(list);
    assertEquals("Groceries", list.getName());
    assertEquals("groceries", list.getId());
  }

  @Test
  void testGetListById_ThrowsHttpException_WhenNotFound() {
    wireMockServer.stubFor(get(urlEqualTo("/api/lists/nonexistent"))
        .willReturn(aResponse()
            .withStatus(404)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"error\":\"List not found: nonexistent\"}")));

    HttpException exception = assertThrows(HttpException.class,
        () -> client.getListById("nonexistent"));

    assertEquals(404, exception.getStatusCode());
  }

  @Test
  void testCreateList_ReturnsCreatedList() throws Exception {
    wireMockServer.stubFor(post(urlEqualTo("/api/lists"))
        .withRequestBody(equalToJson("{\"name\":\"New List\"}"))
        .willReturn(aResponse()
            .withStatus(201)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"id\":\"new-list\",\"name\":\"New List\","
                + "\"items\":[],\"groupId\":null}")));

    ListDto list = client.createList("New List");

    assertNotNull(list);
    assertEquals("New List", list.getName());
    assertEquals("new-list", list.getId());
  }

  @Test
  void testCreateList_ThrowsHttpException_WhenNameInvalid() {
    wireMockServer.stubFor(post(urlEqualTo("/api/lists"))
        .willReturn(aResponse()
            .withStatus(400)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"error\":\"List name cannot be empty\"}")));

    HttpException exception = assertThrows(HttpException.class,
        () -> client.createList(""));

    assertEquals(400, exception.getStatusCode());
  }

  @Test
  void testRenameList_ReturnsUpdatedList() throws Exception {
    wireMockServer.stubFor(put(urlEqualTo("/api/lists/groceries"))
        .withRequestBody(equalToJson("{\"name\":\"Updated Name\"}"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"id\":\"updated-name\",\"name\":\"Updated Name\","
                + "\"items\":[],\"groupId\":null}")));

    ListDto list = client.renameList("groceries", "Updated Name");

    assertNotNull(list);
    assertEquals("Updated Name", list.getName());
  }

  @Test
  void testRenameList_ThrowsHttpException_WhenNotFound() {
    wireMockServer.stubFor(put(urlEqualTo("/api/lists/nonexistent"))
        .willReturn(aResponse()
            .withStatus(404)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"error\":\"List not found\"}")));

    HttpException exception = assertThrows(HttpException.class,
        () -> client.renameList("nonexistent", "New Name"));

    assertEquals(404, exception.getStatusCode());
  }

  @Test
  void testDeleteList_SucceedsWithNoContent() throws Exception {
    wireMockServer.stubFor(delete(urlEqualTo("/api/lists/groceries"))
        .willReturn(aResponse()
            .withStatus(204)));

    // Should not throw
    client.deleteList("groceries");

    // Verify request was made
    wireMockServer.verify(deleteRequestedFor(urlEqualTo("/api/lists/groceries")));
  }

  @Test
  void testDeleteList_ThrowsHttpException_WhenNotFound() {
    wireMockServer.stubFor(delete(urlEqualTo("/api/lists/nonexistent"))
        .willReturn(aResponse()
            .withStatus(404)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"error\":\"List not found\"}")));

    HttpException exception = assertThrows(HttpException.class,
        () -> client.deleteList("nonexistent"));

    assertEquals(404, exception.getStatusCode());
  }

  // Group operations tests

  @Test
  void testGetAllGroups_ReturnsGroupsSuccessfully() throws Exception {
    wireMockServer.stubFor(get(urlEqualTo("/api/groups"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("[{\"id\":\"weekly\",\"name\":\"Weekly\","
                + "\"lists\":[]}]")));

    List<GroupDto> groups = client.getAllGroups();

    assertNotNull(groups);
    assertEquals(1, groups.size());
    assertEquals("Weekly", groups.get(0).getName());
    assertEquals("weekly", groups.get(0).getId());
  }

  @Test
  void testGetGroupById_ReturnsGroupSuccessfully() throws Exception {
    wireMockServer.stubFor(get(urlEqualTo("/api/groups/weekly"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"id\":\"weekly\",\"name\":\"Weekly\","
                + "\"lists\":[]}")));

    GroupDto group = client.getGroupById("weekly");

    assertNotNull(group);
    assertEquals("Weekly", group.getName());
    assertEquals("weekly", group.getId());
  }

  @Test
  void testGetGroupById_ThrowsHttpException_WhenNotFound() {
    wireMockServer.stubFor(get(urlEqualTo("/api/groups/nonexistent"))
        .willReturn(aResponse()
            .withStatus(404)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"error\":\"Group not found: nonexistent\"}")));

    HttpException exception = assertThrows(HttpException.class,
        () -> client.getGroupById("nonexistent"));

    assertEquals(404, exception.getStatusCode());
  }

  @Test
  void testCreateGroup_ReturnsCreatedGroup() throws Exception {
    wireMockServer.stubFor(post(urlEqualTo("/api/groups"))
        .withRequestBody(equalToJson("{\"name\":\"New Group\"}"))
        .willReturn(aResponse()
            .withStatus(201)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"id\":\"new-group\",\"name\":\"New Group\","
                + "\"lists\":[]}")));

    GroupDto group = client.createGroup("New Group");

    assertNotNull(group);
    assertEquals("New Group", group.getName());
    assertEquals("new-group", group.getId());
  }

  @Test
  void testCreateGroup_ThrowsHttpException_WhenNameInvalid() {
    wireMockServer.stubFor(post(urlEqualTo("/api/groups"))
        .willReturn(aResponse()
            .withStatus(400)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"error\":\"Group name cannot be empty\"}")));

    HttpException exception = assertThrows(HttpException.class,
        () -> client.createGroup(""));

    assertEquals(400, exception.getStatusCode());
  }

  @Test
  void testRenameGroup_ReturnsUpdatedGroup() throws Exception {
    wireMockServer.stubFor(put(urlEqualTo("/api/groups/weekly"))
        .withRequestBody(equalToJson("{\"name\":\"Updated Name\"}"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"id\":\"updated-name\",\"name\":\"Updated Name\","
                + "\"lists\":[]}")));

    GroupDto group = client.renameGroup("weekly", "Updated Name");

    assertNotNull(group);
    assertEquals("Updated Name", group.getName());
  }

  @Test
  void testRenameGroup_ThrowsHttpException_WhenNotFound() {
    wireMockServer.stubFor(put(urlEqualTo("/api/groups/nonexistent"))
        .willReturn(aResponse()
            .withStatus(404)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"error\":\"Group not found\"}")));

    HttpException exception = assertThrows(HttpException.class,
        () -> client.renameGroup("nonexistent", "New Name"));

    assertEquals(404, exception.getStatusCode());
  }

  @Test
  void testDeleteGroup_SucceedsWithNoContent() throws Exception {
    wireMockServer.stubFor(delete(urlEqualTo("/api/groups/weekly"))
        .willReturn(aResponse()
            .withStatus(204)));

    // Should not throw
    client.deleteGroup("weekly");

    // Verify request was made
    wireMockServer.verify(deleteRequestedFor(urlEqualTo("/api/groups/weekly")));
  }

  @Test
  void testDeleteGroup_ThrowsHttpException_WhenNotFound() {
    wireMockServer.stubFor(delete(urlEqualTo("/api/groups/nonexistent"))
        .willReturn(aResponse()
            .withStatus(404)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"error\":\"Group not found\"}")));

    HttpException exception = assertThrows(HttpException.class,
        () -> client.deleteGroup("nonexistent"));

    assertEquals(404, exception.getStatusCode());
  }

  @Test
  void testUngroupLists_SucceedsWithNoContent() throws Exception {
    wireMockServer.stubFor(post(urlEqualTo("/api/groups/weekly/ungroup"))
        .willReturn(aResponse()
            .withStatus(204)));

    // Should not throw
    client.ungroupLists("weekly");

    // Verify request was made
    wireMockServer.verify(postRequestedFor(urlEqualTo("/api/groups/weekly/ungroup")));
  }

  @Test
  void testAddListToGroup_SucceedsWithNoContent() throws Exception {
    wireMockServer.stubFor(post(urlEqualTo("/api/groups/weekly/lists/groceries"))
        .willReturn(aResponse()
            .withStatus(204)));

    // Should not throw
    client.addListToGroup("weekly", "groceries");

    // Verify request was made
    wireMockServer.verify(postRequestedFor(urlEqualTo("/api/groups/weekly/lists/groceries")));
  }

  @Test
  void testRemoveListFromGroup_SucceedsWithNoContent() throws Exception {
    wireMockServer.stubFor(delete(urlEqualTo("/api/groups/weekly/lists/groceries"))
        .willReturn(aResponse()
            .withStatus(204)));

    // Should not throw
    client.removeListFromGroup("weekly", "groceries");

    // Verify request was made
    wireMockServer.verify(deleteRequestedFor(urlEqualTo("/api/groups/weekly/lists/groceries")));
  }

  // Item operations tests

  @Test
  void testGetItems_ReturnsItemsSuccessfully() throws Exception {
    wireMockServer.stubFor(get(urlEqualTo("/api/lists/groceries/items"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("[{\"name\":\"Milk\",\"quantity\":\"2\",\"checked\":false}]")));

    List<ItemDto> items = client.getItems("groceries");

    assertNotNull(items);
    assertEquals(1, items.size());
    assertEquals("Milk", items.get(0).getName());
  }

  @Test
  void testAddItem_ReturnsCreatedItem() throws Exception {
    wireMockServer.stubFor(post(urlEqualTo("/api/lists/groceries/items"))
        .withRequestBody(equalToJson("{\"name\":\"Eggs\",\"quantity\":\"12\"}"))
        .willReturn(aResponse()
            .withStatus(201)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"name\":\"Eggs\",\"quantity\":\"12\",\"checked\":false}")));

    ItemDto item = client.addItem("groceries", "Eggs", "12");

    assertNotNull(item);
    assertEquals("Eggs", item.getName());
    assertEquals("12", item.getQuantity());
  }

  @Test
  void testAddItem_ThrowsHttpException_WhenNameInvalid() {
    wireMockServer.stubFor(post(urlEqualTo("/api/lists/groceries/items"))
        .willReturn(aResponse()
            .withStatus(400)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"error\":\"Item name cannot be empty\"}")));

    HttpException exception = assertThrows(HttpException.class,
        () -> client.addItem("groceries", "", ""));

    assertEquals(400, exception.getStatusCode());
  }

  @Test
  void testUpdateItem_ReturnsUpdatedItem() throws Exception {
    wireMockServer.stubFor(put(urlEqualTo("/api/lists/groceries/items/0"))
        .withRequestBody(equalToJson(
            "{\"name\":\"Milk\",\"quantity\":\"3\",\"checked\":true}"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"name\":\"Milk\",\"quantity\":\"3\",\"checked\":true}")));

    ItemDto item = client.updateItem("groceries", 0, "Milk", "3", true);

    assertNotNull(item);
    assertEquals("Milk", item.getName());
    assertEquals("3", item.getQuantity());
  }

  @Test
  void testUpdateItem_ThrowsHttpException_WhenNotFound() {
    wireMockServer.stubFor(put(urlEqualTo("/api/lists/groceries/items/999"))
        .willReturn(aResponse()
            .withStatus(404)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"error\":\"Item not found\"}")));

    HttpException exception = assertThrows(HttpException.class,
        () -> client.updateItem("groceries", 999, "Milk", "3", true));

    assertEquals(404, exception.getStatusCode());
  }

  @Test
  void testDeleteItem_SucceedsWithNoContent() throws Exception {
    wireMockServer.stubFor(delete(urlEqualTo("/api/lists/groceries/items/0"))
        .willReturn(aResponse()
            .withStatus(204)));

    // Should not throw
    client.deleteItem("groceries", 0);

    // Verify request was made
    wireMockServer.verify(deleteRequestedFor(urlEqualTo("/api/lists/groceries/items/0")));
  }

  @Test
  void testDeleteItem_ThrowsHttpException_WhenNotFound() {
    wireMockServer.stubFor(delete(urlEqualTo("/api/lists/groceries/items/999"))
        .willReturn(aResponse()
            .withStatus(404)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"error\":\"Item not found\"}")));

    HttpException exception = assertThrows(HttpException.class,
        () -> client.deleteItem("groceries", 999));

    assertEquals(404, exception.getStatusCode());
  }

  @Test
  void testClearCheckedItems_ReturnsDeletedCount() throws Exception {
    wireMockServer.stubFor(delete(urlEqualTo("/api/lists/groceries/items/checked"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"deletedCount\":3}")));

    int deletedCount = client.clearCheckedItems("groceries");

    assertEquals(3, deletedCount);
  }

  @Test
  void testClearCheckedItems_ThrowsHttpException_WhenListNotFound() {
    wireMockServer.stubFor(delete(urlEqualTo("/api/lists/nonexistent/items/checked"))
        .willReturn(aResponse()
            .withStatus(404)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"error\":\"List not found\"}")));

    HttpException exception = assertThrows(HttpException.class,
        () -> client.clearCheckedItems("nonexistent"));

    assertEquals(404, exception.getStatusCode());
  }
}
