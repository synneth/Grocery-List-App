package no.ntnu.it1901.group12.restserver.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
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
import no.ntnu.it1901.group12.core.model.GroceryItem;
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
 * Unit tests for ListController.
 *
 * <p>Tests all 5 REST endpoints for list management using MockMvc with a mocked AppStateService.
 * These tests verify the controller's HTTP handling logic in isolation.
 */
@WebMvcTest(ListController.class)
class ListControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private AppStateService appStateService;

  @Autowired
  private ObjectMapper objectMapper;

  private GroceryList testList;
  private Group testGroup;

  @BeforeEach
  void setUp() {
    testList = new GroceryList("Groceries");
    testList.addItem(new GroceryItem("Milk", "1L"));

    testGroup = new Group("Shopping");

    // Default mock behavior
    when(appStateService.getUngroupedLists()).thenReturn(new ArrayList<>());
    when(appStateService.getGroups()).thenReturn(new ArrayList<>());
  }

  // ===== GET /api/lists =====

  @Test
  void testGetAllLists_ReturnsUngroupedLists() throws Exception {
    when(appStateService.getUngroupedLists()).thenReturn(List.of(testList));

    mockMvc.perform(get("/api/lists"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].name").value("Groceries"))
        .andExpect(jsonPath("$[0].id").value("groceries"))
        .andExpect(jsonPath("$[0].items.length()").value(1))
        .andExpect(jsonPath("$[0].groupId").doesNotExist());
  }

  @Test
  void testGetAllLists_ReturnsGroupedLists() throws Exception {
    testGroup.addList(testList);
    when(appStateService.getGroups()).thenReturn(List.of(testGroup));

    mockMvc.perform(get("/api/lists"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].name").value("Groceries"))
        .andExpect(jsonPath("$[0].groupId").value("shopping"));
  }

  // ===== GET /api/lists/{id} =====

  @Test
  void testGetListById_Returns200_WhenListExists() throws Exception {
    when(appStateService.getUngroupedLists()).thenReturn(List.of(testList));

    mockMvc.perform(get("/api/lists/groceries"))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.name").value("Groceries"))
        .andExpect(jsonPath("$.id").value("groceries"))
        .andExpect(jsonPath("$.items.length()").value(1))
        .andExpect(jsonPath("$.items[0].name").value("Milk"));
  }

  @Test
  void testGetListById_Returns404_WhenListNotFound() throws Exception {
    mockMvc.perform(get("/api/lists/nonexistent"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("List not found: nonexistent"))
        .andExpect(jsonPath("$.status").value(404));
  }

  // ===== POST /api/lists =====

  @Test
  void testCreateList_Returns201_WhenValidName() throws Exception {
    GroceryList newList = new GroceryList("New List");
    when(appStateService.addList("New List")).thenReturn(newList);

    String requestBody = "{\"name\":\"New List\"}";

    mockMvc.perform(post("/api/lists")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody))
        .andExpect(status().isCreated())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.name").value("New List"))
        .andExpect(jsonPath("$.id").value("new-list"))
        .andExpect(jsonPath("$.groupId").doesNotExist());

    verify(appStateService).addList("New List");
  }

  @Test
  void testCreateList_Returns400_WhenNameIsEmpty() throws Exception {
    String requestBody = "{\"name\":\"\"}";

    mockMvc.perform(post("/api/lists")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").exists())
        .andExpect(jsonPath("$.status").value(400));
  }

  @Test
  void testCreateList_Returns400_WhenNameIsDuplicate() throws Exception {
    when(appStateService.addList("Groceries"))
        .thenThrow(new IllegalArgumentException("List name must be unique"));

    String requestBody = "{\"name\":\"Groceries\"}";

    mockMvc.perform(post("/api/lists")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("List name must be unique"))
        .andExpect(jsonPath("$.status").value(400));
  }

  // ===== PUT /api/lists/{id} =====

  @Test
  void testRenameList_Returns200_WhenSuccessful() throws Exception {
    when(appStateService.getUngroupedLists()).thenReturn(List.of(testList));
    doAnswer(invocation -> {
      GroceryList list = invocation.getArgument(0);
      String newName = invocation.getArgument(1);
      list.setName(newName);
      return true;
    }).when(appStateService).renameList(any(GroceryList.class), eq("Shopping List"));

    String requestBody = "{\"name\":\"Shopping List\"}";

    mockMvc.perform(put("/api/lists/groceries")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.name").value("Shopping List"))
        .andExpect(jsonPath("$.id").value("shopping-list"));

    verify(appStateService).renameList(any(GroceryList.class), eq("Shopping List"));
  }

  @Test
  void testRenameList_Returns404_WhenListNotFound() throws Exception {
    String requestBody = "{\"name\":\"New Name\"}";

    mockMvc.perform(put("/api/lists/nonexistent")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("List not found: nonexistent"))
        .andExpect(jsonPath("$.status").value(404));
  }

  @Test
  void testRenameList_Returns400_WhenNameIsEmpty() throws Exception {
    when(appStateService.getUngroupedLists()).thenReturn(List.of(testList));

    String requestBody = "{\"name\":\"\"}";

    mockMvc.perform(put("/api/lists/groceries")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").exists())
        .andExpect(jsonPath("$.status").value(400));
  }

  // ===== DELETE /api/lists/{id} =====

  @Test
  void testDeleteList_Returns204_WhenSuccessful() throws Exception {
    when(appStateService.getUngroupedLists()).thenReturn(List.of(testList));

    mockMvc.perform(delete("/api/lists/groceries"))
        .andExpect(status().isNoContent());

    verify(appStateService).removeList(testList);
  }

  @Test
  void testDeleteList_Returns404_WhenListNotFound() throws Exception {
    mockMvc.perform(delete("/api/lists/nonexistent"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("List not found: nonexistent"))
        .andExpect(jsonPath("$.status").value(404));
  }

}
