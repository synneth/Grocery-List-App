package no.ntnu.it1901.group12.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import no.ntnu.it1901.group12.core.model.GroceryItem;
import no.ntnu.it1901.group12.core.model.GroceryList;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for GroceryListTextFormatter.
 */
class GroceryListTextFormatterTest {

  @Test
  void format_WithNullList_ThrowsIllegalArgumentException() {
    assertThrows(IllegalArgumentException.class, () -> {
      GroceryListTextFormatter.format(null);
    });
  }

  @Test
  void format_WithEmptyList_ReturnsListNameOnly() {
    GroceryList list = new GroceryList("Shopping List");

    String result = GroceryListTextFormatter.format(list);

    assertEquals("Shopping List\n\n", result);
  }

  @Test
  void format_WithUncheckedItem_UsesUncheckedCheckbox() {
    GroceryList list = new GroceryList("Shopping List");
    list.addItem(new GroceryItem("Milk"));

    String result = GroceryListTextFormatter.format(list);

    assertTrue(result.contains("☐ Milk"));
  }

  @Test
  void format_WithCheckedItem_UsesCheckedCheckbox() {
    GroceryList list = new GroceryList("Shopping List");
    GroceryItem item = new GroceryItem("Bread");
    item.setChecked(true);
    list.addItem(item);

    String result = GroceryListTextFormatter.format(list);

    assertTrue(result.contains("☑ Bread"));
  }

  @Test
  void format_WithQuantity_ShowsQuantityInParentheses() {
    GroceryList list = new GroceryList("Shopping List");
    GroceryItem item = new GroceryItem("Eggs", "12");
    list.addItem(item);

    String result = GroceryListTextFormatter.format(list);

    assertTrue(result.contains("☐ Eggs (12)"));
  }

  @Test
  void format_WithoutQuantity_ShowsNoParentheses() {
    GroceryList list = new GroceryList("Shopping List");
    list.addItem(new GroceryItem("Butter"));

    String result = GroceryListTextFormatter.format(list);

    assertTrue(result.contains("☐ Butter\n"));
    assertTrue(!result.contains("()"));
  }

  @Test
  void format_WithMultipleItems_FormatsAllItems() {
    GroceryList list = new GroceryList("Weekly Shopping");
    list.addItem(new GroceryItem("Milk", "2L"));
    GroceryItem bread = new GroceryItem("Bread");
    bread.setChecked(true);
    list.addItem(bread);
    list.addItem(new GroceryItem("Eggs", "12"));

    String result = GroceryListTextFormatter.format(list);

    assertTrue(result.contains("Weekly Shopping"));
    assertTrue(result.contains("☐ Milk (2L)"));
    assertTrue(result.contains("☑ Bread"));
    assertTrue(result.contains("☐ Eggs (12)"));
  }
}
