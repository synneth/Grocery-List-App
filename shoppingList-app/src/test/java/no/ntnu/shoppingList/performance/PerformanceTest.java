package no.ntnu.shoppingList.performance;

import no.ntnu.shoppingList.model.Item;
import no.ntnu.shoppingList.model.ShoppingList;
import no.ntnu.shoppingList.persistence.JsonShoppingListPersistence;
import no.ntnu.shoppingList.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Performance and stress tests for the shopping list application.
 * Tests application behavior under load and with large datasets.
 */
public class PerformanceTest {

    @TempDir
    Path tempDir;

    private JsonShoppingListPersistence persistence;

    @BeforeEach
    public void setUp() {
        persistence = new JsonShoppingListPersistence(tempDir.toString());
    }

    @Test
    public void testLargeListPerformance() {
        ShoppingList largeList = new ShoppingList("Performance Test List");

        // Measure time to add many items
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < 10000; i++) {
            Item item = new Item("Item " + i, i % 100 + 1, i * 0.1, "Description " + i);
            largeList.addItem(item);
        }

        long addTime = System.currentTimeMillis() - startTime;

        // Verify the list was created correctly
        assertEquals(10000, largeList.getItemCount());

        // Measure time to calculate total price on large list
        startTime = System.currentTimeMillis();
        double totalPrice = largeList.getTotalPrice();
        long calcTime = System.currentTimeMillis() - startTime;

        // Verify calculation is correct
        assertTrue(totalPrice > 0);

        // Measure time to count ticked items
        startTime = System.currentTimeMillis();
        long tickedCount = largeList.getTickedItemCount();
        long tickTime = System.currentTimeMillis() - startTime;

        assertEquals(0, tickedCount); // No items are ticked initially

        // Performance assertions (adjust thresholds based on requirements)
        assertTrue(addTime < 1000, "Adding 10000 items took too long: " + addTime + "ms");
        assertTrue(calcTime < 100, "Price calculation took too long: " + calcTime + "ms");
        assertTrue(tickTime < 100, "Tick counting took too long: " + tickTime + "ms");

        System.out.println("Performance Test Results:");
        System.out.println("  Adding 10000 items: " + addTime + "ms");
        System.out.println("  Price calculation: " + calcTime + "ms");
        System.out.println("  Tick counting: " + tickTime + "ms");
    }

    @Test
    public void testPersistencePerformance() throws PersistenceException {
        ShoppingList testList = new ShoppingList("Persistence Performance Test");

        // Create a moderately large list
        for (int i = 0; i < 1000; i++) {
            Item item = new Item("Item " + i, i % 50 + 1, i * 0.5,
                "This is a longer description for item " + i + " to test performance with larger text data.");
            if (i % 10 == 0) {
                item.setTicked(true);
            }
            testList.addItem(item);
        }

        // Measure save performance
        long startTime = System.currentTimeMillis();
        persistence.save(testList);
        long saveTime = System.currentTimeMillis() - startTime;

        // Measure load performance
        startTime = System.currentTimeMillis();
        ShoppingList loadedList = persistence.load("Persistence Performance Test");
        long loadTime = System.currentTimeMillis() - startTime;

        // Verify data integrity
        assertEquals(testList.getItemCount(), loadedList.getItemCount());
        assertEquals(testList.getTotalPrice(), loadedList.getTotalPrice(), 0.001);
        assertEquals(testList.getTickedItemCount(), loadedList.getTickedItemCount());

        // Performance assertions
        assertTrue(saveTime < 2000, "Saving 1000 items took too long: " + saveTime + "ms");
        assertTrue(loadTime < 2000, "Loading 1000 items took too long: " + loadTime + "ms");

        System.out.println("Persistence Performance Results:");
        System.out.println("  Saving 1000 items: " + saveTime + "ms");
        System.out.println("  Loading 1000 items: " + loadTime + "ms");
    }

    @Test
    public void testMultipleListsPerformance() throws PersistenceException {
        List<ShoppingList> lists = new ArrayList<>();

        // Create many lists
        long startTime = System.currentTimeMillis();

        for (int listNum = 0; listNum < 100; listNum++) {
            ShoppingList list = new ShoppingList("List " + listNum);

            // Add items to each list
            for (int itemNum = 0; itemNum < 50; itemNum++) {
                Item item = new Item("Item " + itemNum, itemNum % 10 + 1, itemNum * 1.5, "");
                list.addItem(item);
            }

            lists.add(list);
            persistence.save(list);
        }

        long creationTime = System.currentTimeMillis() - startTime;

        // Measure time to load all lists
        startTime = System.currentTimeMillis();
        List<ShoppingList> loadedLists = persistence.loadAll();
        long loadAllTime = System.currentTimeMillis() - startTime;

        // Verify all lists were loaded
        assertEquals(100, loadedLists.size());

        // Measure time to calculate total across all lists
        startTime = System.currentTimeMillis();
        double grandTotal = 0.0;
        for (ShoppingList list : loadedLists) {
            grandTotal += list.getTotalPrice();
        }
        long calculationTime = System.currentTimeMillis() - startTime;

        assertTrue(grandTotal > 0);

        // Performance assertions
        assertTrue(creationTime < 5000, "Creating and saving 100 lists took too long: " + creationTime + "ms");
        assertTrue(loadAllTime < 3000, "Loading all lists took too long: " + loadAllTime + "ms");
        assertTrue(calculationTime < 500, "Calculating grand total took too long: " + calculationTime + "ms");

        System.out.println("Multiple Lists Performance Results:");
        System.out.println("  Creating 100 lists: " + creationTime + "ms");
        System.out.println("  Loading all lists: " + loadAllTime + "ms");
        System.out.println("  Grand total calculation: " + calculationTime + "ms");
    }

    @Test
    public void testMemoryUsageWithLargeData() {
        // Get initial memory usage
        Runtime runtime = Runtime.getRuntime();
        runtime.gc(); // Suggest garbage collection
        long initialMemory = runtime.totalMemory() - runtime.freeMemory();

        ShoppingList memoryTestList = new ShoppingList("Memory Usage Test");

        // Create items with large text data
        StringBuilder largeText = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            largeText.append("This is a long string to test memory usage. ");
        }
        String largeNotes = largeText.toString();

        // Add many items with large text
        for (int i = 0; i < 1000; i++) {
            Item item = new Item("Memory Test Item " + i, 1, 1.0, largeNotes);
            memoryTestList.addItem(item);
        }

        // Check memory usage after creating large list
        runtime.gc();
        long afterCreationMemory = runtime.totalMemory() - runtime.freeMemory();
        long memoryUsed = afterCreationMemory - initialMemory;

        // Verify the list was created
        assertEquals(1000, memoryTestList.getItemCount());

        // Memory usage should be reasonable (less than 100MB for this test)
        assertTrue(memoryUsed < 100 * 1024 * 1024, "Memory usage too high: " + (memoryUsed / 1024 / 1024) + "MB");

        System.out.println("Memory Usage Test Results:");
        System.out.println("  Memory used: " + (memoryUsed / 1024 / 1024) + "MB");
    }

    @Test
    public void testConcurrentOperationsSimulation() {
        ShoppingList concurrentList = new ShoppingList("Concurrent Operations Test");

        // Simulate rapid operations
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < 1000; i++) {
            // Add item
            Item item = new Item("Concurrent Item " + i, 1, 1.0, "");
            concurrentList.addItem(item);

            // Modify item
            item.setTicked(i % 2 == 0);
            item.setQuantity(i % 10 + 1);

            // Calculate totals frequently
            double total = concurrentList.getTotalPrice();
            long tickedCount = concurrentList.getTickedItemCount();

            // Verify consistency
            assertTrue(total >= 0);
            assertTrue(tickedCount >= 0);
        }

        long operationTime = System.currentTimeMillis() - startTime;

        // Verify final state
        assertEquals(1000, concurrentList.getItemCount());
        assertTrue(concurrentList.getTotalPrice() > 0);

        // Should complete rapidly
        assertTrue(operationTime < 1000, "Concurrent operations took too long: " + operationTime + "ms");

        System.out.println("Concurrent Operations Test Results:");
        System.out.println("  1000 rapid operations: " + operationTime + "ms");
    }

    @Test
    public void testRepeatedPersistenceOperations() throws PersistenceException {
        ShoppingList testList = new ShoppingList("Repeated Persistence Test");

        // Add some initial items
        for (int i = 0; i < 100; i++) {
            testList.addItem(new Item("Item " + i, 1, 1.0, ""));
        }

        // Measure repeated save/load cycles
        long startTime = System.currentTimeMillis();

        for (int cycle = 0; cycle < 50; cycle++) {
            // Save
            persistence.save(testList);

            // Load
            ShoppingList loaded = persistence.load("Repeated Persistence Test");

            // Modify
            loaded.addItem(new Item("Cycle Item " + cycle, 1, 1.0, ""));

            // Update test list reference
            testList = loaded;
        }

        long totalTime = System.currentTimeMillis() - startTime;

        // Verify final state
        assertEquals(150, testList.getItemCount()); // 100 initial + 50 cycle items

        // Should complete in reasonable time
        assertTrue(totalTime < 10000, "50 save/load cycles took too long: " + totalTime + "ms");

        System.out.println("Repeated Persistence Test Results:");
        System.out.println("  50 save/load cycles: " + totalTime + "ms");
        System.out.println("  Average per cycle: " + (totalTime / 50) + "ms");
    }

    @Test
    public void testScalabilityWithIncreasingLoad() throws PersistenceException {
        List<Long> operationTimes = new ArrayList<>();

        // Test with increasing list sizes
        for (int size = 100; size <= 1000; size += 100) {
            ShoppingList scalabilityList = new ShoppingList("Scalability Test " + size);

            long startTime = System.currentTimeMillis();

            // Add items
            for (int i = 0; i < size; i++) {
                Item item = new Item("Scalability Item " + i, i % 10 + 1, i * 0.1, "");
                scalabilityList.addItem(item);
            }

            // Perform operations
            double totalPrice = scalabilityList.getTotalPrice();
            long tickedCount = scalabilityList.getTickedItemCount();

            // Save and load
            persistence.save(scalabilityList);
            ShoppingList loaded = persistence.load("Scalability Test " + size);

            long operationTime = System.currentTimeMillis() - startTime;
            operationTimes.add(operationTime);

            // Verify correctness
            assertEquals(size, loaded.getItemCount());
            assertEquals(totalPrice, loaded.getTotalPrice(), 0.001);
            assertEquals(tickedCount, loaded.getTickedItemCount());

            System.out.println("Scalability Test - Size " + size + ": " + operationTime + "ms");
        }

        // Verify that operation time doesn't grow too dramatically
        // (Should be roughly linear, not exponential)
        Long firstTime = operationTimes.get(0);
        Long lastTime = operationTimes.get(operationTimes.size() - 1);

        // Last operation should not take more than 10x the first operation
        assertTrue(lastTime < firstTime * 10,
            "Performance degradation too severe: " + firstTime + "ms -> " + lastTime + "ms");
    }

    @Test
    public void testStressTestWithExtremeValues() {
        ShoppingList stressList = new ShoppingList("Stress Test");

        long startTime = System.currentTimeMillis();

        // Test with extreme values
        for (int i = 0; i < 1000; i++) {
            Item item = new Item(
                "Stress Item " + i,
                Integer.MAX_VALUE / 1000000, // Large but manageable quantity
                Double.MAX_VALUE / 1e15,     // Large but manageable price
                "Stress test notes with item number " + i
            );
            stressList.addItem(item);
        }

        // Perform calculations with extreme values
        double totalPrice = stressList.getTotalPrice();
        int totalQuantity = stressList.getTotalItemCount();

        long stressTime = System.currentTimeMillis() - startTime;

        // Verify calculations complete without overflow or errors
        assertTrue(totalPrice > 0);
        assertTrue(totalQuantity > 0);
        assertEquals(1000, stressList.getItemCount());

        // Should handle extreme values efficiently
        assertTrue(stressTime < 2000, "Stress test took too long: " + stressTime + "ms");

        System.out.println("Stress Test Results:");
        System.out.println("  Extreme values processing: " + stressTime + "ms");
        System.out.println("  Total price: " + totalPrice);
        System.out.println("  Total quantity: " + totalQuantity);
    }
}