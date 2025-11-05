package no.ntnu.it1901.group12.restserver.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import no.ntnu.it1901.group12.core.model.Group;
import no.ntnu.it1901.group12.core.model.GroceryItem;
import no.ntnu.it1901.group12.core.model.GroceryList;
import no.ntnu.it1901.group12.persistence.AppState;
import no.ntnu.it1901.group12.persistence.DataStore;
import no.ntnu.it1901.group12.persistence.JsonDataStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Unit tests for AppStateService.
 *
 * <p>Uses Mockito to mock the DataStore dependency, allowing us to test the service layer in
 * isolation without actual file I/O.
 */
class AppStateServiceTest {

  private DataStore mockDataStore;
  private AppStateService service;

  @BeforeEach
  void setUp() throws IOException {
    mockDataStore = mock(DataStore.class);

    // By default, mock returns empty state (no existing data)
    when(mockDataStore.load()).thenReturn(new AppState());

    service = AppStateService.create(mockDataStore);
  }

  @Test
  void testConstructorWithNullDataStoreThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> AppStateService.create(null));
  }

  @Test
  void testConstructorLoadsExistingData() throws IOException {
    // Setup: Create mock data with lists and groups
    GroceryList list1 = new GroceryList("Shopping");
    GroceryList list2 = new GroceryList("Work");
    GroceryList list3 = new GroceryList("Grouped List");

    Group group = new Group("My Group");
    group.addList(list3);

    List<GroceryList> allLists = new ArrayList<>();
    allLists.add(list1);
    allLists.add(list2);
    allLists.add(list3);

    List<Group> groups = new ArrayList<>();
    groups.add(group);

    AppState existingState = new AppState(allLists, groups);

    DataStore dataStore = mock(DataStore.class);
    when(dataStore.load()).thenReturn(existingState);

    // Act: Create service (should load data)
    AppStateService loadedService = AppStateService.create(dataStore);

    // Assert: Service should have loaded ungrouped lists and groups
    assertEquals(2, loadedService.getUngroupedLists().size()); // list1, list2
    assertEquals(1, loadedService.getGroups().size()); // group
    assertTrue(loadedService.getGroups().get(0).getLists().contains(list3));
  }

  @Test
  void testConstructorHandlesLoadFailureGracefully() throws IOException {
    DataStore failingDataStore = mock(DataStore.class);
    when(failingDataStore.load()).thenThrow(new IOException("File not found"));

    // Should not throw, should start with empty state
    AppStateService emptyService = AppStateService.create(failingDataStore);

    assertEquals(0, emptyService.getUngroupedLists().size());
    assertEquals(0, emptyService.getGroups().size());
  }

  @Test
  void testAddListCreatesAndSavesNewList() throws IOException {
    GroceryList list = service.addList("Groceries");

    assertEquals("Groceries", list.getName());
    assertEquals(1, service.getUngroupedLists().size());
    verify(mockDataStore, times(1)).save(any(AppState.class));
  }

  @Test
  void testAddListWithNullNameThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> service.addList(null));
  }

  @Test
  void testAddListWithEmptyNameThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> service.addList(""));
    assertThrows(IllegalArgumentException.class, () -> service.addList("   "));
  }

  @Test
  void testAddListWithNameExceeding40CharsThrowsException() {
    String longName = "a".repeat(41);
    assertThrows(IllegalArgumentException.class, () -> service.addList(longName));
  }

  @Test
  void testAddListWithDuplicateNameThrowsException() {
    service.addList("Shopping");
    assertThrows(IllegalArgumentException.class, () -> service.addList("Shopping"));
  }

  @Test
  void testAddListEnforcesUniquenessAcrossGroups() {
    Group group = service.addGroup("Work");
    GroceryList list = service.addList("Tasks");
    service.addListToGroup(list, group);

    // Now "Tasks" is in a group, should still be unique
    assertThrows(IllegalArgumentException.class, () -> service.addList("Tasks"));
  }

  @Test
  void testRemoveListRemovesUngroupedList() throws IOException {
    GroceryList list = service.addList("Shopping");

    boolean removed = service.removeList(list);

    assertTrue(removed);
    assertEquals(0, service.getUngroupedLists().size());
    verify(mockDataStore, times(2)).save(any(AppState.class)); // Once for add, once for remove
  }

  @Test
  void testRemoveListRemovesGroupedList() throws IOException {
    Group group = service.addGroup("Work");
    GroceryList list = service.addList("Tasks");
    service.addListToGroup(list, group);

    boolean removed = service.removeList(list);

    assertTrue(removed);
    assertEquals(0, group.getListCount());
    verify(mockDataStore, times(4)).save(any(AppState.class)); // add group, add list, move, remove
  }

  @Test
  void testRemoveListClearsSelectionIfSelected() {
    GroceryList list = service.addList("Shopping");
    service.selectList(list);

    service.removeList(list);

    assertFalse(service.getSelectedList().isPresent());
  }

  @Test
  void testRemoveListWithNullThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> service.removeList(null));
  }

  @Test
  void testRemoveNonExistentListReturnsFalse() throws IOException {
    GroceryList list = new GroceryList("Phantom");

    boolean removed = service.removeList(list);

    assertFalse(removed);
    verify(mockDataStore, never()).save(any(AppState.class));
  }

  @Test
  void testAddGroupCreatesAndSavesNewGroup() throws IOException {
    Group group = service.addGroup("Work");

    assertEquals("Work", group.getName());
    assertEquals(1, service.getGroups().size());
    verify(mockDataStore, times(1)).save(any(AppState.class));
  }

  @Test
  void testAddGroupWithNullNameThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> service.addGroup(null));
  }

  @Test
  void testAddGroupWithEmptyNameThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> service.addGroup(""));
  }

  @Test
  void testAddGroupWithNameExceeding40CharsThrowsException() {
    String longName = "a".repeat(41);
    assertThrows(IllegalArgumentException.class, () -> service.addGroup(longName));
  }

  @Test
  void testAddGroupWithDuplicateNameThrowsException() {
    service.addGroup("Work");
    assertThrows(IllegalArgumentException.class, () -> service.addGroup("Work"));
  }

  @Test
  void testRemoveGroupRemovesEmptyGroup() throws IOException {
    Group group = service.addGroup("Empty");

    boolean removed = service.removeGroup(group);

    assertTrue(removed);
    assertEquals(0, service.getGroups().size());
    verify(mockDataStore, times(2)).save(any(AppState.class));
  }

  @Test
  void testRemoveGroupWithListsThrowsException() {
    Group group = service.addGroup("Work");
    GroceryList list = service.addList("Tasks");
    service.addListToGroup(list, group);

    assertThrows(IllegalArgumentException.class, () -> service.removeGroup(group));
  }

  @Test
  void testRemoveGroupWithNullThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> service.removeGroup(null));
  }

  @Test
  void testAddListToGroupMovesListFromUngrouped() throws IOException {
    Group group = service.addGroup("Work");
    GroceryList list = service.addList("Tasks");

    service.addListToGroup(list, group);

    assertEquals(0, service.getUngroupedLists().size());
    assertEquals(1, group.getListCount());
    verify(mockDataStore, times(3)).save(any(AppState.class)); // add group, add list, move
  }

  @Test
  void testAddListToGroupMovesListFromAnotherGroup() throws IOException {
    Group group1 = service.addGroup("Work");
    Group group2 = service.addGroup("Personal");
    GroceryList list = service.addList("Tasks");
    service.addListToGroup(list, group1);

    service.addListToGroup(list, group2);

    assertEquals(0, group1.getListCount());
    assertEquals(1, group2.getListCount());
    verify(mockDataStore, times(5)).save(any(AppState.class));
  }

  @Test
  void testAddListToGroupWithNullListThrowsException() {
    Group group = service.addGroup("Work");
    assertThrows(IllegalArgumentException.class, () -> service.addListToGroup(null, group));
  }

  @Test
  void testAddListToGroupWithNullGroupThrowsException() {
    GroceryList list = service.addList("Tasks");
    assertThrows(IllegalArgumentException.class, () -> service.addListToGroup(list, null));
  }

  @Test
  void testUngroupListsMovesListsToUngrouped() throws IOException {
    Group group = service.addGroup("Work");
    GroceryList list1 = service.addList("Task 1");
    GroceryList list2 = service.addList("Task 2");
    service.addListToGroup(list1, group);
    service.addListToGroup(list2, group);

    service.ungroupLists(group);

    assertEquals(2, service.getUngroupedLists().size());
    assertEquals(0, service.getGroups().size());
    verify(mockDataStore, times(6)).save(any(AppState.class)); // add ops + ungroup
  }

  @Test
  void testUngroupListsWithNullThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> service.ungroupLists(null));
  }

  @Test
  void testSelectListSetsSelection() {
    GroceryList list = service.addList("Shopping");

    service.selectList(list);

    Optional<GroceryList> selected = service.getSelectedList();
    assertTrue(selected.isPresent());
    assertEquals("Shopping", selected.get().getName());
  }

  @Test
  void testSelectListReplacesExistingSelection() {
    GroceryList list1 = service.addList("List 1");
    GroceryList list2 = service.addList("List 2");

    service.selectList(list1);
    service.selectList(list2);

    Optional<GroceryList> selected = service.getSelectedList();
    assertTrue(selected.isPresent());
    assertEquals("List 2", selected.get().getName());
  }

  @Test
  void testSelectListWithNullThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> service.selectList(null));
  }

  @Test
  void testClearSelectionRemovesSelection() {
    GroceryList list = service.addList("Shopping");
    service.selectList(list);

    service.clearSelection();

    assertFalse(service.getSelectedList().isPresent());
  }

  @Test
  void testGetSelectedListWhenNothingSelected() {
    Optional<GroceryList> selected = service.getSelectedList();
    assertFalse(selected.isPresent());
  }

  @Test
  void testGetUngroupedListsReturnsUnmodifiableCopy() {
    service.addList("List 1");
    List<GroceryList> lists = service.getUngroupedLists();

    assertThrows(UnsupportedOperationException.class, () -> lists.add(new GroceryList("Hack")));
  }

  @Test
  void testGetGroupsReturnsUnmodifiableCopy() {
    service.addGroup("Group 1");
    List<Group> groups = service.getGroups();

    assertThrows(UnsupportedOperationException.class, () -> groups.add(new Group("Hack")));
  }

  // ===== Item Management Tests =====

  @Test
  void testAddItemToListAddsItemAndSaves() throws IOException {
    GroceryList list = service.addList("Shopping");
    GroceryItem item = new GroceryItem("Milk");

    service.addItemToList(list, item);

    assertEquals(1, list.getItemCount());
    assertTrue(list.getItems().contains(item));
    verify(mockDataStore, times(2)).save(any(AppState.class)); // Once for addList, once for addItem
  }

  @Test
  void testAddItemToListWithNullListThrowsException() {
    GroceryItem item = new GroceryItem("Milk");
    assertThrows(IllegalArgumentException.class, () -> service.addItemToList(null, item));
  }

  @Test
  void testAddItemToListWithNullItemThrowsException() {
    GroceryList list = service.addList("Shopping");
    assertThrows(IllegalArgumentException.class, () -> service.addItemToList(list, null));
  }

  @Test
  void testRemoveItemFromListRemovesItemAndSaves() throws IOException {
    GroceryList list = service.addList("Shopping");
    GroceryItem item = new GroceryItem("Milk");
    service.addItemToList(list, item);

    boolean removed = service.removeItemFromList(list, item);

    assertTrue(removed);
    assertEquals(0, list.getItemCount());
    assertFalse(list.getItems().contains(item));
    verify(mockDataStore, times(3)).save(any(AppState.class)); // addList, addItem, removeItem
  }

  @Test
  void testRemoveItemFromListReturnsFalseWhenItemNotFound() throws IOException {
    GroceryList list = service.addList("Shopping");
    GroceryItem item = new GroceryItem("Milk");
    GroceryItem notInList = new GroceryItem("Bread");
    service.addItemToList(list, item);

    boolean removed = service.removeItemFromList(list, notInList);

    assertFalse(removed);
    assertEquals(1, list.getItemCount()); // Item should still be there
    verify(mockDataStore, times(2)).save(any(AppState.class)); // Only addList and addItem, no remove save
  }

  @Test
  void testRemoveItemFromListWithNullListThrowsException() {
    GroceryItem item = new GroceryItem("Milk");
    assertThrows(IllegalArgumentException.class, () -> service.removeItemFromList(null, item));
  }

  @Test
  void testRemoveItemFromListWithNullItemThrowsException() {
    GroceryList list = service.addList("Shopping");
    assertThrows(IllegalArgumentException.class, () -> service.removeItemFromList(list, null));
  }

  @Test
  void testSaveCurrentStateCallsSave() throws IOException {
    service.saveCurrentState();

    verify(mockDataStore, times(1)).save(any(AppState.class));
  }

  // ===== List Movement Tests =====

  @Test
  void testFindParentGroup_ListInGroup() {
    Group group = service.addGroup("Work");
    GroceryList list = service.addList("Tasks");
    service.addListToGroup(list, group);

    Optional<Group> parent = service.findParentGroup(list);

    assertTrue(parent.isPresent());
    assertEquals(group, parent.get());
  }

  @Test
  void testFindParentGroup_UngroupedList() {
    GroceryList list = service.addList("Shopping");

    Optional<Group> parent = service.findParentGroup(list);

    assertFalse(parent.isPresent());
  }

  @Test
  void testMoveListToUngrouped_FromGroup() throws IOException {
    Group group = service.addGroup("Work");
    GroceryList list = service.addList("Tasks");
    service.addListToGroup(list, group);

    service.moveListToUngrouped(list);

    assertEquals(0, group.getListCount());
    assertTrue(service.getUngroupedLists().contains(list));
    verify(mockDataStore, times(4)).save(any(AppState.class)); // add group, add list, move to group, move to ungrouped
  }

  @Test
  void testMoveListToUngrouped_AlreadyUngrouped() throws IOException {
    GroceryList list = service.addList("Shopping");

    service.moveListToUngrouped(list);

    assertTrue(service.getUngroupedLists().contains(list));
    verify(mockDataStore, times(1)).save(any(AppState.class)); // Only add list saves (no save when already ungrouped)
  }

  @Test
  void testMoveListToUngrouped_WithNullThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> service.moveListToUngrouped(null));
  }

  @Test
  void testRemoveCheckedItemsFromList_MixedItems() throws IOException {
    GroceryList list = service.addList("Shopping");
    GroceryItem item1 = new GroceryItem("Milk");
    GroceryItem item2 = new GroceryItem("Bread");
    GroceryItem item3 = new GroceryItem("Eggs");

    item1.setChecked(true);  // Checked
    item2.setChecked(false); // Unchecked
    item3.setChecked(true);  // Checked

    service.addItemToList(list, item1);
    service.addItemToList(list, item2);
    service.addItemToList(list, item3);

    List<GroceryItem> removed = service.removeCheckedItemsFromList(list);

    assertEquals(2, removed.size());
    assertTrue(removed.contains(item1));
    assertTrue(removed.contains(item3));
    assertEquals(1, list.getItemCount());
    assertTrue(list.getItems().contains(item2));
    verify(mockDataStore, times(5)).save(any(AppState.class)); // add list, add 3 items, remove checked
  }

  @Test
  void testRemoveCheckedItemsFromList_NoCheckedItems() throws IOException {
    GroceryList list = service.addList("Shopping");
    GroceryItem item1 = new GroceryItem("Milk");
    GroceryItem item2 = new GroceryItem("Bread");

    service.addItemToList(list, item1);
    service.addItemToList(list, item2);

    List<GroceryItem> removed = service.removeCheckedItemsFromList(list);

    assertEquals(0, removed.size());
    assertEquals(2, list.getItemCount());
    verify(mockDataStore, times(3)).save(any(AppState.class)); // add list, add 2 items (no save for remove)
  }

  @Test
  void testRemoveCheckedItemsFromList_AllChecked() throws IOException {
    GroceryList list = service.addList("Shopping");
    GroceryItem item1 = new GroceryItem("Milk");
    GroceryItem item2 = new GroceryItem("Bread");

    item1.setChecked(true);
    item2.setChecked(true);

    service.addItemToList(list, item1);
    service.addItemToList(list, item2);

    List<GroceryItem> removed = service.removeCheckedItemsFromList(list);

    assertEquals(2, removed.size());
    assertEquals(0, list.getItemCount());
    verify(mockDataStore, times(4)).save(any(AppState.class)); // add list, add 2 items, remove checked
  }

  @Test
  void testRemoveCheckedItemsFromList_EmptyList() throws IOException {
    GroceryList list = service.addList("Shopping");

    List<GroceryItem> removed = service.removeCheckedItemsFromList(list);

    assertEquals(0, removed.size());
    assertEquals(0, list.getItemCount());
    verify(mockDataStore, times(1)).save(any(AppState.class)); // Only add list saves
  }

  @Test
  void testRemoveCheckedItemsFromList_WithNullThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> service.removeCheckedItemsFromList(null));
  }

  // ===== Integration Tests =====

  /**
   * Integration test that verifies grouped lists are not duplicated after a full JSON
   * serialization/deserialization cycle.
   *
   * <p>This test reproduces the bug fixed in issue #145: When AppState is saved to JSON and
   * loaded back, Jackson creates separate object instances for grouped lists (one in the flat
   * lists array, one inside the group). The loadData() method must use name-based matching
   * instead of object identity to correctly identify grouped lists.
   */
  @Test
  void testGroupedListsNotDuplicatedAfterJsonRoundtrip(@TempDir Path tempDir) throws IOException {
    // Setup: Create test data with grouped and ungrouped lists
    GroceryList ungroupedList1 = new GroceryList("Shopping");
    GroceryList ungroupedList2 = new GroceryList("Work Tasks");
    GroceryList groupedList1 = new GroceryList("Weekly Groceries");
    GroceryList groupedList2 = new GroceryList("Monthly Groceries");

    Group groceryGroup = new Group("Grocery Lists");
    groceryGroup.addList(groupedList1);
    groceryGroup.addList(groupedList2);

    // Create AppState with all lists (ungrouped + grouped)
    List<GroceryList> allLists = new ArrayList<>();
    allLists.add(ungroupedList1);
    allLists.add(ungroupedList2);
    allLists.add(groupedList1);
    allLists.add(groupedList2);

    List<Group> groups = new ArrayList<>();
    groups.add(groceryGroup);

    AppState originalState = new AppState(allLists, groups);

    // Act 1: Save to JSON using JsonDataStore
    Path dataFile = tempDir.resolve("test-state.json");
    JsonDataStore jsonDataStore = new JsonDataStore(dataFile.toString());
    jsonDataStore.save(originalState);

    // Act 2: Load from JSON (this creates separate object instances)
    AppState loadedState = jsonDataStore.load();

    // Act 3: Create AppStateService with loaded state (triggers loadData())
    AppStateService loadedService = AppStateService.create(jsonDataStore);

    // Assert: Verify ungrouped lists are correct (should NOT include grouped lists)
    List<GroceryList> ungroupedLists = loadedService.getUngroupedLists();
    assertEquals(2, ungroupedLists.size(), "Should have exactly 2 ungrouped lists");
    assertTrue(ungroupedLists.stream().anyMatch(l -> l.getName().equals("Shopping")),
        "Shopping list should be ungrouped");
    assertTrue(ungroupedLists.stream().anyMatch(l -> l.getName().equals("Work Tasks")),
        "Work Tasks list should be ungrouped");

    // Assert: Verify grouped lists are NOT in ungrouped lists
    assertFalse(ungroupedLists.stream().anyMatch(l -> l.getName().equals("Weekly Groceries")),
        "Weekly Groceries should NOT be in ungrouped lists (it's in a group)");
    assertFalse(ungroupedLists.stream().anyMatch(l -> l.getName().equals("Monthly Groceries")),
        "Monthly Groceries should NOT be in ungrouped lists (it's in a group)");

    // Assert: Verify group contains correct lists
    List<Group> loadedGroups = loadedService.getGroups();
    assertEquals(1, loadedGroups.size(), "Should have exactly 1 group");
    Group loadedGroup = loadedGroups.get(0);
    assertEquals("Grocery Lists", loadedGroup.getName());
    assertEquals(2, loadedGroup.getListCount(), "Group should contain exactly 2 lists");
    assertTrue(loadedGroup.getLists().stream()
        .anyMatch(l -> l.getName().equals("Weekly Groceries")),
        "Group should contain Weekly Groceries");
    assertTrue(loadedGroup.getLists().stream()
        .anyMatch(l -> l.getName().equals("Monthly Groceries")),
        "Group should contain Monthly Groceries");
  }
}
