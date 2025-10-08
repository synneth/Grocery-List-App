package no.ntnu.it1901.group12.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for GroceryItem validation and behavior.
 */
class GroceryItemTest {

  @Test
  void testConstructorWithValidName() {
    GroceryItem item = new GroceryItem("Milk");
    assertEquals("Milk", item.getName());
    assertEquals(null, item.getQuantity());
    assertFalse(item.isChecked());
  }

  @Test
  void testConstructorWithNameAndQuantity() {
    GroceryItem item = new GroceryItem("Milk", "2 liters");
    assertEquals("Milk", item.getName());
    assertEquals("2 liters", item.getQuantity());
    assertFalse(item.isChecked());
  }

  @Test
  void testConstructorWithAllFields() {
    GroceryItem item = new GroceryItem("Milk", "2 liters", true);
    assertEquals("Milk", item.getName());
    assertEquals("2 liters", item.getQuantity());
    assertTrue(item.isChecked());
  }

  @Test
  void testConstructorWithNullNameThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> {
      new GroceryItem(null);
    });
  }

  @Test
  void testConstructorWithEmptyNameThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> {
      new GroceryItem("");
    });
  }

  @Test
  void testConstructorWithWhitespaceNameThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> {
      new GroceryItem("   ");
    });
  }

  @Test
  void testConstructorWithNameExceeding80CharsThrowsException() {
    String longName = "a".repeat(81);
    assertThrows(IllegalArgumentException.class, () -> {
      new GroceryItem(longName);
    });
  }

  @Test
  void testConstructorWithNameExactly80CharsIsValid() {
    String maxName = "a".repeat(80);
    GroceryItem item = new GroceryItem(maxName);
    assertEquals(maxName, item.getName());
  }

  @Test
  void testSetNameWithValidName() {
    GroceryItem item = new GroceryItem("Milk");
    item.setName("Bread");
    assertEquals("Bread", item.getName());
  }

  @Test
  void testSetNameWithNullThrowsException() {
    GroceryItem item = new GroceryItem("Milk");
    assertThrows(IllegalArgumentException.class, () -> {
      item.setName(null);
    });
  }

  @Test
  void testSetNameWithEmptyThrowsException() {
    GroceryItem item = new GroceryItem("Milk");
    assertThrows(IllegalArgumentException.class, () -> {
      item.setName("");
    });
  }

  @Test
  void testSetNameWithNameExceeding80CharsThrowsException() {
    GroceryItem item = new GroceryItem("Milk");
    String longName = "a".repeat(81);
    assertThrows(IllegalArgumentException.class, () -> {
      item.setName(longName);
    });
  }

  @Test
  void testSetQuantity() {
    GroceryItem item = new GroceryItem("Milk");
    item.setQuantity("3 bottles");
    assertEquals("3 bottles", item.getQuantity());
  }

  @Test
  void testSetQuantityToNull() {
    GroceryItem item = new GroceryItem("Milk", "2 liters");
    item.setQuantity(null);
    assertEquals(null, item.getQuantity());
  }

  @Test
  void testSetChecked() {
    GroceryItem item = new GroceryItem("Milk");
    assertFalse(item.isChecked());
    item.setChecked(true);
    assertTrue(item.isChecked());
    item.setChecked(false);
    assertFalse(item.isChecked());
  }

  @Test
  void testMultipleItemsWithSameNameAreAllowed() {
    GroceryItem item1 = new GroceryItem("Milk");
    GroceryItem item2 = new GroceryItem("Milk");
    assertEquals(item1.getName(), item2.getName());
  }
}
