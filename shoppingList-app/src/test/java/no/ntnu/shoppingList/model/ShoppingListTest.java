package no.ntnu.shoppingList.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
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
    }

    @Test
    public void testAddItem() {
        Item item = new Item("Milk", 2);
        shoppingList.addItem(item);

        assertEquals(1, shoppingList.getItems().size());
        assertTrue(shoppingList.getItems().contains(item));
    }

    @Test
    public void testRemoveItem() {
        Item item = new Item("Bread", 1);
        shoppingList.addItem(item);
        shoppingList.removeItem(item);

        assertTrue(shoppingList.getItems().isEmpty());
    }

    @Test
    public void testChangeTitle() {
        shoppingList.changeTitle("New Title");
        assertEquals("New Title", shoppingList.getTitle());
    }
}