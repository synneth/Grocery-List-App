package no.ntnu.it1901.group12.ui;

import javafx.scene.control.Label;
import javafx.scene.text.Font;

/**
 * Utility class for creating FontAwesome icons as JavaFX Labels.
 *
 * <p>This class provides methods to create icon labels using the FontAwesome font. Icons are
 * rendered as styled Labels that can be added to JavaFX layouts.
 *
 * <p>Icon unicode values are available as constants in {@link FontAwesomeIcons}.
 */
public class FontAwesomeIcon {

  private static final String FONT_PATH = "/fonts/Font Awesome 7 Free-Solid-900.otf";
  private static Font fontAwesome;

  /**
   * Creates a FontAwesome icon as a styled Label.
   *
   * <p>The icon is rendered using the FontAwesome font at the specified size. The returned Label
   * can be styled further using CSS classes or inline styles.
   *
   * @param unicode the unicode character for the icon (e.g., "\uf0fe" for plus-list)
   * @param size the font size in pixels
   * @return a Label containing the FontAwesome icon
   * @throws IllegalArgumentException if unicode is null or empty
   */
  public static Label createIcon(String unicode, double size) {
    if (unicode == null || unicode.trim().isEmpty()) {
      throw new IllegalArgumentException("Icon unicode cannot be null or empty");
    }

    if (fontAwesome == null) {
      loadFont();
    }

    Label icon = new Label(unicode);
    icon.setFont(Font.font(fontAwesome.getFamily(), size));
    icon.getStyleClass().add("icon");
    return icon;
  }

  /**
   * Creates a FontAwesome icon with default size (16px).
   *
   * @param unicode the unicode character for the icon
   * @return a Label containing the FontAwesome icon
   * @throws IllegalArgumentException if unicode is null or empty
   */
  public static Label createIcon(String unicode) {
    return createIcon(unicode, 16.0);
  }

  /**
   * Loads the FontAwesome font from resources.
   *
   * @throws RuntimeException if the font file cannot be loaded
   */
  private static void loadFont() {
    try {
      fontAwesome = Font.loadFont(
          FontAwesomeIcon.class.getResourceAsStream(FONT_PATH), 16);
      if (fontAwesome == null) {
        throw new RuntimeException("Failed to load FontAwesome font from: " + FONT_PATH);
      }
    } catch (Exception e) {
      throw new RuntimeException("Error loading FontAwesome font: " + e.getMessage(), e);
    }
  }
}
