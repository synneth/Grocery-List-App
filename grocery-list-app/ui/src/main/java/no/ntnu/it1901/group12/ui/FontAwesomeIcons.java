package no.ntnu.it1901.group12.ui;

/**
 * Constants for FontAwesome icon unicode values.
 *
 * <p>This class provides string constants for all FontAwesome icons used in the application.
 * Use these constants with {@link FontAwesomeIcon#createIcon(String)} to render icons.
 *
 * <p>Example usage:
 * <pre>
 * Label icon = FontAwesomeIcon.createIcon(FontAwesomeIcons.PLUS_LIST, 20.0);
 * </pre>
 */
public final class FontAwesomeIcons {

  /** Plus-list icon (add item to list). */
  public static final String PLUS_LIST = "\uf0fe";

  /** Trash-can icon (delete). */
  public static final String TRASH_CAN = "\uf2ed";

  /** Edit icon (edit/rename). */
  public static final String EDIT = "\uf044";

  /** Folder icon (group). */
  public static final String FOLDER = "\uf07b";

  /** List icon (shopping list). */
  public static final String LIST = "\uf03a";

  /** Chevron-down icon (expanded state). */
  public static final String CHEVRON_DOWN = "\uf078";

  /** Chevron-right icon (collapsed state). */
  public static final String CHEVRON_RIGHT = "\uf054";

  /** Move-list icon (move to group). */
  public static final String MOVE_LIST = "\uf160";

  /** Plus-folder icon (create new group). */
  public static final String PLUS_FOLDER = "\uf65e";

  /** Ungroup icon (remove group, keep lists). */
  public static final String UNGROUP = "\uf248";

  /** Circle-plus icon (add). */
  public static final String CIRCLE_PLUS = "\uf055";

  /** Circle-minus icon (remove). */
  public static final String CIRCLE_MINUS = "\uf056";

  /** Circle icon (unchecked state). */
  public static final String CIRCLE = "\uf111";

  /** Circle-check icon (checked state). */
  public static final String CIRCLE_CHECK = "\uf058";

  /** Check icon (confirm). */
  public static final String CHECK = "\uf00c";

  /** Cancel icon (cancel/close). */
  public static final String CANCEL = "\uf00d";

  /** More options icon (three-dot menu). */
  public static final String MORE_OPTIONS = "\uf141";

  /** Eye icon (show checked items). */
  public static final String EYE = "\uf06e";

  /** Eye-slash icon (hide checked items). */
  public static final String EYE_SLASH = "\uf070";

  /** File-export icon (export list). */
  public static final String FILE_EXPORT = "\uf56e";

  private FontAwesomeIcons() {
    // Prevent instantiation
  }
}
