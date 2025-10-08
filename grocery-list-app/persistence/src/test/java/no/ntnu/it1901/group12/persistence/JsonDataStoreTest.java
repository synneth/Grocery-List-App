package no.ntnu.it1901.group12.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import no.ntnu.it1901.group12.core.model.GroceryItem;
import no.ntnu.it1901.group12.core.model.GroceryList;
import no.ntnu.it1901.group12.core.model.Group;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests for JsonDataStore. */
class JsonDataStoreTest {

  @TempDir Path tempDir;

  private JsonDataStore dataStore;
  private File testFile;

  @BeforeEach
  void setUp() {
    testFile = tempDir.resolve("test-data.json").toFile();
    dataStore = new JsonDataStore(testFile.getAbsolutePath());
  }

  @AfterEach
  void tearDown() {
    if (testFile.exists()) {
      testFile.delete();
    }
  }

  @Test
  void testConstructorWithNullPathThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> new JsonDataStore(null));
  }

  @Test
  void testConstructorWithEmptyPathThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> new JsonDataStore(""));
  }

  @Test
  void testConstructorWithWhitespacePathThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> new JsonDataStore("   "));
  }

  @Test
  void testSaveWithNullStateThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> dataStore.save(null));
  }

  @Test
  void testLoadWithNonExistentFileReturnsEmptyState() throws IOException {
    AppState loaded = dataStore.load();
    assertNotNull(loaded);
    assertEquals(0, loaded.getLists().size());
    assertEquals(0, loaded.getGroups().size());
  }

  @Test
  void testSaveCreatesFile() throws IOException {
    AppState state = new AppState();
    dataStore.save(state);
    assertTrue(testFile.exists());
  }

  @Test
  void testSaveCreatesParentDirectory() throws IOException {
    File nestedFile = tempDir.resolve("data/nested/test.json").toFile();
    JsonDataStore nestedStore = new JsonDataStore(nestedFile.getAbsolutePath());

    AppState state = new AppState();
    nestedStore.save(state);

    assertTrue(nestedFile.exists());
    assertTrue(nestedFile.getParentFile().exists());
  }

  @Test
  void testSaveAndLoadEmptyState() throws IOException {
    AppState original = new AppState();

    dataStore.save(original);
    AppState loaded = dataStore.load();

    assertNotNull(loaded);
    assertEquals(0, loaded.getLists().size());
    assertEquals(0, loaded.getGroups().size());
  }

  @Test
  void testSaveAndLoadWithLists() throws IOException {
    // Create lists with items
    GroceryList list1 = new GroceryList("Shopping List");
    list1.addItem(new GroceryItem("Milk", "2L", false));
    list1.addItem(new GroceryItem("Bread", "1", true));

    GroceryList list2 = new GroceryList("Weekly List");
    list2.addItem(new GroceryItem("Eggs", "12", false));

    AppState original = new AppState(Arrays.asList(list1, list2), Arrays.asList());

    dataStore.save(original);
    AppState loaded = dataStore.load();

    assertNotNull(loaded);
    assertEquals(2, loaded.getLists().size());
    assertEquals(0, loaded.getGroups().size());

    // Verify first list
    GroceryList loadedList1 = loaded.getLists().get(0);
    assertEquals("Shopping List", loadedList1.getName());
    assertEquals(2, loadedList1.getItemCount());

    // Verify first item
    GroceryItem loadedItem1 = loadedList1.getItems().get(0);
    assertEquals("Milk", loadedItem1.getName());
    assertEquals("2L", loadedItem1.getQuantity());
    assertEquals(false, loadedItem1.isChecked());

    // Verify second item
    GroceryItem loadedItem2 = loadedList1.getItems().get(1);
    assertEquals("Bread", loadedItem2.getName());
    assertEquals("1", loadedItem2.getQuantity());
    assertEquals(true, loadedItem2.isChecked());

    // Verify second list
    GroceryList loadedList2 = loaded.getLists().get(1);
    assertEquals("Weekly List", loadedList2.getName());
    assertEquals(1, loadedList2.getItemCount());
  }

  @Test
  void testSaveAndLoadWithGroups() throws IOException {
    // Create groups with lists
    GroceryList list1 = new GroceryList("Shopping List");
    GroceryList list2 = new GroceryList("Weekly List");

    Group group1 = new Group("Work");
    group1.addList(list1);

    Group group2 = new Group("Home");
    group2.addList(list2);

    AppState original = new AppState(Arrays.asList(), Arrays.asList(group1, group2));

    dataStore.save(original);
    AppState loaded = dataStore.load();

    assertNotNull(loaded);
    assertEquals(0, loaded.getLists().size());
    assertEquals(2, loaded.getGroups().size());

    // Verify first group
    Group loadedGroup1 = loaded.getGroups().get(0);
    assertEquals("Work", loadedGroup1.getName());
    assertEquals(1, loadedGroup1.getListCount());
    assertEquals("Shopping List", loadedGroup1.getLists().get(0).getName());

    // Verify second group
    Group loadedGroup2 = loaded.getGroups().get(1);
    assertEquals("Home", loadedGroup2.getName());
    assertEquals(1, loadedGroup2.getListCount());
    assertEquals("Weekly List", loadedGroup2.getLists().get(0).getName());
  }

  @Test
  void testLoadWithCorruptedJsonThrowsException() throws IOException {
    // Write invalid JSON to file
    Files.writeString(testFile.toPath(), "{ invalid json }");

    assertThrows(IOException.class, () -> dataStore.load());
  }
}
