package no.ntnu.it1901.group12.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.embed.swing.JFXPanel;
import no.ntnu.it1901.group12.core.model.GroceryItem;
import no.ntnu.it1901.group12.core.model.GroceryList;
import no.ntnu.it1901.group12.ui.components.ItemRowView;
import no.ntnu.it1901.group12.ui.viewmodel.GroceryItemViewModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for MainController (search filter and hide checked items functionality).
 */
public class MainControllerTest {

  private MainController controller;
  private Map<ItemRowView, GroceryItem> testItemViewsMap;

  @BeforeAll
  public static void initJavaFx() {
    // Initialize JavaFX toolkit
    new JFXPanel();
  }

  @BeforeEach
  public void setUp() {
    controller = new MainController();

    // Create test data: GroceryItems with ItemRowViews
    testItemViewsMap = new HashMap<>();

    GroceryItem milk = new GroceryItem("Milk", "2 liters");
    GroceryItem bread = new GroceryItem("Whole Wheat Bread", "1 loaf");
    GroceryItem apples = new GroceryItem("Apples", "5");
    GroceryItem cheese = new GroceryItem("Cheddar Cheese", "200g");
    GroceryItem eggs = new GroceryItem("Eggs", "12");

    // Create ItemRowViews for each item (using no-op save callback)
    testItemViewsMap.put(
        new ItemRowView(new GroceryItemViewModel(milk, () -> {})), milk);
    testItemViewsMap.put(
        new ItemRowView(new GroceryItemViewModel(bread, () -> {})), bread);
    testItemViewsMap.put(
        new ItemRowView(new GroceryItemViewModel(apples, () -> {})), apples);
    testItemViewsMap.put(
        new ItemRowView(new GroceryItemViewModel(cheese, () -> {})), cheese);
    testItemViewsMap.put(
        new ItemRowView(new GroceryItemViewModel(eggs, () -> {})), eggs);
  }

  @Test
  public void testFilterAndSortItems_caseInsensitiveMatching() {
    // Test that search is case-insensitive
    List<Map.Entry<ItemRowView, GroceryItem>> results =
        controller.filterAndSortItems(testItemViewsMap, "MILK", false);

    assertEquals(1, results.size());
    assertEquals("Milk", results.get(0).getValue().getName());
  }

  @Test
  public void testFilterAndSortItems_partialMatching() {
    // Test that partial matches work
    List<Map.Entry<ItemRowView, GroceryItem>> results =
        controller.filterAndSortItems(testItemViewsMap, "cheese", false);

    assertEquals(1, results.size());
    assertEquals("Cheddar Cheese", results.get(0).getValue().getName());
  }

  @Test
  public void testFilterAndSortItems_multipleMatches() {
    // Test that multiple items can match and are sorted alphabetically
    List<Map.Entry<ItemRowView, GroceryItem>> results =
        controller.filterAndSortItems(testItemViewsMap, "e", false);

    // Should match: Apples, Cheddar Cheese, Eggs, Whole Wheat Bread (all contain 'e')
    assertEquals(4, results.size());

    // Results should be sorted alphabetically
    assertEquals("Apples", results.get(0).getValue().getName());
    assertEquals("Cheddar Cheese", results.get(1).getValue().getName());
    assertEquals("Eggs", results.get(2).getValue().getName());
    assertEquals("Whole Wheat Bread", results.get(3).getValue().getName());
  }

  @Test
  public void testFilterAndSortItems_noMatches() {
    // Test that non-matching search returns empty list
    List<Map.Entry<ItemRowView, GroceryItem>> results =
        controller.filterAndSortItems(testItemViewsMap, "xyz", false);

    assertEquals(0, results.size());
  }

  @Test
  public void testFilterAndSortItems_emptySearchTerm() {
    // Test that empty search term returns all items, sorted
    List<Map.Entry<ItemRowView, GroceryItem>> results =
        controller.filterAndSortItems(testItemViewsMap, "", false);

    assertEquals(5, results.size());

    // All items should be returned in alphabetical order
    assertEquals("Apples", results.get(0).getValue().getName());
    assertEquals("Cheddar Cheese", results.get(1).getValue().getName());
    assertEquals("Eggs", results.get(2).getValue().getName());
    assertEquals("Milk", results.get(3).getValue().getName());
    assertEquals("Whole Wheat Bread", results.get(4).getValue().getName());
  }

  @Test
  public void testFilterAndSortItems_alphabeticalSorting() {
    // Test that results are properly sorted A-Z
    GroceryItem zebra = new GroceryItem("Zebra Cakes", "1 box");
    GroceryItem apple = new GroceryItem("Apple Juice", "1L");
    GroceryItem banana = new GroceryItem("Bananas", "6");

    Map<ItemRowView, GroceryItem> sortTestMap = new HashMap<>();
    sortTestMap.put(new ItemRowView(new GroceryItemViewModel(zebra, () -> {})), zebra);
    sortTestMap.put(new ItemRowView(new GroceryItemViewModel(apple, () -> {})), apple);
    sortTestMap.put(new ItemRowView(new GroceryItemViewModel(banana, () -> {})), banana);

    List<Map.Entry<ItemRowView, GroceryItem>> results =
        controller.filterAndSortItems(sortTestMap, "a", false);

    // All three items contain 'a'
    assertEquals(3, results.size());

    // Should be sorted alphabetically
    assertEquals("Apple Juice", results.get(0).getValue().getName());
    assertEquals("Bananas", results.get(1).getValue().getName());
    assertEquals("Zebra Cakes", results.get(2).getValue().getName());
  }

  @Test
  public void testFilterAndSortItems_whitespaceInSearch() {
    // Test that whitespace is handled correctly
    List<Map.Entry<ItemRowView, GroceryItem>> results =
        controller.filterAndSortItems(testItemViewsMap, "  wheat  ", false);

    assertEquals(1, results.size());
    assertEquals("Whole Wheat Bread", results.get(0).getValue().getName());
  }

  @Test
  public void testFilterAndSortItems_specialCharacters() {
    // Test that items with special characters can be searched
    GroceryItem special = new GroceryItem("Salt & Pepper", "1 set");
    Map<ItemRowView, GroceryItem> specialMap = new HashMap<>();
    specialMap.put(new ItemRowView(new GroceryItemViewModel(special, () -> {})), special);

    List<Map.Entry<ItemRowView, GroceryItem>> results =
        controller.filterAndSortItems(specialMap, "&", false);

    assertEquals(1, results.size());
    assertEquals("Salt & Pepper", results.get(0).getValue().getName());
  }

  // ===== Sidebar List Search Tests =====

  @Test
  public void testFilterAndSortLists_caseInsensitiveMatching() {
    // Test that list search is case-insensitive
    List<GroceryList> lists = new ArrayList<>();
    lists.add(new GroceryList("Shopping List"));
    lists.add(new GroceryList("Weekly Groceries"));

    List<GroceryList> results = controller.filterAndSortLists(lists, "SHOP");

    assertEquals(1, results.size());
    assertEquals("Shopping List", results.get(0).getName());
  }

  @Test
  public void testFilterAndSortLists_partialMatching() {
    // Test that partial matches work for lists
    List<GroceryList> lists = new ArrayList<>();
    lists.add(new GroceryList("Weekly Groceries"));
    lists.add(new GroceryList("Monthly Shopping"));

    List<GroceryList> results = controller.filterAndSortLists(lists, "week");

    assertEquals(1, results.size());
    assertEquals("Weekly Groceries", results.get(0).getName());
  }

  @Test
  public void testFilterAndSortLists_multipleMatchesAlphabetical() {
    // Test that multiple lists match and are sorted alphabetically
    List<GroceryList> lists = new ArrayList<>();
    lists.add(new GroceryList("Vacation Shopping"));
    lists.add(new GroceryList("Birthday Party"));
    lists.add(new GroceryList("Office Supplies"));

    List<GroceryList> results = controller.filterAndSortLists(lists, "i");

    // Should match: Birthday Party, Office Supplies, Vacation Shopping (all contain 'i')
    assertEquals(3, results.size());

    // Results should be sorted alphabetically (case-insensitive)
    assertEquals("Birthday Party", results.get(0).getName());
    assertEquals("Office Supplies", results.get(1).getName());
    assertEquals("Vacation Shopping", results.get(2).getName());
  }

  @Test
  public void testFilterAndSortLists_noMatches() {
    // Test that non-matching search returns empty list
    List<GroceryList> lists = new ArrayList<>();
    lists.add(new GroceryList("Shopping List"));
    lists.add(new GroceryList("Groceries"));

    List<GroceryList> results = controller.filterAndSortLists(lists, "xyz");

    assertEquals(0, results.size());
  }

  @Test
  public void testFilterAndSortLists_emptySearchTerm() {
    // Test that empty/whitespace search returns all lists, sorted
    List<GroceryList> lists = new ArrayList<>();
    lists.add(new GroceryList("Zebra List"));
    lists.add(new GroceryList("Apple List"));
    lists.add(new GroceryList("Mango List"));

    List<GroceryList> results = controller.filterAndSortLists(lists, "   ");

    assertEquals(3, results.size());

    // All lists should be returned in alphabetical order
    assertEquals("Apple List", results.get(0).getName());
    assertEquals("Mango List", results.get(1).getName());
    assertEquals("Zebra List", results.get(2).getName());
  }

  @Test
  public void testFilterAndSortLists_whitespaceHandling() {
    // Test that whitespace in search term is trimmed
    List<GroceryList> lists = new ArrayList<>();
    lists.add(new GroceryList("Weekly Groceries"));
    lists.add(new GroceryList("Daily Essentials"));

    List<GroceryList> results = controller.filterAndSortLists(lists, "  week  ");

    assertEquals(1, results.size());
    assertEquals("Weekly Groceries", results.get(0).getName());
  }

  // ===== Hide Checked Items Helper Method Tests =====

  @Test
  void testShouldItemBeVisible_ShowingAll_UncheckedItem() {
    assertTrue(MainController.shouldItemBeVisible(false, false),
        "Unchecked item should be visible when showing all");
  }

  @Test
  void testShouldItemBeVisible_ShowingAll_CheckedItem() {
    assertTrue(MainController.shouldItemBeVisible(false, true),
        "Checked item should be visible when showing all");
  }

  @Test
  void testShouldItemBeVisible_Hiding_UncheckedItem() {
    assertTrue(MainController.shouldItemBeVisible(true, false),
        "Unchecked item should be visible when hiding checked items");
  }

  @Test
  void testShouldItemBeVisible_Hiding_CheckedItem() {
    assertFalse(MainController.shouldItemBeVisible(true, true),
        "Checked item should be hidden when hiding checked items");
  }

  @Test
  void testCountVisibleItems_ShowingAll() {
    List<GroceryItem> items = Arrays.asList(
        new GroceryItem("Item 1", "1", false),
        new GroceryItem("Item 2", "2", true),
        new GroceryItem("Item 3", "3", false)
    );

    assertEquals(3, MainController.countVisibleItems(items, false),
        "All 3 items should be visible when showing all");
  }

  @Test
  void testCountVisibleItems_Hiding() {
    List<GroceryItem> items = Arrays.asList(
        new GroceryItem("Item 1", "1", false),
        new GroceryItem("Item 2", "2", true),
        new GroceryItem("Item 3", "3", false)
    );

    assertEquals(2, MainController.countVisibleItems(items, true),
        "Only 2 unchecked items should be visible when hiding checked items");
  }

  @Test
  void testCountVisibleItems_EmptyList() {
    List<GroceryItem> items = Collections.emptyList();

    assertEquals(0, MainController.countVisibleItems(items, false),
        "Empty list should have 0 visible items");
    assertEquals(0, MainController.countVisibleItems(items, true),
        "Empty list should have 0 visible items when hiding");
  }

  @Test
  void testCountVisibleItems_AllChecked() {
    List<GroceryItem> items = Arrays.asList(
        new GroceryItem("Item 1", "1", true),
        new GroceryItem("Item 2", "2", true)
    );

    assertEquals(2, MainController.countVisibleItems(items, false),
        "All 2 items should be visible when showing all");
    assertEquals(0, MainController.countVisibleItems(items, true),
        "No items should be visible when all are checked and hiding");
  }

  @Test
  void testCountVisibleItems_AllUnchecked() {
    List<GroceryItem> items = Arrays.asList(
        new GroceryItem("Item 1", "1", false),
        new GroceryItem("Item 2", "2", false)
    );

    assertEquals(2, MainController.countVisibleItems(items, false),
        "All 2 items should be visible when showing all");
    assertEquals(2, MainController.countVisibleItems(items, true),
        "All 2 unchecked items should be visible when hiding");
  }
}
