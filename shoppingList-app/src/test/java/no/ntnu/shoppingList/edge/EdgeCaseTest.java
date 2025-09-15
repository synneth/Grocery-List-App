package no.ntnu.shoppingList.edge;

import no.ntnu.shoppingList.model.Item;
import no.ntnu.shoppingList.model.ShoppingList;
import no.ntnu.shoppingList.persistence.JsonShoppingListPersistence;
import no.ntnu.shoppingList.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Edge case and boundary testing for the shopping list application.
 * Tests extreme values, boundary conditions, and unusual inputs.
 */
public class EdgeCaseTest {

    @TempDir
    Path tempDir;

    private JsonShoppingListPersistence persistence;

    @BeforeEach
    public void setUp() {
        persistence = new JsonShoppingListPersistence(tempDir.toString());
    }

    @Test
    public void testItemNameBoundaries() {
        // Test minimum valid name (1 character)
        assertDoesNotThrow(() -> {
            Item item = new Item("A", 1, 10.0, "");
            assertEquals("A", item.getName());
        });

        // Test maximum valid name (30 characters)
        String maxName = "A".repeat(30);
        assertDoesNotThrow(() -> {
            Item item = new Item(maxName, 1, 10.0, "");
            assertEquals(maxName, item.getName());
        });

        // Test name exactly over limit (31 characters)
        String overLimitName = "A".repeat(31);
        assertThrows(IllegalArgumentException.class, () -> {
            new Item(overLimitName, 1, 10.0, "");
        });

        // Test empty name
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("", 1, 10.0, "");
        });

        // Test null name
        assertThrows(IllegalArgumentException.class, () -> {
            new Item(null, 1, 10.0, "");
        });

        // Test whitespace-only name
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("   ", 1, 10.0, "");
        });
    }

    @Test
    public void testItemQuantityBoundaries() {
        // Test minimum valid quantity (0)
        assertDoesNotThrow(() -> {
            Item item = new Item("Test", 0, 10.0, "");
            assertEquals(0, item.getQuantity());
        });

        // Test large valid quantity
        assertDoesNotThrow(() -> {
            Item item = new Item("Test", 999999, 10.0, "");
            assertEquals(999999, item.getQuantity());
        });

        // Test negative quantity
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("Test", -1, 10.0, "");
        });

        // Test very large quantity (Integer.MAX_VALUE)
        assertDoesNotThrow(() -> {
            Item item = new Item("Test", Integer.MAX_VALUE, 10.0, "");
            assertEquals(Integer.MAX_VALUE, item.getQuantity());
        });
    }

    @Test
    public void testItemPriceBoundaries() {
        // Test minimum valid price (0.0)
        assertDoesNotThrow(() -> {
            Item item = new Item("Test", 1, 0.0, "");
            assertEquals(0.0, item.getPrice(), 0.001);
        });

        // Test unspecified price (-1.0)
        assertDoesNotThrow(() -> {
            Item item = new Item("Test", 1, -1.0, "");
            assertEquals(-1.0, item.getPrice(), 0.001);
        });

        // Test very large price
        assertDoesNotThrow(() -> {
            Item item = new Item("Test", 1, 999999.99, "");
            assertEquals(999999.99, item.getPrice(), 0.001);
        });

        // Test price below minimum allowed (-2.0)
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("Test", 1, -2.0, "");
        });

        // Test very precise price
        assertDoesNotThrow(() -> {
            Item item = new Item("Test", 1, 1.123456789, "");
            assertEquals(1.123456789, item.getPrice(), 0.000000001);
        });

        // Test Double.MAX_VALUE price
        assertDoesNotThrow(() -> {
            Item item = new Item("Test", 1, Double.MAX_VALUE, "");
            assertEquals(Double.MAX_VALUE, item.getPrice(), 0.001);
        });
    }

    @Test
    public void testItemNotesEdgeCases() {
        // Test null notes (should be converted to empty string)
        assertDoesNotThrow(() -> {
            Item item = new Item("Test", 1, 10.0, null);
            assertEquals("", item.getNotes());
        });

        // Test very long notes
        String longNotes = "A".repeat(10000);
        assertDoesNotThrow(() -> {
            Item item = new Item("Test", 1, 10.0, longNotes);
            assertEquals(longNotes, item.getNotes());
        });

        // Test notes with special characters
        String specialNotes = "Special chars: åæø 中文 🛒 \"quotes\" 'apostrophes' \n\t\r";
        assertDoesNotThrow(() -> {
            Item item = new Item("Test", 1, 10.0, specialNotes);
            assertEquals(specialNotes, item.getNotes());
        });

        // Test empty notes
        assertDoesNotThrow(() -> {
            Item item = new Item("Test", 1, 10.0, "");
            assertEquals("", item.getNotes());
        });
    }

    @Test
    public void testShoppingListTitleBoundaries() {
        // Test minimum valid title (1 character)
        assertDoesNotThrow(() -> {
            ShoppingList list = new ShoppingList("A");
            assertEquals("A", list.getTitle());
        });

        // Test very long title
        String longTitle = "A".repeat(1000);
        assertDoesNotThrow(() -> {
            ShoppingList list = new ShoppingList(longTitle);
            assertEquals(longTitle, list.getTitle());
        });

        // Test title with special characters
        String specialTitle = "Special: åæø 中文 🛒 \"List\" (2024)";
        assertDoesNotThrow(() -> {
            ShoppingList list = new ShoppingList(specialTitle);
            assertEquals(specialTitle, list.getTitle());
        });

        // Test empty title
        assertThrows(IllegalArgumentException.class, () -> {
            new ShoppingList("");
        });

        // Test null title
        assertThrows(IllegalArgumentException.class, () -> {
            new ShoppingList(null);
        });

        // Test whitespace-only title
        assertThrows(IllegalArgumentException.class, () -> {
            new ShoppingList("   ");
        });
    }

    @Test
    public void testCalculationsWithExtremeValues() {
        ShoppingList list = new ShoppingList("Extreme Values Test");

        // Test calculation with zero quantity
        Item zeroQuantity = new Item("Zero Qty", 0, 100.0, "");
        list.addItem(zeroQuantity);
        assertEquals(0.0, zeroQuantity.getTotalPrice(), 0.001);

        // Test calculation with zero price
        Item zeroPrice = new Item("Zero Price", 10, 0.0, "");
        list.addItem(zeroPrice);
        assertEquals(0.0, zeroPrice.getTotalPrice(), 0.001);

        // Test calculation with unspecified price
        Item noPrice = new Item("No Price", 5, -1.0, "");
        list.addItem(noPrice);
        assertEquals(0.0, noPrice.getTotalPrice(), 0.001);

        // Test calculation with very large values
        Item largeValues = new Item("Large", 1000000, 999.99, "");
        list.addItem(largeValues);
        assertEquals(999990000.0, largeValues.getTotalPrice(), 0.001);

        // Test total list price calculation
        assertEquals(999990000.0, list.getTotalPrice(), 0.001);

        // Test with maximum integer quantity and large price
        Item maxQuantity = new Item("Max Qty", Integer.MAX_VALUE, 1.0, "");
        ShoppingList maxList = new ShoppingList("Max Test");
        maxList.addItem(maxQuantity);
        assertEquals(Integer.MAX_VALUE, maxQuantity.getTotalPrice(), 0.001);
    }

    @Test
    public void testMassiveShoppingList() {
        ShoppingList massiveList = new ShoppingList("Massive List");

        // Add a very large number of items
        for (int i = 0; i < 10000; i++) {
            Item item = new Item("Item" + i, 1, 1.0, "Item " + i);
            massiveList.addItem(item);
        }

        assertEquals(10000, massiveList.getItemCount());
        assertEquals(10000.0, massiveList.getTotalPrice(), 0.001);

        // Test performance of operations on large list
        long startTime = System.currentTimeMillis();

        // Remove first 1000 items
        for (int i = 0; i < 1000; i++) {
            Item firstItem = massiveList.getItems().get(0);
            massiveList.removeItem(firstItem);
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        assertEquals(9000, massiveList.getItemCount());
        assertEquals(9000.0, massiveList.getTotalPrice(), 0.001);

        // Performance should be reasonable (less than 5 seconds for this operation)
        assertTrue(duration < 5000, "Operation took too long: " + duration + "ms");
    }

    @Test
    public void testPersistenceWithSpecialCharacters() throws PersistenceException {
        ShoppingList specialList = new ShoppingList("Special Characters: åæø 中文 🛒 \"List\"");

        // Add items with various special characters
        specialList.addItem(new Item("åæø", 1, 10.0, "Norwegian characters"));
        specialList.addItem(new Item("中文", 1, 20.0, "Chinese characters"));
        specialList.addItem(new Item("🛒🍎🥖", 1, 30.0, "Emoji characters"));
        specialList.addItem(new Item("\"Quotes\"", 1, 40.0, "Quotes in name"));
        specialList.addItem(new Item("Line\nBreak", 1, 50.0, "Contains newline"));
        specialList.addItem(new Item("Tab\tChar", 1, 60.0, "Contains tab"));

        // Save and load
        persistence.save(specialList);
        ShoppingList loadedList = persistence.load("Special Characters: åæø 中文 🛒 \"List\"");

        // Verify all special characters are preserved
        assertEquals(specialList.getTitle(), loadedList.getTitle());
        assertEquals(6, loadedList.getItemCount());

        // Verify each special item
        assertEquals("åæø", loadedList.getItems().get(0).getName());
        assertEquals("中文", loadedList.getItems().get(1).getName());
        assertEquals("🛒🍎🥖", loadedList.getItems().get(2).getName());
        assertEquals("\"Quotes\"", loadedList.getItems().get(3).getName());
        assertEquals("Line\nBreak", loadedList.getItems().get(4).getName());
        assertEquals("Tab\tChar", loadedList.getItems().get(5).getName());
    }

    @Test
    public void testConcurrentModificationScenarios() {
        ShoppingList list = new ShoppingList("Concurrent Test");

        // Add items
        for (int i = 0; i < 100; i++) {
            list.addItem(new Item("Item" + i, 1, 1.0, ""));
        }

        // Test that unmodifiable list protects against external modification
        // Get the unmodifiable list
        var items = list.getItems();

        // Try to modify the unmodifiable list (should throw exception)
        assertThrows(UnsupportedOperationException.class, () -> {
            items.add(new Item("Hacker Item", 1, 1.0, ""));
        });

        // The original list should be unchanged
        assertEquals(100, list.getItemCount());

        // Test that modifying the original list doesn't affect the returned unmodifiable view
        // during normal iteration
        int count = 0;
        for (Item item : list.getItems()) {
            count++;
            // This is safe because we get a new unmodifiable view each time
        }

        assertEquals(100, count);
    }

    @Test
    public void testMemoryIntensiveOperations() {
        ShoppingList list = new ShoppingList("Memory Test");

        // Create items with large amounts of text data
        StringBuilder largeNotes = new StringBuilder();
        for (int i = 0; i < 10000; i++) {
            largeNotes.append("This is a very long note that contains a lot of text to test memory usage. ");
        }
        String hugeNotes = largeNotes.toString();

        // Add items with large notes
        for (int i = 0; i < 100; i++) {
            Item item = new Item("Item" + i, 1, 1.0, hugeNotes);
            list.addItem(item);
        }

        // Verify operations still work with large data
        assertEquals(100, list.getItemCount());
        assertEquals(100.0, list.getTotalPrice(), 0.001);

        // Test that we can still access the large notes
        assertEquals(hugeNotes, list.getItems().get(0).getNotes());
    }

    @Test
    public void testFloatingPointPrecision() {
        ShoppingList list = new ShoppingList("Precision Test");

        // Test floating point precision edge cases
        Item precise1 = new Item("Test1", 3, 0.1, "");
        Item precise2 = new Item("Test2", 7, 0.01, "");
        Item precise3 = new Item("Test3", 1, 0.001, "");

        list.addItem(precise1); // 3 * 0.1 = 0.3
        list.addItem(precise2); // 7 * 0.01 = 0.07
        list.addItem(precise3); // 1 * 0.001 = 0.001

        // Expected total: 0.3 + 0.07 + 0.001 = 0.371
        assertEquals(0.371, list.getTotalPrice(), 0.0001);

        // Test with values that might cause floating point issues
        Item fpIssue = new Item("FP Issue", 3, 1.0/3.0, ""); // 3 * (1/3) should equal 1.0
        list.addItem(fpIssue);

        // The total should handle floating point precision gracefully
        double expectedTotal = 0.371 + 1.0;
        assertEquals(expectedTotal, list.getTotalPrice(), 0.0001);
    }

    @Test
    public void testErrorRecoveryPersistence() throws PersistenceException {
        // Test recovery from various persistence error scenarios
        ShoppingList testList = new ShoppingList("Error Recovery Test");
        testList.addItem(new Item("Test Item", 1, 10.0, ""));

        // Test loading from non-existent file (using valid persistence instance)
        assertThrows(PersistenceException.class, () -> {
            persistence.load("Definitely-Non-Existent-List-12345");
        });

        // Test with null title loading
        assertThrows(PersistenceException.class, () -> {
            persistence.load(null);
        });

        // Test with empty title loading
        assertThrows(PersistenceException.class, () -> {
            persistence.load("");
        });

        // Test that invalid operations don't affect valid operations
        persistence.save(testList);
        ShoppingList recovered = persistence.load("Error Recovery Test");
        assertEquals("Error Recovery Test", recovered.getTitle());
        assertEquals(1, recovered.getItemCount());

        // Test deleting non-existent list
        assertThrows(PersistenceException.class, () -> {
            persistence.delete("Another-Non-Existent-List-67890");
        });

        // Verify the valid list is still there after error operations
        assertTrue(persistence.exists("Error Recovery Test"));
    }
}