package no.ntnu.it1901.group12.ui;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

/**
 * Simple tests for FontAwesome icon constants.
 */
class FontAwesomeIconsTest {

  @Test
  void testEyeIconExists() {
    assertNotNull(FontAwesomeIcons.EYE, "EYE icon constant should not be null");
    assertFalse(FontAwesomeIcons.EYE.isEmpty(), "EYE icon constant should not be empty");
  }

  @Test
  void testEyeSlashIconExists() {
    assertNotNull(FontAwesomeIcons.EYE_SLASH, "EYE_SLASH icon constant should not be null");
    assertFalse(FontAwesomeIcons.EYE_SLASH.isEmpty(), "EYE_SLASH icon constant should not be empty");
  }
}
