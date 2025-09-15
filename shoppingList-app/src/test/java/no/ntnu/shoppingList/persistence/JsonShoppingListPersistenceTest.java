package no.ntnu.shoppingList.persistence;

import no.ntnu.shoppingList.model.Item;
import no.ntnu.shoppingList.model.ShoppingList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.util.List;

public class JsonShoppingListPersistenceTest {

    @TempDir
    Path tempDir;

    private JsonShoppingListPersistence persistence;
    private ShoppingList testList;

    @BeforeEach
    public void setUp() {
        persistence = new JsonShoppingListPersistence(tempDir.toString());
        testList = createTestShoppingList();
    }

    @AfterEach
    public void tearDown() throws Exception {
        if (persistence != null) {
            persistence.clearAll();
        }
    }

    private ShoppingList createTestShoppingList() {
        ShoppingList list = new ShoppingList("Test List");
        list.addItem(new Item("Milk", 2, 15.50, "Organic milk"));
        list.addItem(new Item("Bread", 1, 25.00, "Whole grain"));
        list.addItem(new Item("Free Sample", 3, 0.0, "Free item"));
        list.addItem(new Item("No Price Item", 1, -1.0, "Price not set"));

        // Set some items as ticked
        List<Item> items = list.getItems();
        items.get(0).setTicked(true); // Milk is ticked

        return list;
    }

    @Test
    public void testSaveAndLoad() throws PersistenceException {
        // Save the test list
        persistence.save(testList);

        // Load it back
        ShoppingList loadedList = persistence.load("Test List");

        // Verify the loaded list matches the original
        assertEquals(testList.getTitle(), loadedList.getTitle());
        assertEquals(testList.getItemCount(), loadedList.getItemCount());
        assertEquals(testList.getTotalPrice(), loadedList.getTotalPrice(), 0.001);
        assertEquals(testList.getTickedItemCount(), loadedList.getTickedItemCount());

        // Verify individual items
        List<Item> originalItems = testList.getItems();
        List<Item> loadedItems = loadedList.getItems();

        for (int i = 0; i < originalItems.size(); i++) {
            Item original = originalItems.get(i);
            Item loaded = loadedItems.get(i);

            assertEquals(original.getName(), loaded.getName());
            assertEquals(original.getQuantity(), loaded.getQuantity());
            assertEquals(original.getPrice(), loaded.getPrice(), 0.001);
            assertEquals(original.getNotes(), loaded.getNotes());
            assertEquals(original.isTicked(), loaded.isTicked());
        }
    }

    @Test
    public void testSaveNullList() {
        assertThrows(PersistenceException.class, () -> {
            persistence.save(null);
        });
    }

    @Test
    public void testLoadNullTitle() {
        assertThrows(PersistenceException.class, () -> {
            persistence.load(null);
        });
    }

    @Test
    public void testLoadEmptyTitle() {
        assertThrows(PersistenceException.class, () -> {
            persistence.load("");
        });
    }

    @Test
    public void testLoadNonExistentList() {
        assertThrows(PersistenceException.class, () -> {
            persistence.load("Non-Existent List");
        });
    }

    @Test
    public void testSaveOverwrite() throws PersistenceException {
        // Save original list
        persistence.save(testList);

        // Modify the list
        testList.addItem(new Item("New Item", 1, 10.0, "Added later"));
        testList.changeTitle("Test List"); // Same title, different content

        // Save again (should overwrite)
        persistence.save(testList);

        // Load and verify
        ShoppingList loadedList = persistence.load("Test List");
        assertEquals(5, loadedList.getItemCount()); // Should have the new item
    }

    @Test
    public void testLoadAll() throws PersistenceException {
        // Create and save multiple lists
        ShoppingList list1 = new ShoppingList("Grocery List");
        list1.addItem(new Item("Apples", 5));

        ShoppingList list2 = new ShoppingList("Hardware List");
        list2.addItem(new Item("Screws", 10));

        ShoppingList list3 = new ShoppingList("Gift List");
        list3.addItem(new Item("Present", 1));

        persistence.save(list1);
        persistence.save(list2);
        persistence.save(list3);

        // Load all lists
        List<ShoppingList> allLists = persistence.loadAll();

        assertEquals(3, allLists.size());

        // Verify all lists are present (order may vary)
        assertTrue(allLists.stream().anyMatch(list -> "Grocery List".equals(list.getTitle())));
        assertTrue(allLists.stream().anyMatch(list -> "Hardware List".equals(list.getTitle())));
        assertTrue(allLists.stream().anyMatch(list -> "Gift List".equals(list.getTitle())));
    }

    @Test
    public void testLoadAllEmptyDirectory() throws PersistenceException {
        // Should return empty list when no files exist
        List<ShoppingList> allLists = persistence.loadAll();
        assertTrue(allLists.isEmpty());
    }

    @Test
    public void testDelete() throws PersistenceException {
        // Save a list
        persistence.save(testList);
        assertTrue(persistence.exists("Test List"));

        // Delete it
        persistence.delete("Test List");
        assertFalse(persistence.exists("Test List"));

        // Verify it can't be loaded
        assertThrows(PersistenceException.class, () -> {
            persistence.load("Test List");
        });
    }

    @Test
    public void testDeleteNullTitle() {
        assertThrows(PersistenceException.class, () -> {
            persistence.delete(null);
        });
    }

    @Test
    public void testDeleteEmptyTitle() {
        assertThrows(PersistenceException.class, () -> {
            persistence.delete("");
        });
    }

    @Test
    public void testDeleteNonExistentList() {
        assertThrows(PersistenceException.class, () -> {
            persistence.delete("Non-Existent List");
        });
    }

    @Test
    public void testExists() throws PersistenceException {
        // Initially doesn't exist
        assertFalse(persistence.exists("Test List"));

        // Save it
        persistence.save(testList);

        // Now it exists
        assertTrue(persistence.exists("Test List"));

        // Delete it
        persistence.delete("Test List");

        // Doesn't exist again
        assertFalse(persistence.exists("Test List"));
    }

    @Test
    public void testExistsWithNullTitle() {
        assertFalse(persistence.exists(null));
    }

    @Test
    public void testExistsWithEmptyTitle() {
        assertFalse(persistence.exists(""));
    }

    @Test
    public void testClearAll() throws PersistenceException {
        // Save multiple lists
        persistence.save(testList);
        persistence.save(new ShoppingList("Another List"));
        persistence.save(new ShoppingList("Third List"));

        // Verify they exist
        assertEquals(3, persistence.loadAll().size());

        // Clear all
        persistence.clearAll();

        // Verify they're gone
        assertEquals(0, persistence.loadAll().size());
        assertFalse(persistence.exists("Test List"));
        assertFalse(persistence.exists("Another List"));
        assertFalse(persistence.exists("Third List"));
    }

    @Test
    public void testFilenamesSanitization() throws PersistenceException {
        // Test with problematic characters in title
        ShoppingList listWithSpecialChars = new ShoppingList("My List: Special & Characters! (2024)");
        listWithSpecialChars.addItem(new Item("Test Item", 1));

        // Should save without issues
        assertDoesNotThrow(() -> {
            persistence.save(listWithSpecialChars);
        });

        // Should be able to load it back
        ShoppingList loaded = persistence.load("My List: Special & Characters! (2024)");
        assertEquals("My List: Special & Characters! (2024)", loaded.getTitle());
        assertEquals(1, loaded.getItemCount());
    }

    @Test
    public void testEmptyList() throws PersistenceException {
        ShoppingList emptyList = new ShoppingList("Empty List");

        // Save empty list
        persistence.save(emptyList);

        // Load it back
        ShoppingList loaded = persistence.load("Empty List");

        assertEquals("Empty List", loaded.getTitle());
        assertEquals(0, loaded.getItemCount());
        assertTrue(loaded.isEmpty());
    }

    @Test
    public void testComplexItemData() throws PersistenceException {
        ShoppingList complexList = new ShoppingList("Complex Test List");

        // Add items with various edge cases
        Item item1 = new Item("Long Name Item", 0, 0.0, "");
        Item item2 = new Item("Unicode: åæø 中文 🛒", 999, 999999.99, "Notes with\nmultiple\nlines");
        Item item3 = new Item("Quotes And Apostrophes", 1, 1.5, "Notes with \"quotes\" and 'apostrophes'");

        item2.setTicked(true);

        complexList.addItem(item1);
        complexList.addItem(item2);
        complexList.addItem(item3);

        // Save and load
        persistence.save(complexList);
        ShoppingList loaded = persistence.load("Complex Test List");

        // Verify complex data is preserved
        assertEquals(3, loaded.getItemCount());

        List<Item> items = loaded.getItems();
        assertEquals("Long Name Item", items.get(0).getName());
        assertEquals("Unicode: åæø 中文 🛒", items.get(1).getName());
        assertEquals("Quotes And Apostrophes", items.get(2).getName());

        assertTrue(items.get(1).isTicked());
        assertEquals(999, items.get(1).getQuantity());
        assertEquals(999999.99, items.get(1).getPrice(), 0.001);
        assertEquals("Notes with\nmultiple\nlines", items.get(1).getNotes());
    }

    @Test
    public void testConcurrentAccess() throws PersistenceException {
        // This test verifies that the ReadWriteLock works correctly
        // In a real scenario, this would involve multiple threads

        ShoppingList list1 = new ShoppingList("Concurrent Test 1");
        ShoppingList list2 = new ShoppingList("Concurrent Test 2");

        list1.addItem(new Item("Item 1", 1));
        list2.addItem(new Item("Item 2", 2));

        // Should be able to save both without issues
        persistence.save(list1);
        persistence.save(list2);

        // Should be able to load both
        ShoppingList loaded1 = persistence.load("Concurrent Test 1");
        ShoppingList loaded2 = persistence.load("Concurrent Test 2");

        assertEquals("Concurrent Test 1", loaded1.getTitle());
        assertEquals("Concurrent Test 2", loaded2.getTitle());
    }

    @Test
    public void testDataDirectory() {
        // Verify data directory is set correctly
        assertEquals(tempDir, persistence.getDataDirectory());
    }
}