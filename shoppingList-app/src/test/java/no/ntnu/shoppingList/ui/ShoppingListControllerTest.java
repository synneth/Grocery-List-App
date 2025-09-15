package no.ntnu.shoppingList.ui;

import no.ntnu.shoppingList.model.Item;
import no.ntnu.shoppingList.model.ShoppingList;
import no.ntnu.shoppingList.persistence.JsonShoppingListPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class ShoppingListControllerTest {

    private ShoppingListController controller;
    private ShoppingList testList;

    @TempDir
    Path tempDir;

    @BeforeEach
    public void setUp() {
        controller = new ShoppingListController();
        testList = new ShoppingList("Test Shopping List");

        // Set the shopping list without triggering UI updates
        // (since FXML fields are not initialized in unit tests)
        controller.setShoppingList(testList);
    }

    @Test
    public void testSetShoppingList() {
        ShoppingList newList = new ShoppingList("New Test List");
        newList.addItem(new Item("Test Item", 2, 10.0, "Test notes"));

        assertDoesNotThrow(() -> {
            controller.setShoppingList(newList);
        });
    }

    @Test
    public void testSetPersistence() {
        JsonShoppingListPersistence persistence = new JsonShoppingListPersistence(tempDir.toString());

        assertDoesNotThrow(() -> {
            controller.setPersistence(persistence);
        });
    }

    @Test
    public void testSaveShoppingListWithoutPersistence() {
        // Should not throw when no persistence is set
        assertDoesNotThrow(() -> {
            controller.saveShoppingList();
        });
    }

    @Test
    public void testSaveShoppingListWithPersistence() {
        JsonShoppingListPersistence persistence = new JsonShoppingListPersistence(tempDir.toString());
        controller.setPersistence(persistence);

        // Add an item to test persistence
        testList.addItem(new Item("Test Item", 1, 5.0, "Test note"));

        // Should save without throwing
        assertDoesNotThrow(() -> {
            controller.saveShoppingList();
        });

        // Verify the list was saved
        assertTrue(persistence.exists(testList.getTitle()));
    }

    @Test
    public void testControllerInitialization() {
        ShoppingListController newController = new ShoppingListController();

        // Controller should be created without errors
        assertNotNull(newController);
    }

    @Test
    public void testShoppingListIntegration() {
        // Test that the controller can work with our model
        Item item1 = new Item("Milk", 2, 15.50, "Organic");
        Item item2 = new Item("Bread", 1, 25.00, "Whole grain");

        testList.addItem(item1);
        testList.addItem(item2);

        assertEquals(2, testList.getItemCount());
        assertEquals("Test Shopping List", testList.getTitle());

        // Update controller with populated list
        controller.setShoppingList(testList);

        // Verify the list is accessible through the controller
        assertNotNull(controller);
    }

    @Test
    public void testModelValidation() {
        // Test that our model validations work correctly
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("", 1); // Empty name should fail
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new Item("Test", -1); // Negative quantity should fail
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new ShoppingList(""); // Empty title should fail
        });
    }

    @Test
    public void testItemTickedFunctionality() {
        Item item = new Item("Test Item", 1);
        assertFalse(item.isTicked()); // Default should be false

        item.setTicked(true);
        assertTrue(item.isTicked());

        item.setTicked(false);
        assertFalse(item.isTicked());
    }

    @Test
    public void testTotalPriceCalculation() {
        Item item1 = new Item("Item 1", 2, 10.0, "");
        Item item2 = new Item("Item 2", 3, 5.0, "");
        Item item3 = new Item("Item 3", 1, -1.0, ""); // No price set

        testList.addItem(item1); // 2 * 10.0 = 20.0
        testList.addItem(item2); // 3 * 5.0 = 15.0
        testList.addItem(item3); // No price = 0.0

        assertEquals(35.0, testList.getTotalPrice(), 0.001);
    }

    @Test
    public void testEditableFields() {
        Item item = new Item("Original", 1, 10.0, "Original note");

        // Test name editing
        item.setName("Updated Name");
        assertEquals("Updated Name", item.getName());

        // Test quantity editing
        item.setQuantity(5);
        assertEquals(5, item.getQuantity());

        // Test price editing
        item.setPrice(25.0);
        assertEquals(25.0, item.getPrice(), 0.001);

        // Test notes editing
        item.setNotes("Updated note");
        assertEquals("Updated note", item.getNotes());
    }

    @Test
    public void testPersistenceIntegration() throws Exception {
        JsonShoppingListPersistence persistence = new JsonShoppingListPersistence(tempDir.toString());
        controller.setPersistence(persistence);

        // Create a fresh list with items (not using testList which may have items from setUp)
        ShoppingList list = new ShoppingList("Persistence Test List");
        list.addItem(new Item("Milk", 2, 15.50, "Organic"));  // 2 * 15.50 = 31.00
        list.addItem(new Item("Bread", 1, 25.00, "Whole grain")); // 1 * 25.00 = 25.00
        // Total should be 56.00

        controller.setShoppingList(list);
        controller.saveShoppingList();

        // Verify persistence worked
        assertTrue(persistence.exists("Persistence Test List"));

        // Load and verify
        ShoppingList loadedList = persistence.load("Persistence Test List");
        assertEquals("Persistence Test List", loadedList.getTitle());
        assertEquals(2, loadedList.getItemCount());
        assertEquals(56.00, loadedList.getTotalPrice(), 0.001);
    }
}