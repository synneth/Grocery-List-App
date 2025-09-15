package no.ntnu.shoppingList.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

public class ItemTest {

    private Item item;

    @BeforeEach
    public void setUp() {
        item = new Item("Milk", 2, 15.50, "Organic milk");
    }

    @Test
    public void testCreateItemWithAllFields() {
        assertEquals("Milk", item.getName());
        assertEquals(2, item.getQuantity());
        assertEquals(15.50, item.getPrice(), 0.001);
        assertEquals("Organic milk", item.getNotes());
        assertFalse(item.isTicked());
    }

    @Test
    public void testCreateItemWithMinimalFields() {
        Item simpleItem = new Item("Bread", 1);
        assertEquals("Bread", simpleItem.getName());
        assertEquals(1, simpleItem.getQuantity());
        assertEquals(-1.0, simpleItem.getPrice(), 0.001); // Unspecified price
        assertEquals("", simpleItem.getNotes());
        assertFalse(simpleItem.isTicked());
    }

    @Test
    public void testDefaultConstructor() {
        Item defaultItem = new Item();
        assertEquals("Default Item", defaultItem.getName());
        assertEquals(0, defaultItem.getQuantity());
        assertEquals(-1.0, defaultItem.getPrice(), 0.001);
        assertEquals("", defaultItem.getNotes());
        assertFalse(defaultItem.isTicked());
    }

    @Test
    public void testNameValidation() {
        // Test null name
        assertThrows(IllegalArgumentException.class, () -> {
            new Item(null, 1, 10.0, "note");
        });

        // Test empty name
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("", 1, 10.0, "note");
        });

        // Test whitespace-only name
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("   ", 1, 10.0, "note");
        });

        // Test name too long
        String longName = "a".repeat(31);
        assertThrows(IllegalArgumentException.class, () -> {
            new Item(longName, 1, 10.0, "note");
        });

        // Test valid name with whitespace trimming
        Item trimmedItem = new Item("  Valid Name  ", 1, 10.0, "note");
        assertEquals("Valid Name", trimmedItem.getName());
    }

    @ParameterizedTest
    @ValueSource(strings = {"A", "Valid Name", "Item with 30 characters!!!!"})
    public void testValidNames(String validName) {
        assertDoesNotThrow(() -> {
            new Item(validName, 1, 10.0, "note");
        });
    }

    @Test
    public void testQuantityValidation() {
        // Test negative quantity
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("Test", -1, 10.0, "note");
        });

        // Test valid quantities
        assertDoesNotThrow(() -> new Item("Test", 0, 10.0, "note"));
        assertDoesNotThrow(() -> new Item("Test", 1, 10.0, "note"));
        assertDoesNotThrow(() -> new Item("Test", 100, 10.0, "note"));
    }

    @Test
    public void testPriceValidation() {
        // Test invalid price (less than -1.0)
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("Test", 1, -2.0, "note");
        });

        // Test valid prices
        assertDoesNotThrow(() -> new Item("Test", 1, -1.0, "note")); // Unspecified
        assertDoesNotThrow(() -> new Item("Test", 1, 0.0, "note"));  // Free
        assertDoesNotThrow(() -> new Item("Test", 1, 10.5, "note")); // Normal price
    }

    @Test
    public void testNotesHandling() {
        // Test null notes
        Item itemWithNullNotes = new Item("Test", 1, 10.0, null);
        assertEquals("", itemWithNullNotes.getNotes());

        // Test empty notes
        Item itemWithEmptyNotes = new Item("Test", 1, 10.0, "");
        assertEquals("", itemWithEmptyNotes.getNotes());

        // Test normal notes
        Item itemWithNotes = new Item("Test", 1, 10.0, "Some notes");
        assertEquals("Some notes", itemWithNotes.getNotes());
    }

    @Test
    public void testSetters() {
        // Test name setter
        item.setName("New Name");
        assertEquals("New Name", item.getName());

        // Test quantity setter
        item.setQuantity(5);
        assertEquals(5, item.getQuantity());

        // Test price setter
        item.setPrice(20.75);
        assertEquals(20.75, item.getPrice(), 0.001);

        // Test notes setter
        item.setNotes("New notes");
        assertEquals("New notes", item.getNotes());

        // Test ticked setter
        item.setTicked(true);
        assertTrue(item.isTicked());
    }

    @Test
    public void testSetterValidation() {
        // Test invalid name via setter
        assertThrows(IllegalArgumentException.class, () -> {
            item.setName("");
        });

        // Test invalid quantity via setter
        assertThrows(IllegalArgumentException.class, () -> {
            item.setQuantity(-1);
        });

        // Test invalid price via setter
        assertThrows(IllegalArgumentException.class, () -> {
            item.setPrice(-2.0);
        });

        // Test null notes handling via setter
        item.setNotes(null);
        assertEquals("", item.getNotes());
    }

    @Test
    public void testTotalPriceCalculation() {
        // Test normal calculation
        Item normalItem = new Item("Test", 3, 10.0, "");
        assertEquals(30.0, normalItem.getTotalPrice(), 0.001);

        // Test unspecified price
        Item unspecifiedPriceItem = new Item("Test", 3, -1.0, "");
        assertEquals(0.0, unspecifiedPriceItem.getTotalPrice(), 0.001);

        // Test zero quantity
        Item zeroQuantityItem = new Item("Test", 0, 10.0, "");
        assertEquals(0.0, zeroQuantityItem.getTotalPrice(), 0.001);

        // Test free item
        Item freeItem = new Item("Test", 2, 0.0, "");
        assertEquals(0.0, freeItem.getTotalPrice(), 0.001);
    }

    @Test
    public void testToString() {
        // Test item with all fields
        Item fullItem = new Item("Milk", 2, 15.50, "Organic");
        String result = fullItem.toString();
        assertTrue(result.contains("Milk"));
        assertTrue(result.contains("(2)"));
        assertTrue(result.contains("15.50 kr"));
        assertTrue(result.contains("total: 31.00 kr"));

        // Test ticked item
        fullItem.setTicked(true);
        assertTrue(fullItem.toString().contains("✓"));

        // Test item with unspecified price
        Item noPriceItem = new Item("Bread", 1, -1.0, "");
        String noPriceResult = noPriceItem.toString();
        assertTrue(noPriceResult.contains("Bread"));
        assertFalse(noPriceResult.contains("kr"));

        // Test item with zero quantity
        Item zeroQtyItem = new Item("Test", 0, 10.0, "");
        String zeroQtyResult = zeroQtyItem.toString();
        assertFalse(zeroQtyResult.contains("(0)"));
    }

    @Test
    public void testEquals() {
        Item item1 = new Item("Milk", 2, 15.50, "Organic");
        Item item2 = new Item("Milk", 2, 15.50, "Organic");
        Item item3 = new Item("Bread", 1, 10.0, "");

        // Test equality
        assertEquals(item1, item2);
        assertNotEquals(item1, item3);

        // Test with different ticked status
        item2.setTicked(true);
        assertNotEquals(item1, item2);

        // Test with null
        assertNotEquals(item1, null);

        // Test with different class
        assertNotEquals(item1, "string");

        // Test self-equality
        assertEquals(item1, item1);
    }

    @Test
    public void testHashCode() {
        Item item1 = new Item("Milk", 2, 15.50, "Organic");
        Item item2 = new Item("Milk", 2, 15.50, "Organic");

        // Equal objects should have equal hash codes
        assertEquals(item1.hashCode(), item2.hashCode());

        // Test hash code consistency
        int hashCode1 = item1.hashCode();
        int hashCode2 = item1.hashCode();
        assertEquals(hashCode1, hashCode2);
    }

    @Test
    public void testBackwardCompatibility() {
        // Test that existing code using the old constructor still works
        Item legacyItem = new Item("Old Item", 3);
        assertEquals("Old Item", legacyItem.getName());
        assertEquals(3, legacyItem.getQuantity());
        assertEquals(-1.0, legacyItem.getPrice(), 0.001);
        assertEquals("", legacyItem.getNotes());
        assertFalse(legacyItem.isTicked());
    }
}