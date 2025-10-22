package no.ntnu.it1901.group12.ui.components;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import no.ntnu.it1901.group12.ui.FontAwesomeIcon;
import no.ntnu.it1901.group12.ui.FontAwesomeIcons;
import no.ntnu.it1901.group12.ui.viewmodel.GroceryItemViewModel;

// ===== AI-GENERATED START =====
/**
 * <p>This component was created through iterative collaboration with Claude Code,
 * refining the layout and styling through back-and-forth discussion.
 * 
 * Edit panel component for adding and editing grocery items.
 *
 * <p>This panel slides in from the right side of the screen and provides a form for editing item
 * details. It uses the MVVM pattern by binding form fields to a GroceryItemViewModel, enabling
 * live editing where changes are immediately reflected in the domain model and persisted.
 *
 * <p>The panel displays:
 * <ul>
 *   <li>Title: "Edit item" (used for both adding and editing)
 *   <li>Name field: Text input bound to item name
 *   <li>Quantity field: Optional text input for item quantity
 *   <li>Purchased checkbox: Icon-only checkbox (circle/circle-check)
 *   <li>Action bar: Chevron-right icon (close) and trash icon (delete)
 * </ul>
 
 */
public class EditPanelView extends VBox {

  private GroceryItemViewModel viewModel;
  private TextField nameField;
  private TextField quantityField;
  private Label purchasedIcon;
  private Label chevronIcon;
  private Label trashIcon;
  private ChangeListener<Boolean> checkedListener;

  /**
   * Creates a new edit panel for the given item ViewModel.
   *
   * @param viewModel the ViewModel wrapping the item to edit
   * @throws IllegalArgumentException if viewModel is null
   */
  @SuppressFBWarnings(
      value = {"EI_EXPOSE_REP2", "MC_OVERRIDABLE_METHOD_CALL_IN_CONSTRUCTOR"},
      justification = "ViewModel is intentionally stored for MVVM pattern.")
  public EditPanelView(GroceryItemViewModel viewModel) {
    if (viewModel == null) {
      throw new IllegalArgumentException("ViewModel cannot be null");
    }

    this.viewModel = viewModel;

    // Create form components
    Label titleLabel = createTitleLabel();
    nameField = createNameField();
    quantityField = createQuantityField();
    HBox purchasedRow = createPurchasedRow();
    HBox actionBar = createActionBar();

    // Build layout
    getChildren().addAll(titleLabel, nameField, quantityField, purchasedRow, actionBar);

    // Setup layout properties
    setupLayout();

    // Bind fields to ViewModel
    setupBindings();

    // Apply styling
    setupStyling();
  }

  /**
   * Creates the title label for the panel.
   *
   * @return the title label
   */
  private Label createTitleLabel() {
    Label title = new Label("Edit item");
    title.setStyle(
        "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #202020;"
    );
    return title;
  }

  /**
   * Creates the name input field.
   *
   * @return the name TextField
   */
  private TextField createNameField() {
    TextField field = new TextField();
    field.setPromptText("Item name");
    field.setStyle(
        "-fx-background-color: #ffffff; "
            + "-fx-border-color: #d0d0d0; "
            + "-fx-border-radius: 4px; "
            + "-fx-background-radius: 4px; "
            + "-fx-padding: 8px; "
            + "-fx-font-size: 14px;"
    );
    return field;
  }

  /**
   * Creates the quantity input field.
   *
   * @return the quantity TextField
   */
  private TextField createQuantityField() {
    TextField field = new TextField();
    field.setPromptText("e.g., 2, 1kg, 3 bottles");
    field.setStyle(
        "-fx-background-color: #ffffff; "
            + "-fx-border-color: #d0d0d0; "
            + "-fx-border-radius: 4px; "
            + "-fx-background-radius: 4px; "
            + "-fx-padding: 8px; "
            + "-fx-font-size: 14px;"
    );
    return field;
  }

  /**
   * Creates the purchased checkbox row.
   *
   * @return HBox containing label and icon
   */
  private HBox createPurchasedRow() {
    Label label = new Label("Purchased:");
    label.setStyle("-fx-font-size: 14px; -fx-text-fill: #404040;");

    purchasedIcon = FontAwesomeIcon.createIcon(
        viewModel.isChecked() ? FontAwesomeIcons.CIRCLE_CHECK : FontAwesomeIcons.CIRCLE,
        18.0
    );
    purchasedIcon.setStyle("-fx-text-fill: #606060; -fx-cursor: hand;");

    // Make icon clickable to toggle purchased state
    purchasedIcon.setOnMouseClicked(event -> togglePurchased());

    HBox row = new HBox(12, label, purchasedIcon);
    row.setAlignment(Pos.CENTER_LEFT);
    return row;
  }

  /**
   * Creates the bottom action bar with chevron and trash icons.
   *
   * @return HBox containing the action icons
   */
  private HBox createActionBar() {
    // Chevron-right icon (close panel)
    chevronIcon = FontAwesomeIcon.createIcon(FontAwesomeIcons.CHEVRON_RIGHT, 18.0);
    chevronIcon.setStyle("-fx-text-fill: #606060; -fx-cursor: hand;");

    // Spacer to push trash icon to the right
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    // Trash icon (delete item)
    trashIcon = FontAwesomeIcon.createIcon(FontAwesomeIcons.TRASH_CAN, 18.0);
    trashIcon.setStyle("-fx-text-fill: #606060; -fx-cursor: hand;");

    HBox actionBar = new HBox(12, chevronIcon, spacer, trashIcon);
    actionBar.setAlignment(Pos.CENTER_LEFT);
    actionBar.setPadding(new Insets(16, 0, 0, 0));
    return actionBar;
  }

  /**
   * Sets up the layout properties for the panel.
   */
  private void setupLayout() {
    setSpacing(16);
    setPadding(new Insets(24));
    setPrefWidth(320);
    setMinWidth(320);
    setMaxWidth(320);
  }

  /**
   * Binds the form fields to the ViewModel properties.
   *
   * <p>This enables bidirectional data binding where changes in the UI update the ViewModel (and
   * thus the domain model), and changes in the ViewModel update the UI.
   */
  private void setupBindings() {
    // Bidirectional binding for name and quantity
    nameField.textProperty().bindBidirectional(viewModel.nameProperty());
    quantityField.textProperty().bindBidirectional(viewModel.quantityProperty());

    // Listen to checked property changes to update icon (store listener for unbinding)
    checkedListener = (observable, oldValue, newValue) -> {
      updatePurchasedIcon();
    };
    viewModel.checkedProperty().addListener(checkedListener);

    // Select all text in name field when panel opens
    nameField.selectAll();
    nameField.requestFocus();
  }

  /**
   * Applies styling to the panel.
   */
  private void setupStyling() {
    setStyle(
        "-fx-background-color: #ffffff; "
            + "-fx-border-color: #d0d0d0; "
            + "-fx-border-width: 0 0 0 1px; "
            + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, -2, 0);"
    );
  }

  /**
   * Toggles the purchased state of the item.
   */
  private void togglePurchased() {
    viewModel.checkedProperty().set(!viewModel.isChecked());
  }

  /**
   * Updates the purchased icon based on the current checked state.
   */
  private void updatePurchasedIcon() {
    purchasedIcon.setText(
        viewModel.isChecked() ? FontAwesomeIcons.CIRCLE_CHECK : FontAwesomeIcons.CIRCLE
    );
  }

  /**
   * Returns the chevron icon for attaching click handlers.
   *
   * @return the chevron Label
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "Icon labels are intentionally exposed for parent component to attach handlers")
  public Label getChevronIcon() {
    return chevronIcon;
  }

  /**
   * Returns the trash icon for attaching click handlers.
   *
   * @return the trash Label
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "Icon labels are intentionally exposed for parent component to attach handlers")
  public Label getTrashIcon() {
    return trashIcon;
  }

  /**
   * Returns the ViewModel for this panel.
   *
   * @return the GroceryItemViewModel
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "ViewModel is intentionally exposed for MVVM pattern")
  public GroceryItemViewModel getViewModel() {
    return viewModel;
  }

  /**
   * Shows the panel with a slide-in animation from the right.
   *
   * <p>The panel slides in over 200ms using an ease-in-out interpolator. The panel should be
   * positioned off-screen (translateX = 320) before calling this method.
   */
  public void show() {
    TranslateTransition transition = new TranslateTransition(Duration.millis(200), this);
    transition.setFromX(320);  // Off-screen right
    transition.setToX(0);      // On-screen
    transition.setInterpolator(Interpolator.EASE_BOTH);
    transition.play();

    // Focus name field after animation completes
    transition.setOnFinished(event -> {
      nameField.requestFocus();
      nameField.selectAll();
    });
  }

/**
 * Hides the panel with a slide-out animation to the right.
 *
 * <p>The panel slides out over 200ms using an ease-in-out interpolator. After the animation
 * completes, the panel's translateX will be 320 (off-screen).
 */
  public void hide() {
    TranslateTransition transition = new TranslateTransition(Duration.millis(200), this);
    transition.setFromX(0);    // On-screen
    transition.setToX(320);    // Off-screen right
    transition.setInterpolator(Interpolator.EASE_BOTH);
    transition.play();
  }
  // ===== AI-GENERATED END =====

    /**
   * Swaps the ViewModel for this panel, allowing instant switching between items.
   *
   * <p>This method unbinds from the old ViewModel, switches to the new one, and re-binds all
   * form fields. This enables instant item switching without recreating the panel component.
   *
   * @param newViewModel the new ViewModel to bind to
   * @throws IllegalArgumentException if newViewModel is null
   */
  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "ViewModel is intentionally stored for MVVM pattern")
  public void setViewModel(GroceryItemViewModel newViewModel) {
    if (newViewModel == null) {
      throw new IllegalArgumentException("ViewModel cannot be null");
    }

    // Unbind from old ViewModel
    nameField.textProperty().unbindBidirectional(viewModel.nameProperty());
    quantityField.textProperty().unbindBidirectional(viewModel.quantityProperty());
    viewModel.checkedProperty().removeListener(checkedListener);

    // Switch to new ViewModel
    this.viewModel = newViewModel;

    // Re-bind to new ViewModel
    setupBindings();

    // Update purchased icon immediately to reflect new item's state
    updatePurchasedIcon();
  }
}

