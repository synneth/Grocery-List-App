package no.ntnu.it1901.group12.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for GroceryList validation and behavior.
 */
class GroceryListTest {

  private GroceryItem item1;
  private GroceryItem item2;

  @BeforeEach
  void setUp() {
    item1 = new GroceryItem("Milk");
    item2 = new GroceryItem("Bread");
  }

  @Test
  void testConstructorWithValidName() {
    GroceryList list = new GroceryList("Shopping List");
    assertEquals("Shopping List", list.getName());
    assertEquals(0, list.getItemCount());
    assertTrue(list.getItems().isEmpty());
  }

  @Test
  void testConstructorWithNullNameThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> {
      new GroceryList(null);
    });
  }

  @Test
  void testConstructorWithEmptyNameThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> {
      new GroceryList("");
    });
  }

  @Test
  void testConstructorWithWhitespaceNameThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> {
      new GroceryList("   ");
    });
  }

  @Test
  void testConstructorWithNameExceeding40CharsThrowsException() {
    String longName = "a".repeat(41);
    assertThrows(IllegalArgumentException.class, () -> {
      new GroceryList(longName);
    });
  }

  @Test
  void testConstructorWithNameExactly40CharsIsValid() {
    String maxName = "a".repeat(40);
    GroceryList list = new GroceryList(maxName);
    assertEquals(maxName, list.getName());
  }

  @Test
  void testSetNameWithValidName() {
    GroceryList list = new GroceryList("Old Name");
    list.setName("New Name");
    assertEquals("New Name", list.getName());
  }

  @Test
  void testSetNameWithNullThrowsException() {
    GroceryList list = new GroceryList("Shopping List");
    assertThrows(IllegalArgumentException.class, () -> {
      list.setName(null);
    });
  }

  @Test
  void testSetNameWithEmptyThrowsException() {
    GroceryList list = new GroceryList("Shopping List");
    assertThrows(IllegalArgumentException.class, () -> {
      list.setName("");
    });
  }

  @Test
  void testSetNameWithNameExceeding40CharsThrowsException() {
    GroceryList list = new GroceryList("Shopping List");
    String longName = "a".repeat(41);
    assertThrows(IllegalArgumentException.class, () -> {
      list.setName(longName);
    });
  }

  @Test
  void testAddItem() {
    GroceryList list = new GroceryList("Shopping List");
    list.addItem(item1);
    assertEquals(1, list.getItemCount());
    assertTrue(list.getItems().contains(item1));
  }

  @Test
  void testAddMultipleItems() {
    GroceryList list = new GroceryList("Shopping List");
    list.addItem(item1);
    list.addItem(item2);
    assertEquals(2, list.getItemCount());
    assertEquals(item1, list.getItems().get(0));
    assertEquals(item2, list.getItems().get(1));
  }

  @Test
  void testAddNullItemThrowsException() {
    GroceryList list = new GroceryList("Shopping List");
    assertThrows(IllegalArgumentException.class, () -> {
      list.addItem(null);
    });
  }

  @Test
  void testAddItemBeyond500LimitThrowsException() {
    GroceryList list = new GroceryList("Shopping List");
    for (int i = 0; i < 500; i++) {
      list.addItem(new GroceryItem("Item " + i));
    }
    assertEquals(500, list.getItemCount());
    assertThrows(IllegalStateException.class, () -> {
      list.addItem(new GroceryItem("Item 501"));
    });
  }

  @Test
  void testRemoveItem() {
    GroceryList list = new GroceryList("Shopping List");
    list.addItem(item1);
    list.addItem(item2);
    assertTrue(list.removeItem(item1));
    assertEquals(1, list.getItemCount());
    assertFalse(list.getItems().contains(item1));
    assertTrue(list.getItems().contains(item2));
  }

  @Test
  void testRemoveNonExistentItemReturnsFalse() {
    GroceryList list = new GroceryList("Shopping List");
    list.addItem(item1);
    GroceryItem item3 = new GroceryItem("Eggs");
    assertFalse(list.removeItem(item3));
    assertEquals(1, list.getItemCount());
  }

  @Test
  void testGetItemsReturnsUnmodifiableList() {
    GroceryList list = new GroceryList("Shopping List");
    list.addItem(item1);
    assertThrows(UnsupportedOperationException.class, () -> {
      list.getItems().add(item2);
    });
  }

  @Test
  void testClear() {
    GroceryList list = new GroceryList("Shopping List");
    list.addItem(item1);
    list.addItem(item2);
    assertEquals(2, list.getItemCount());
    list.clear();
    assertEquals(0, list.getItemCount());
    assertTrue(list.getItems().isEmpty());
  }

  @Test
  void testItemsAreOrderedByInsertion() {
    GroceryList list = new GroceryList("Shopping List");
    GroceryItem item3 = new GroceryItem("Eggs");
    list.addItem(item1);
    list.addItem(item2);
    list.addItem(item3);
    assertEquals(item1, list.getItems().get(0));
    assertEquals(item2, list.getItems().get(1));
    assertEquals(item3, list.getItems().get(2));
  }
}
