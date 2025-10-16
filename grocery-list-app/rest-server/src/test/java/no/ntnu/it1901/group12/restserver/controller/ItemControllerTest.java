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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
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
 * Unit tests for ItemController.
 *
 * <p>Tests all 5 REST endpoints for item management using MockMvc with a mocked AppStateService.
 * These tests verify the controller's HTTP handling logic in isolation.
 */
@WebMvcTest(ItemController.class)
class ItemControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private AppStateService appStateService;

  @Autowired
  private ObjectMapper objectMapper;

  private GroceryList testList;

  @BeforeEach
  void setUp() {
    testList = new GroceryList("Groceries");
    testList.addItem(new GroceryItem("Milk", "1L", false));
    testList.addItem(new GroceryItem("Bread", "2 loaves", false));

    // Default mock behavior
    when(appStateService.getUngroupedLists()).thenReturn(List.of(testList));
    when(appStateService.getGroups()).thenReturn(new ArrayList<>());
  }

  // ===== GET /api/lists/{listId}/items =====

  @Test
  void testGetItems_Returns200_WhenListHasItems() throws Exception {
    mockMvc.perform(get("/api/lists/groceries/items"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].name").value("Milk"))
        .andExpect(jsonPath("$[0].quantity").value("1L"))
        .andExpect(jsonPath("$[0].checked").value(false));
  }

  @Test
  void testGetItems_Returns200WithEmptyArray_WhenListHasNoItems() throws Exception {
    GroceryList emptyList = new GroceryList("Empty");
    when(appStateService.getUngroupedLists()).thenReturn(List.of(emptyList));

    mockMvc.perform(get("/api/lists/empty/items"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$").isEmpty());
  }

  @Test
  void testGetItems_Returns404_WhenListNotFound() throws Exception {
    when(appStateService.getUngroupedLists()).thenReturn(new ArrayList<>());

    mockMvc.perform(get("/api/lists/nonexistent/items"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("List not found: nonexistent"));
  }

  // ===== POST /api/lists/{listId}/items =====

  @Test
  void testAddItem_Returns201_WhenValidData() throws Exception {
    mockMvc.perform(post("/api/lists/groceries/items")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\": \"Eggs\", \"quantity\": \"12\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Eggs"))
        .andExpect(jsonPath("$.quantity").value("12"))
        .andExpect(jsonPath("$.checked").value(false));

    verify(appStateService).addItemToList(eq(testList), any(GroceryItem.class));
  }

  @Test
  void testAddItem_Returns404_WhenListNotFound() throws Exception {
    when(appStateService.getUngroupedLists()).thenReturn(new ArrayList<>());

    mockMvc.perform(post("/api/lists/nonexistent/items")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\": \"Eggs\"}"))
        .andExpect(status().isNotFound());
  }

  @Test
  void testAddItem_Returns400_WhenNameIsEmpty() throws Exception {
    mockMvc.perform(post("/api/lists/groceries/items")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\": \"\", \"quantity\": \"1\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").exists());
  }

  @Test
  void testAddItem_Returns400_WhenListIsFull() throws Exception {
    // Create list with 500 items
    GroceryList fullList = new GroceryList("Full");
    for (int i = 0; i < 500; i++) {
      fullList.addItem(new GroceryItem("Item" + i, null));
    }
    when(appStateService.getUngroupedLists()).thenReturn(List.of(fullList));

    mockMvc.perform(post("/api/lists/full/items")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\": \"One more\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("List cannot contain more than 500 items"));
  }

  // ===== PUT /api/lists/{listId}/items/{index} =====

  @Test
  void testUpdateItem_Returns200_WhenSuccessful() throws Exception {
    mockMvc.perform(put("/api/lists/groceries/items/0")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\": \"Whole Milk\", \"quantity\": \"2L\", \"checked\": true}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Whole Milk"))
        .andExpect(jsonPath("$.quantity").value("2L"))
        .andExpect(jsonPath("$.checked").value(true));

    verify(appStateService).saveCurrentState();
  }

  @Test
  void testUpdateItem_Returns404_WhenListNotFound() throws Exception {
    when(appStateService.getUngroupedLists()).thenReturn(new ArrayList<>());

    mockMvc.perform(put("/api/lists/nonexistent/items/0")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\": \"Updated\", \"checked\": false}"))
        .andExpect(status().isNotFound());
  }

  @Test
  void testUpdateItem_Returns404_WhenIndexOutOfBounds() throws Exception {
    mockMvc.perform(put("/api/lists/groceries/items/99")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\": \"Updated\", \"checked\": false}"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("Item at index 99 not found in list groceries"));
  }

  @Test
  void testUpdateItem_Returns400_WhenNameIsInvalid() throws Exception {
    mockMvc.perform(put("/api/lists/groceries/items/0")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\": \"\", \"checked\": false}"))
        .andExpect(status().isBadRequest());
  }

  // ===== DELETE /api/lists/{listId}/items/{index} =====

  @Test
  void testDeleteItem_Returns204_WhenSuccessful() throws Exception {
    mockMvc.perform(delete("/api/lists/groceries/items/0"))
        .andExpect(status().isNoContent());

    verify(appStateService).removeItemFromList(eq(testList), any(GroceryItem.class));
  }

  @Test
  void testDeleteItem_Returns404_WhenListNotFound() throws Exception {
    when(appStateService.getUngroupedLists()).thenReturn(new ArrayList<>());

    mockMvc.perform(delete("/api/lists/nonexistent/items/0"))
        .andExpect(status().isNotFound());
  }

  @Test
  void testDeleteItem_Returns404_WhenIndexOutOfBounds() throws Exception {
    mockMvc.perform(delete("/api/lists/groceries/items/99"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("Item at index 99 not found in list groceries"));
  }

  // ===== DELETE /api/lists/{listId}/items/checked =====

  @Test
  void testClearCheckedItems_Returns200WithCount() throws Exception {
    // Mark first item as checked
    testList.getItems().get(0).setChecked(true);

    // Mock removeCheckedItemsFromList to actually remove checked items
    doAnswer(invocation -> {
      GroceryList list = invocation.getArgument(0);
      list.getItems().removeIf(GroceryItem::isChecked);
      return null;
    }).when(appStateService).removeCheckedItemsFromList(testList);

    mockMvc.perform(delete("/api/lists/groceries/items/checked"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.deletedCount").value(1));

    verify(appStateService).removeCheckedItemsFromList(testList);
  }

  @Test
  void testClearCheckedItems_Returns200WithZero_WhenNoCheckedItems() throws Exception {
    mockMvc.perform(delete("/api/lists/groceries/items/checked"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.deletedCount").value(0));
  }

  @Test
  void testClearCheckedItems_Returns404_WhenListNotFound() throws Exception {
    when(appStateService.getUngroupedLists()).thenReturn(new ArrayList<>());

    mockMvc.perform(delete("/api/lists/nonexistent/items/checked"))
        .andExpect(status().isNotFound());
  }
}
