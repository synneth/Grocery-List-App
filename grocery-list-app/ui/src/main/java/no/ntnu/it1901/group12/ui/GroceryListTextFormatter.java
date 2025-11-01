package no.ntnu.it1901.group12.ui;

import no.ntnu.it1901.group12.core.model.GroceryItem;
import no.ntnu.it1901.group12.core.model.GroceryList;

/**
 * Utility class for formatting GroceryList objects as plain text.
 *
 * <p>Converts a grocery list into a human-readable text format.
 
 */
public final class GroceryListTextFormatter {

  // Unicode checkboxes
  private static final String UNCHECKED_BOX = "☐";
  private static final String CHECKED_BOX = "☑";

  /**
   * Private constructor to prevent instantiation of utility class.
   */
  private GroceryListTextFormatter() {
    throw new UnsupportedOperationException("Utility class cannot be instantiated");
  }

  /**
   * Formats a grocery list as plain text.
   *
   * <p>The output format includes:
   * <ul>
   *   <li>List name as header
   *   <li>Empty line separator
   *   <li>Each item with checkbox 
   *   <li>Item name and optional quantity in parentheses
   * </ul>
   *
   * @param list the grocery list to format
   * @return formatted text representation of the list
   * @throws IllegalArgumentException if list is null
   */
  public static String format(GroceryList list) {
    if (list == null) {
      throw new IllegalArgumentException("List cannot be null");
    }

    StringBuilder sb = new StringBuilder();

    // Add list name as header
    sb.append(list.getName()).append("\n\n");

    // Add each item with checkbox
    for (GroceryItem item : list.getItems()) {
      String checkbox = item.isChecked() ? CHECKED_BOX : UNCHECKED_BOX;
      sb.append(checkbox).append(" ").append(item.getName());

      // Add quantity if present
      if (item.getQuantity() != null && !item.getQuantity().trim().isEmpty()) {
        sb.append(" (").append(item.getQuantity()).append(")");
      }

      sb.append("\n");
    }

    return sb.toString();
  }
}
