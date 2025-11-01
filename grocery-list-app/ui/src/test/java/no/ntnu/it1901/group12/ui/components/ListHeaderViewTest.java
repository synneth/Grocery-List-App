package no.ntnu.it1901.group12.ui.components;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javafx.embed.swing.JFXPanel;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for ListHeaderView menu functionality.
 */
public class ListHeaderViewTest {

  @BeforeAll
  public static void initJavaFx() {
    // Initialize JavaFX toolkit
    new JFXPanel();
  }

  @Test
  public void testSetOptionsMenuItems() {
    ListHeaderView header = new ListHeaderView("Groceries");
    MenuItem item1 = new MenuItem("Export");
    MenuItem item2 = new MenuItem("Theme");

    header.setOptionsMenuItems(item1, item2);

    MenuButton menuButton = (MenuButton) header.getChildren()
        .filtered(node -> node instanceof MenuButton)
        .get(0);

    assertEquals(2, menuButton.getItems().size());
  }

  @Test
  public void testSetMenuDisabled() {
    ListHeaderView header = new ListHeaderView("Groceries");
    MenuButton menuButton = (MenuButton) header.getChildren()
        .filtered(node -> node instanceof MenuButton)
        .get(0);

    header.setMenuDisabled(true);
    assertTrue(menuButton.isDisabled());

    header.setMenuDisabled(false);
    assertFalse(menuButton.isDisabled());
  }
}
