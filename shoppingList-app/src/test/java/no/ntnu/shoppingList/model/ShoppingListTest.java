package no.ntnu.shoppingList.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

public class ShoppingListTest {

    private ShoppingList shoppingList;

    @BeforeEach
    public void setUp() {
        shoppingList = new ShoppingList("Test List");
    }

    @Test
    public void testCreateShoppingList() {
        assertEquals("Test List", shoppingList.getTitle());
        assertTrue(shoppingList.getItems().isEmpty());
        assertEquals(0, shoppingList.getItemCount());
        assertTrue(shoppingList.isEmpty());
    }

    @Test
    public void testDefaultConstructor() {
        ShoppingList defaultList = new ShoppingList();
        assertEquals("Default List", defaultList.getTitle());
        assertTrue(defaultList.isEmpty());
    }

    @Test
    public void testTitleValidation() {
        // Test null title
        assertThrows(IllegalArgumentException.class, () -> {
            new ShoppingList(null);
        });

        // Test empty title
        assertThrows(IllegalArgumentException.class, () -> {
            new ShoppingList("");
        });

        // Test whitespace-only title
        assertThrows(IllegalArgumentException.class, () -> {
            new ShoppingList("   ");
        });

        // Test valid title with whitespace trimming
        ShoppingList trimmedList = new ShoppingList("  Valid Title  ");
        assertEquals("Valid Title", trimmedList.getTitle());
    }

    @ParameterizedTest
    @ValueSource(strings = {"A", "Valid Title", "My Grocery List 2024"})
    public void testValidTitles(String validTitle) {
        assertDoesNotThrow(() -> {
            new ShoppingList(validTitle);
        });
    }

    @Test
    public void testAddItem() {
        Item item = new Item("Milk", 2, 15.50, "Organic");
        shoppingList.addItem(item);

        assertEquals(1, shoppingList.getItems().size());
        assertEquals(1, shoppingList.getItemCount());
        assertTrue(shoppingList.getItems().contains(item));
        assertTrue(shoppingList.contains(item));
        assertFalse(shoppingList.isEmpty());
    }

    @Test
    public void testAddNullItem() {
        assertThrows(IllegalArgumentException.class, () -> {
            shoppingList.addItem(null);
        });
    }

    @Test
    public void testRemoveItem() {
        Item item = new Item("Bread", 1);
        shoppingList.addItem(item);
        shoppingList.removeItem(item);

        assertTrue(shoppingList.getItems().isEmpty());
        assertEquals(0, shoppingList.getItemCount());
        assertFalse(shoppingList.contains(item));
        assertTrue(shoppingList.isEmpty());
    }

    @Test
    public void testRemoveNullItem() {
        // Should not throw exception, just ignore
        assertDoesNotThrow(() -> {
            shoppingList.removeItem(null);
        });
    }

    @Test
    public void testRemoveNonExistentItem() {
        Item item1 = new Item("Milk", 2);
        Item item2 = new Item("Bread", 1);

        shoppingList.addItem(item1);
        shoppingList.removeItem(item2); // Remove item that doesn't exist

        assertEquals(1, shoppingList.getItemCount());
        assertTrue(shoppingList.contains(item1));
    }

    @Test
    public void testChangeTitle() {
        shoppingList.changeTitle("New Title");
        assertEquals("New Title", shoppingList.getTitle());

        // Test title validation in changeTitle
        assertThrows(IllegalArgumentException.class, () -> {
            shoppingList.changeTitle("");
        });

        assertThrows(IllegalArgumentException.class, () -> {
            shoppingList.changeTitle(null);
        });

        // Test whitespace trimming
        shoppingList.changeTitle("  Trimmed Title  ");
        assertEquals("Trimmed Title", shoppingList.getTitle());
    }

    @Test
    public void testGetItemsUnmodifiable() {
        Item item = new Item("Milk", 2);
        shoppingList.addItem(item);

        // Get the list and try to modify it
        assertThrows(UnsupportedOperationException.class, () -> {
            shoppingList.getItems().add(new Item("Bread", 1));
        });

        assertThrows(UnsupportedOperationException.class, () -> {
            shoppingList.getItems().remove(item);
        });

        assertThrows(UnsupportedOperationException.class, () -> {
            shoppingList.getItems().clear();
        });
    }

    @Test
    public void testClearList() {
        shoppingList.addItem(new Item("Milk", 2));
        shoppingList.addItem(new Item("Bread", 1));

        assertEquals(2, shoppingList.getItemCount());

        shoppingList.clear();

        assertTrue(shoppingList.isEmpty());
        assertEquals(0, shoppingList.getItemCount());
    }

    @Test
    public void testTotalPriceCalculation() {
        Item item1 = new Item("Milk", 2, 15.50, "");      // 2 * 15.50 = 31.00
        Item item2 = new Item("Bread", 1, 25.00, "");     // 1 * 25.00 = 25.00
        Item item3 = new Item("Free Sample", 3, 0.0, ""); // 3 * 0.00 = 0.00
        Item item4 = new Item("No Price", 2, -1.0, "");   // No price = 0.00

        shoppingList.addItem(item1);
        shoppingList.addItem(item2);
        shoppingList.addItem(item3);
        shoppingList.addItem(item4);

        assertEquals(56.00, shoppingList.getTotalPrice(), 0.001);
    }

    @Test
    public void testTotalItemCount() {
        Item item1 = new Item("Milk", 2);
        Item item2 = new Item("Bread", 3);
        Item item3 = new Item("Eggs", 0); // Zero quantity

        shoppingList.addItem(item1);
        shoppingList.addItem(item2);
        shoppingList.addItem(item3);

        assertEquals(5, shoppingList.getTotalItemCount()); // 2 + 3 + 0 = 5
        assertEquals(3, shoppingList.getItemCount()); // 3 different items
    }

    @Test
    public void testTickedItemCount() {
        Item item1 = new Item("Milk", 2);
        Item item2 = new Item("Bread", 1);
        Item item3 = new Item("Eggs", 1);

        item1.setTicked(true);
        item3.setTicked(true);

        shoppingList.addItem(item1);
        shoppingList.addItem(item2);
        shoppingList.addItem(item3);

        assertEquals(2, shoppingList.getTickedItemCount());
    }

    @Test
    public void testToString() {
        // Test empty list
        String emptyResult = shoppingList.toString();
        assertTrue(emptyResult.contains("Test List"));
        assertTrue(emptyResult.contains("0 items"));

        // Test list with items
        Item item1 = new Item("Milk", 2, 15.50, "");
        Item item2 = new Item("Bread", 1, 25.00, "");
        item1.setTicked(true);

        shoppingList.addItem(item1);
        shoppingList.addItem(item2);

        String result = shoppingList.toString();
        assertTrue(result.contains("Test List"));
        assertTrue(result.contains("2 items"));
        assertTrue(result.contains("56.00 kr")); // Total price
        assertTrue(result.contains("1 completed")); // Ticked items
    }

    @Test
    public void testEquals() {
        ShoppingList list1 = new ShoppingList("Test List");
        ShoppingList list2 = new ShoppingList("Test List");
        ShoppingList list3 = new ShoppingList("Different List");

        Item item = new Item("Milk", 2);
        list1.addItem(item);
        list2.addItem(item);

        // Test equality
        assertEquals(list1, list2);
        assertNotEquals(list1, list3);

        // Test with different items
        list3.changeTitle("Test List");
        list3.addItem(new Item("Bread", 1));
        assertNotEquals(list1, list3);

        // Test with null
        assertNotEquals(list1, null);

        // Test with different class
        assertNotEquals(list1, "string");

        // Test self-equality
        assertEquals(list1, list1);
    }

    @Test
    public void testHashCode() {
        ShoppingList list1 = new ShoppingList("Test List");
        ShoppingList list2 = new ShoppingList("Test List");

        Item item = new Item("Milk", 2);
        list1.addItem(item);
        list2.addItem(item);

        // Equal objects should have equal hash codes
        assertEquals(list1.hashCode(), list2.hashCode());

        // Test hash code consistency
        int hashCode1 = list1.hashCode();
        int hashCode2 = list1.hashCode();
        assertEquals(hashCode1, hashCode2);
    }

    @Test
    public void testBackwardCompatibility() {
        // Test that existing controller code still works
        shoppingList.addItem(new Item("Old Item", 3)); // Old constructor
        assertEquals(1, shoppingList.getItemCount());

        // getItems() still returns a list (though now unmodifiable)
        assertNotNull(shoppingList.getItems());
        assertEquals(1, shoppingList.getItems().size());
    }
}