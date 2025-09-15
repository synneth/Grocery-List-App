package no.ntnu.shoppingList.integration;

import no.ntnu.shoppingList.model.Item;
import no.ntnu.shoppingList.model.ShoppingList;
import no.ntnu.shoppingList.persistence.JsonShoppingListPersistence;
import no.ntnu.shoppingList.persistence.PersistenceException;
import no.ntnu.shoppingList.ui.ShoppingListController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests that validate the complete workflow of the shopping list application.
 * Tests the interaction between Model, Persistence, and UI Controller layers.
 */
public class ShoppingListIntegrationTest {

    @TempDir
    Path tempDir;

    private JsonShoppingListPersistence persistence;
    private ShoppingListController controller;
    private ShoppingList shoppingList;

    @BeforeEach
    public void setUp() {
        persistence = new JsonShoppingListPersistence(tempDir.toString());
        controller = new ShoppingListController();
        controller.setPersistence(persistence);
        shoppingList = new ShoppingList("Integration Test List");
    }

    @Test
    public void testCompleteUserWorkflow() throws PersistenceException {
        // User creates a new shopping list
        controller.setShoppingList(shoppingList);

        // User adds several items to the list
        Item milk = new Item("Milk", 2, 15.50, "Organic whole milk");
        Item bread = new Item("Bread", 1, 25.00, "Whole grain");
        Item apples = new Item("Apples", 5, 4.50, "Red delicious");
        Item freeItem = new Item("Free Sample", 1, 0.0, "Promotional item");

        shoppingList.addItem(milk);
        shoppingList.addItem(bread);
        shoppingList.addItem(apples);
        shoppingList.addItem(freeItem);

        // Verify list state
        assertEquals(4, shoppingList.getItemCount());
        assertEquals(78.50, shoppingList.getTotalPrice(), 0.001); // 31.00 + 25.00 + 22.50 + 0.00

        // User ticks off some items as completed
        milk.setTicked(true);
        bread.setTicked(true);

        assertEquals(2, shoppingList.getTickedItemCount());

        // User saves the list
        controller.saveShoppingList();

        // Verify persistence worked
        assertTrue(persistence.exists("Integration Test List"));

        // Simulate application restart - load the list
        ShoppingList loadedList = persistence.load("Integration Test List");

        // Verify all data was preserved
        assertEquals("Integration Test List", loadedList.getTitle());
        assertEquals(4, loadedList.getItemCount());
        assertEquals(78.50, loadedList.getTotalPrice(), 0.001);
        assertEquals(2, loadedList.getTickedItemCount());

        // Verify individual items were preserved
        List<Item> items = loadedList.getItems();
        Item loadedMilk = items.stream()
            .filter(item -> "Milk".equals(item.getName()))
            .findFirst()
            .orElseThrow();

        assertTrue(loadedMilk.isTicked());
        assertEquals(2, loadedMilk.getQuantity());
        assertEquals(15.50, loadedMilk.getPrice(), 0.001);
        assertEquals("Organic whole milk", loadedMilk.getNotes());

        // User modifies the list after loading
        controller.setShoppingList(loadedList);

        // Add a new item
        Item cheese = new Item("Cheese", 1, 35.00, "Norwegian gouda");
        loadedList.addItem(cheese);

        // Remove a completed item
        loadedList.removeItem(loadedMilk);

        // Update totals should reflect changes
        assertEquals(4, loadedList.getItemCount()); // 4 - 1 + 1 = 4
        assertEquals(82.50, loadedList.getTotalPrice(), 0.001); // 78.50 - 31.00 + 35.00 = 82.50
        assertEquals(1, loadedList.getTickedItemCount()); // Only bread is ticked now

        // Save the modified list
        controller.saveShoppingList();

        // Final verification - reload and check final state
        ShoppingList finalList = persistence.load("Integration Test List");
        assertEquals(4, finalList.getItemCount());
        assertEquals(82.50, finalList.getTotalPrice(), 0.001);
        assertEquals(1, finalList.getTickedItemCount());

        // Verify the new cheese item is present
        assertTrue(finalList.getItems().stream()
            .anyMatch(item -> "Cheese".equals(item.getName())));

        // Verify milk was removed
        assertFalse(finalList.getItems().stream()
            .anyMatch(item -> "Milk".equals(item.getName())));
    }

    @Test
    public void testMultipleListsWorkflow() throws PersistenceException {
        // Create multiple shopping lists
        ShoppingList groceryList = new ShoppingList("Grocery List");
        ShoppingList hardwareList = new ShoppingList("Hardware Store List");
        ShoppingList giftList = new ShoppingList("Gift Ideas");

        // Populate each list
        groceryList.addItem(new Item("Bananas", 6, 3.00, ""));
        groceryList.addItem(new Item("Yogurt", 4, 8.50, "Greek style"));

        hardwareList.addItem(new Item("Screws", 20, 0.50, "M6 x 20mm"));
        hardwareList.addItem(new Item("Paint", 1, 150.00, "White interior"));

        giftList.addItem(new Item("Book", 1, 200.00, "Programming in Java"));
        giftList.addItem(new Item("Gift Card", 1, 500.00, "Electronics store"));

        // Save all lists through controller
        controller.setShoppingList(groceryList);
        controller.saveShoppingList();

        controller.setShoppingList(hardwareList);
        controller.saveShoppingList();

        controller.setShoppingList(giftList);
        controller.saveShoppingList();

        // Verify all lists exist
        assertTrue(persistence.exists("Grocery List"));
        assertTrue(persistence.exists("Hardware Store List"));
        assertTrue(persistence.exists("Gift Ideas"));

        // Load all lists and verify independence
        List<ShoppingList> allLists = persistence.loadAll();
        assertEquals(3, allLists.size());

        // Verify each list maintained its data
        ShoppingList loadedGrocery = persistence.load("Grocery List");
        assertEquals(2, loadedGrocery.getItemCount());
        assertEquals(52.00, loadedGrocery.getTotalPrice(), 0.001); // 18.00 + 34.00

        ShoppingList loadedHardware = persistence.load("Hardware Store List");
        assertEquals(2, loadedHardware.getItemCount());
        assertEquals(160.00, loadedHardware.getTotalPrice(), 0.001); // 10.00 + 150.00

        ShoppingList loadedGifts = persistence.load("Gift Ideas");
        assertEquals(2, loadedGifts.getItemCount());
        assertEquals(700.00, loadedGifts.getTotalPrice(), 0.001); // 200.00 + 500.00

        // Test list deletion workflow
        persistence.delete("Hardware Store List");
        assertFalse(persistence.exists("Hardware Store List"));

        // Verify other lists are unaffected
        assertTrue(persistence.exists("Grocery List"));
        assertTrue(persistence.exists("Gift Ideas"));
        assertEquals(2, persistence.loadAll().size());
    }

    @Test
    public void testErrorRecoveryWorkflow() throws PersistenceException {
        // Create a list with valid data
        shoppingList.addItem(new Item("Valid Item", 1, 10.00, "Normal item"));
        controller.setShoppingList(shoppingList);
        controller.saveShoppingList();

        // Verify the list was saved
        assertTrue(persistence.exists("Integration Test List"));

        // Test recovery from validation errors during item creation
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("", 1, 10.00, "Invalid name"); // Empty name should fail
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new Item("Valid Name", -1, 10.00, "Invalid quantity"); // Negative quantity
        });

        // Verify the original list is still intact after errors
        ShoppingList recoveredList = persistence.load("Integration Test List");
        assertEquals(1, recoveredList.getItemCount());
        assertEquals("Valid Item", recoveredList.getItems().get(0).getName());

        // Test recovery from persistence errors by using invalid operations
        ShoppingListController errorController = new ShoppingListController();
        errorController.setPersistence(persistence);
        errorController.setShoppingList(shoppingList);

        // Test that controller handles persistence errors gracefully
        // Try to load a non-existent list (should handle gracefully)
        assertThrows(Exception.class, () -> {
            persistence.load("Definitely-Does-Not-Exist-12345");
        });

        // Verify that after an error, normal operations still work
        errorController.saveShoppingList();
        assertTrue(persistence.exists("Integration Test List"));
    }

    @Test
    public void testConcurrentAccessSimulation() throws PersistenceException {
        // Simulate concurrent access to the same list
        ShoppingList list1 = new ShoppingList("Shared List");
        ShoppingList list2 = new ShoppingList("Shared List"); // Same title

        list1.addItem(new Item("Item from List 1", 1, 10.00, ""));
        list2.addItem(new Item("Item from List 2", 1, 20.00, ""));

        // Save first list
        controller.setShoppingList(list1);
        controller.saveShoppingList();

        // Save second list (should overwrite)
        controller.setShoppingList(list2);
        controller.saveShoppingList();

        // Load and verify the last save wins
        ShoppingList finalList = persistence.load("Shared List");
        assertEquals(1, finalList.getItemCount());
        assertEquals("Item from List 2", finalList.getItems().get(0).getName());
        assertEquals(20.00, finalList.getTotalPrice(), 0.001);
    }

    @Test
    public void testLargeDatasetWorkflow() throws PersistenceException {
        // Test with a larger number of items
        ShoppingList bigList = new ShoppingList("Large Shopping List");

        // Add many items
        for (int i = 1; i <= 100; i++) {
            Item item = new Item(
                "Item " + i,
                i % 10 + 1, // Quantity 1-10
                i * 1.5,    // Price increases with each item
                "Generated item number " + i
            );

            // Tick every 5th item
            if (i % 5 == 0) {
                item.setTicked(true);
            }

            bigList.addItem(item);
        }

        // Verify calculations on large dataset
        assertEquals(100, bigList.getItemCount());
        assertEquals(20, bigList.getTickedItemCount()); // Every 5th item = 20 items

        // Total should be sum of (i * 1.5) * (i % 10 + 1) for i = 1 to 100
        double expectedTotal = 0.0;
        for (int i = 1; i <= 100; i++) {
            expectedTotal += (i * 1.5) * (i % 10 + 1);
        }
        assertEquals(expectedTotal, bigList.getTotalPrice(), 0.001);

        // Test persistence with large dataset
        controller.setShoppingList(bigList);
        controller.saveShoppingList();

        // Load and verify all data persisted correctly
        ShoppingList loadedBigList = persistence.load("Large Shopping List");
        assertEquals(100, loadedBigList.getItemCount());
        assertEquals(20, loadedBigList.getTickedItemCount());
        assertEquals(expectedTotal, loadedBigList.getTotalPrice(), 0.001);

        // Verify item order is preserved
        List<Item> items = loadedBigList.getItems();
        for (int i = 0; i < 100; i++) {
            Item item = items.get(i);
            assertEquals("Item " + (i + 1), item.getName());
            assertEquals((i + 1) % 10 + 1, item.getQuantity());
            assertEquals((i + 1) * 1.5, item.getPrice(), 0.001);
        }
    }

    @Test
    public void testCompleteApplicationLifecycle() throws PersistenceException {
        // Simulate complete application lifecycle

        // 1. Application startup - no existing data
        assertEquals(0, persistence.loadAll().size());

        // 2. User creates first list
        ShoppingList firstList = new ShoppingList("My First List");
        firstList.addItem(new Item("Starter Item", 1, 5.00, "First item ever"));

        controller.setShoppingList(firstList);
        controller.saveShoppingList();

        // 3. Application restart - data should be preserved
        List<ShoppingList> existingLists = persistence.loadAll();
        assertEquals(1, existingLists.size());
        assertEquals("My First List", existingLists.get(0).getTitle());

        // 4. User continues using the application
        ShoppingList loadedList = persistence.load("My First List");
        loadedList.addItem(new Item("Second Item", 2, 7.50, "Added later"));

        controller.setShoppingList(loadedList);
        controller.saveShoppingList();

        // 5. User creates multiple lists over time
        for (int week = 1; week <= 5; week++) {
            ShoppingList weeklyList = new ShoppingList("Week " + week + " Shopping");
            weeklyList.addItem(new Item("Weekly Item", week, 10.00, "Week " + week));

            controller.setShoppingList(weeklyList);
            controller.saveShoppingList();
        }

        // 6. Final state verification
        List<ShoppingList> allLists = persistence.loadAll();
        assertEquals(6, allLists.size()); // 1 original + 5 weekly lists

        // Verify each list is distinct and preserved
        assertTrue(allLists.stream().anyMatch(list -> "My First List".equals(list.getTitle())));
        for (int week = 1; week <= 5; week++) {
            final int weekNum = week;
            assertTrue(allLists.stream().anyMatch(list ->
                ("Week " + weekNum + " Shopping").equals(list.getTitle())));
        }

        // 7. User cleans up old lists
        persistence.delete("Week 1 Shopping");
        persistence.delete("Week 2 Shopping");

        assertEquals(4, persistence.loadAll().size());

        // 8. Application shutdown - all data should be persisted
        // (This is implicit - data is already saved)

        // 9. Final verification after simulated restart
        List<ShoppingList> finalLists = persistence.loadAll();
        assertEquals(4, finalLists.size());
        assertTrue(finalLists.stream().anyMatch(list -> "My First List".equals(list.getTitle())));
        assertFalse(finalLists.stream().anyMatch(list -> "Week 1 Shopping".equals(list.getTitle())));
        assertFalse(finalLists.stream().anyMatch(list -> "Week 2 Shopping".equals(list.getTitle())));
    }
}