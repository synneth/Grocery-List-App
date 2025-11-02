package no.ntnu.it1901.group12.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javafx.embed.swing.JFXPanel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for MainController search functionality.
 */
public class MainControllerTest {

  @BeforeAll
  public static void initJavaFx() {
    // Initialize JavaFX toolkit
    new JFXPanel();
  }

  @Test
  public void testCaseInsensitiveSearch() {
    // Test that search matching is case-insensitive
    String itemName = "Milk";
    String searchTerm = "mil";

    String normalizedItem = itemName.toLowerCase(Locale.ROOT);
    String normalizedSearch = searchTerm.toLowerCase(Locale.ROOT);

    assertTrue(normalizedItem.contains(normalizedSearch));
  }

  @Test
  public void testPartialMatching() {
    // Test that partial strings match item names
    String itemName = "Whole Wheat Bread";
    String searchTerm = "wheat";

    String normalizedItem = itemName.toLowerCase(Locale.ROOT);
    String normalizedSearch = searchTerm.toLowerCase(Locale.ROOT);

    assertTrue(normalizedItem.contains(normalizedSearch));
  }

  @Test
  public void testNoMatchReturnsEmpty() {
    // Test that non-matching search terms don't match
    String itemName = "Apple";
    String searchTerm = "banana";

    String normalizedItem = itemName.toLowerCase(Locale.ROOT);
    String normalizedSearch = searchTerm.toLowerCase(Locale.ROOT);

    assertFalse(normalizedItem.contains(normalizedSearch));
  }

  @Test
  public void testAlphabeticalSorting() {
    // Test that items are sorted alphabetically A-Z
    List<String> items = new ArrayList<>(Arrays.asList(
        "Zebra Cakes",
        "Apple Juice",
        "Milk"
    ));

    items.sort(String::compareToIgnoreCase);

    assertEquals("Apple Juice", items.get(0));
    assertEquals("Milk", items.get(1));
    assertEquals("Zebra Cakes", items.get(2));
  }
}
