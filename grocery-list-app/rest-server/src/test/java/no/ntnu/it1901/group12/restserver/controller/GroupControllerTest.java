package no.ntnu.it1901.group12.restserver.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import no.ntnu.it1901.group12.core.model.Group;
import no.ntnu.it1901.group12.core.model.GroceryList;
import no.ntnu.it1901.group12.restserver.service.AppStateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Unit tests for GroupController.
 *
 * <p>Tests all 8 REST endpoints for group management using MockMvc with a mocked AppStateService.
 * These tests verify the controller's HTTP handling logic in isolation.
 */
@WebMvcTest(GroupController.class)
class GroupControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private AppStateService appStateService;

  @Autowired
  private ObjectMapper objectMapper;

  private Group testGroup;
  private GroceryList testList;

  @BeforeEach
  void setUp() {
    // Create test group with a list
    testGroup = new Group("Shopping");
    testList = new GroceryList("Groceries");
    testGroup.addList(testList);

    // Default mock setup - return empty lists
    when(appStateService.getGroups()).thenReturn(new ArrayList<>());
    when(appStateService.getUngroupedLists()).thenReturn(new ArrayList<>());
  }

  // ===== GET /api/groups =====

  @Test
  void testGetAllGroups_ReturnsAllGroups_WhenGroupsExist() throws Exception {
    // Given
    Group group1 = new Group("Shopping");
    Group group2 = new Group("Work");
    when(appStateService.getGroups()).thenReturn(List.of(group1, group2));

    // When & Then
    mockMvc.perform(get("/api/groups"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].name").value("Shopping"))
        .andExpect(jsonPath("$[0].id").value("shopping"))
        .andExpect(jsonPath("$[1].name").value("Work"))
        .andExpect(jsonPath("$[1].id").value("work"));
  }

  // ===== GET /api/groups/{id} =====

  @Test
  void testGetGroupById_Returns200WithGroupDto_WhenGroupExists() throws Exception {
    // Given
    when(appStateService.getGroups()).thenReturn(List.of(testGroup));

    // When & Then
    mockMvc.perform(get("/api/groups/shopping"))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id").value("shopping"))
        .andExpect(jsonPath("$.name").value("Shopping"))
        .andExpect(jsonPath("$.lists").isArray())
        .andExpect(jsonPath("$.lists.length()").value(1))
        .andExpect(jsonPath("$.lists[0].name").value("Groceries"));
  }

  @Test
  void testGetGroupById_Returns404_WhenGroupNotFound() throws Exception {
    // Given: appStateService returns empty list (already set in setUp)

    // When & Then
    mockMvc.perform(get("/api/groups/nonexistent"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("Group not found: nonexistent"))
        .andExpect(jsonPath("$.status").value(404));
  }

  // ===== POST /api/groups =====

  @Test
  void testCreateGroup_Returns201WithGroupDto_WhenValidName() throws Exception {
    // Given
    Group newGroup = new Group("New Group");
    when(appStateService.addGroup("New Group")).thenReturn(newGroup);

    String requestBody = "{\"name\":\"New Group\"}";

    // When & Then
    mockMvc.perform(post("/api/groups")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody))
        .andExpect(status().isCreated())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.name").value("New Group"))
        .andExpect(jsonPath("$.id").value("new-group"))
        .andExpect(jsonPath("$.lists").isArray())
        .andExpect(jsonPath("$.lists").isEmpty());

    verify(appStateService).addGroup("New Group");
  }

  @Test
  void testCreateGroup_Returns400_WhenNameIsEmpty() throws Exception {
    // Given
    when(appStateService.addGroup(""))
        .thenThrow(new IllegalArgumentException("Group name cannot be empty"));

    String requestBody = "{\"name\":\"\"}";

    // When & Then
    mockMvc.perform(post("/api/groups")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Group name cannot be empty"))
        .andExpect(jsonPath("$.status").value(400));
  }

  @Test
  void testCreateGroup_Returns400_WhenNameIsDuplicate() throws Exception {
    // Given
    when(appStateService.addGroup("Shopping"))
        .thenThrow(new IllegalArgumentException("Group name must be unique"));

    String requestBody = "{\"name\":\"Shopping\"}";

    // When & Then
    mockMvc.perform(post("/api/groups")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Group name must be unique"))
        .andExpect(jsonPath("$.status").value(400));
  }

  // ===== PUT /api/groups/{id} =====

  @Test
  void testRenameGroup_Returns200WithUpdatedDto_WhenSuccessful() throws Exception {
    // Given
    when(appStateService.getGroups()).thenReturn(List.of(testGroup));
    doAnswer(invocation -> {
      Group group = invocation.getArgument(0);
      String newName = invocation.getArgument(1);
      group.setName(newName);
      return true;
    }).when(appStateService).renameGroup(any(Group.class), eq("Updated Shopping"));

    String requestBody = "{\"name\":\"Updated Shopping\"}";

    // When & Then
    mockMvc.perform(put("/api/groups/shopping")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.name").value("Updated Shopping"))
        .andExpect(jsonPath("$.id").value("updated-shopping"));

    verify(appStateService).renameGroup(any(Group.class), eq("Updated Shopping"));
  }

  // ===== DELETE /api/groups/{id} =====

  @Test
  void testDeleteGroup_Returns204_WhenGroupIsEmpty() throws Exception {
    // Given
    Group emptyGroup = new Group("Empty Group");
    when(appStateService.getGroups()).thenReturn(List.of(emptyGroup));
    when(appStateService.removeGroup(any(Group.class))).thenReturn(true);

    // When & Then
    mockMvc.perform(delete("/api/groups/empty-group"))
        .andExpect(status().isNoContent());

    verify(appStateService).removeGroup(any(Group.class));
  }

  @Test
  void testDeleteGroup_Returns400_WhenGroupHasLists() throws Exception {
    // Given
    when(appStateService.getGroups()).thenReturn(List.of(testGroup));
    doThrow(new IllegalArgumentException(
        "Cannot delete group with lists. Use ungroup endpoint instead."))
        .when(appStateService).removeGroup(any(Group.class));

    // When & Then
    mockMvc.perform(delete("/api/groups/shopping"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error")
            .value("Cannot delete group with lists. Use ungroup endpoint instead."))
        .andExpect(jsonPath("$.status").value(400));
  }

  // ===== POST /api/groups/{id}/ungroup =====

  @Test
  void testUngroupLists_Returns204_WhenSuccessful() throws Exception {
    // Given
    when(appStateService.getGroups()).thenReturn(List.of(testGroup));

    // When & Then
    mockMvc.perform(post("/api/groups/shopping/ungroup"))
        .andExpect(status().isNoContent());

    verify(appStateService).ungroupLists(any(Group.class));
  }

  // ===== POST /api/groups/{groupId}/lists/{listId} =====

  @Test
  void testAddListToGroup_Returns204_WhenSuccessful() throws Exception {
    // Given
    Group group = new Group("Shopping");
    GroceryList list = new GroceryList("Groceries");
    when(appStateService.getGroups()).thenReturn(List.of(group));
    when(appStateService.getUngroupedLists()).thenReturn(List.of(list));

    // When & Then
    mockMvc.perform(post("/api/groups/shopping/lists/groceries"))
        .andExpect(status().isNoContent());

    verify(appStateService).addListToGroup(any(GroceryList.class), any(Group.class));
  }

  @Test
  void testAddListToGroup_Returns404_WhenListNotFound() throws Exception {
    // Given
    when(appStateService.getGroups()).thenReturn(List.of(testGroup));

    // When & Then
    mockMvc.perform(post("/api/groups/shopping/lists/nonexistent"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("List not found: nonexistent"))
        .andExpect(jsonPath("$.status").value(404));
  }

  // ===== DELETE /api/groups/{groupId}/lists/{listId} =====

  @Test
  void testRemoveListFromGroup_Returns204_WhenSuccessful() throws Exception {
    // Given
    when(appStateService.getGroups()).thenReturn(List.of(testGroup));

    // When & Then
    mockMvc.perform(delete("/api/groups/shopping/lists/groceries"))
        .andExpect(status().isNoContent());

    verify(appStateService).moveListToUngrouped(any(GroceryList.class));
  }

}
