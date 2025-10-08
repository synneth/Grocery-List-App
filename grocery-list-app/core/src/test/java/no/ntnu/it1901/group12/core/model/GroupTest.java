package no.ntnu.it1901.group12.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for Group validation and behavior.
 */
class GroupTest {

  private GroceryList list1;
  private GroceryList list2;

  @BeforeEach
  void setUp() {
    list1 = new GroceryList("Shopping List");
    list2 = new GroceryList("Weekly List");
  }

  @Test
  void testConstructorWithValidName() {
    Group group = new Group("Groceries");
    assertEquals("Groceries", group.getName());
    assertEquals(0, group.getListCount());
    assertTrue(group.getLists().isEmpty());
    assertTrue(group.isEmpty());
  }

  @Test
  void testConstructorWithNullNameThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> {
      new Group(null);
    });
  }

  @Test
  void testConstructorWithEmptyNameThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> {
      new Group("");
    });
  }

  @Test
  void testConstructorWithWhitespaceNameThrowsException() {
    assertThrows(IllegalArgumentException.class, () -> {
      new Group("   ");
    });
  }

  @Test
  void testConstructorWithNameExceeding40CharsThrowsException() {
    String longName = "a".repeat(41);
    assertThrows(IllegalArgumentException.class, () -> {
      new Group(longName);
    });
  }

  @Test
  void testConstructorWithNameExactly40CharsIsValid() {
    String maxName = "a".repeat(40);
    Group group = new Group(maxName);
    assertEquals(maxName, group.getName());
  }

  @Test
  void testSetNameWithValidName() {
    Group group = new Group("Old Name");
    group.setName("New Name");
    assertEquals("New Name", group.getName());
  }

  @Test
  void testSetNameWithNullThrowsException() {
    Group group = new Group("Groceries");
    assertThrows(IllegalArgumentException.class, () -> {
      group.setName(null);
    });
  }

  @Test
  void testSetNameWithEmptyThrowsException() {
    Group group = new Group("Groceries");
    assertThrows(IllegalArgumentException.class, () -> {
      group.setName("");
    });
  }

  @Test
  void testSetNameWithNameExceeding40CharsThrowsException() {
    Group group = new Group("Groceries");
    String longName = "a".repeat(41);
    assertThrows(IllegalArgumentException.class, () -> {
      group.setName(longName);
    });
  }

  @Test
  void testAddList() {
    Group group = new Group("Groceries");
    group.addList(list1);
    assertEquals(1, group.getListCount());
    assertTrue(group.getLists().contains(list1));
    assertFalse(group.isEmpty());
  }

  @Test
  void testAddMultipleLists() {
    Group group = new Group("Groceries");
    group.addList(list1);
    group.addList(list2);
    assertEquals(2, group.getListCount());
    assertEquals(list1, group.getLists().get(0));
    assertEquals(list2, group.getLists().get(1));
  }

  @Test
  void testAddNullListThrowsException() {
    Group group = new Group("Groceries");
    assertThrows(IllegalArgumentException.class, () -> {
      group.addList(null);
    });
  }

  @Test
  void testAddListBeyond50LimitThrowsException() {
    Group group = new Group("Groceries");
    for (int i = 0; i < 50; i++) {
      group.addList(new GroceryList("List " + i));
    }
    assertEquals(50, group.getListCount());
    assertThrows(IllegalStateException.class, () -> {
      group.addList(new GroceryList("List 51"));
    });
  }

  @Test
  void testRemoveList() {
    Group group = new Group("Groceries");
    group.addList(list1);
    group.addList(list2);
    assertTrue(group.removeList(list1));
    assertEquals(1, group.getListCount());
    assertFalse(group.getLists().contains(list1));
    assertTrue(group.getLists().contains(list2));
  }

  @Test
  void testRemoveNonExistentListReturnsFalse() {
    Group group = new Group("Groceries");
    group.addList(list1);
    GroceryList list3 = new GroceryList("Another List");
    assertFalse(group.removeList(list3));
    assertEquals(1, group.getListCount());
  }

  @Test
  void testGetListsReturnsUnmodifiableList() {
    Group group = new Group("Groceries");
    group.addList(list1);
    assertThrows(UnsupportedOperationException.class, () -> {
      group.getLists().add(list2);
    });
  }

  @Test
  void testIsEmpty() {
    Group group = new Group("Groceries");
    assertTrue(group.isEmpty());
    group.addList(list1);
    assertFalse(group.isEmpty());
    group.removeList(list1);
    assertTrue(group.isEmpty());
  }

  @Test
  void testClear() {
    Group group = new Group("Groceries");
    group.addList(list1);
    group.addList(list2);
    assertEquals(2, group.getListCount());
    group.clear();
    assertEquals(0, group.getListCount());
    assertTrue(group.getLists().isEmpty());
    assertTrue(group.isEmpty());
  }

  @Test
  void testListsAreOrderedByInsertion() {
    Group group = new Group("Groceries");
    GroceryList list3 = new GroceryList("Third List");
    group.addList(list1);
    group.addList(list2);
    group.addList(list3);
    assertEquals(list1, group.getLists().get(0));
    assertEquals(list2, group.getLists().get(1));
    assertEquals(list3, group.getLists().get(2));
  }
}
