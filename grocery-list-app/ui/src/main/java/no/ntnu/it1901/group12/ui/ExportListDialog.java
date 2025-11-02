package no.ntnu.it1901.group12.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import no.ntnu.it1901.group12.core.model.GroceryList;

// ===== AI-GENERATED START =====
/**
 *
 * <p>This button creation and styling was developed through iterative collaboration
 * with Claude Code, refining the layout and styling through back-and-forth discussion.
 */


/**
 * Dialog for exporting a grocery list as formatted plain text.
 *
 * <p>Displays the list in a read-only text preview with a "Copy to Clipboard"
 * button. Provides visual feedback when text is copied successfully.
 */
public class ExportListDialog {

  private final Stage stage;
  private final Button copyButton;
  private static final String COPY_BUTTON_TEXT = "Copy to Clipboard";
  private static final String COPIED_BUTTON_TEXT = "Copied!";

  // Button style constants
  private static final String BUTTON_STYLE_PRIMARY =
      "-fx-background-color: white; "
      + "-fx-border-color: #d0d0d0; "
      + "-fx-border-radius: 4; "
      + "-fx-background-radius: 4; "
      + "-fx-padding: 8 16; "
      + "-fx-cursor: hand; "
      + "-fx-font-size: 14px;";

  private static final String BUTTON_STYLE_PRIMARY_HOVER =
      "-fx-background-color: #f5f5f5; "
      + "-fx-border-color: #b0b0b0; "
      + "-fx-border-radius: 4; "
      + "-fx-background-radius: 4; "
      + "-fx-padding: 8 16; "
      + "-fx-cursor: hand; "
      + "-fx-font-size: 14px;";

  /**
   * Creates a new export dialog for the specified grocery list.
   *
   * @param owner the owner window for this modal dialog
   * @param list the grocery list to export
   * @throws IllegalArgumentException if list is null
   */
  public ExportListDialog(Stage owner, GroceryList list) {
    if (list == null) {
      throw new IllegalArgumentException("List cannot be null");
    }

    stage = new Stage();
    stage.initModality(Modality.APPLICATION_MODAL);
    stage.initOwner(owner);
    stage.setTitle("Export List");
    stage.setResizable(false);

    // Format the list text
    String formattedText = GroceryListTextFormatter.format(list);

    // Create text preview area
    TextArea textArea = new TextArea(formattedText);
    textArea.setEditable(false);
    textArea.setWrapText(true);
    textArea.setPrefWidth(400);
    textArea.setPrefHeight(300);
    textArea.setStyle(
        "-fx-control-inner-background: #fafafa; "
        + "-fx-font-family: 'Courier New', monospace; "
        + "-fx-font-size: 13px; "
        + "-fx-border-color: #d0d0d0; "
        + "-fx-border-radius: 4; "
        + "-fx-background-radius: 4;");

    // Create copy button
    copyButton = new Button(COPY_BUTTON_TEXT);
    copyButton.setStyle(BUTTON_STYLE_PRIMARY);
    copyButton.setOnMouseEntered(e -> copyButton.setStyle(BUTTON_STYLE_PRIMARY_HOVER));
    copyButton.setOnMouseExited(e -> copyButton.setStyle(BUTTON_STYLE_PRIMARY));
    copyButton.setOnAction(e -> handleCopyToClipboard(formattedText));

    // Create close button
    Button closeButton = new Button("Close");
    closeButton.setStyle(BUTTON_STYLE_PRIMARY);
    closeButton.setOnMouseEntered(e -> closeButton.setStyle(BUTTON_STYLE_PRIMARY_HOVER));
    closeButton.setOnMouseExited(e -> closeButton.setStyle(BUTTON_STYLE_PRIMARY));
    closeButton.setOnAction(e -> stage.close());

    // Button container
    HBox buttonBox = new HBox(10);
    buttonBox.setAlignment(Pos.CENTER_RIGHT);
    buttonBox.getChildren().addAll(copyButton, closeButton);

    // Main layout
    VBox layout = new VBox(15);
    layout.setPadding(new Insets(20));
    layout.getChildren().addAll(
        createHeaderLabel(list.getName()),
        textArea,
        buttonBox
    );

    VBox.setVgrow(textArea, Priority.ALWAYS);

    Scene scene = new Scene(layout);
    stage.setScene(scene);
  }

  /**
   * Creates the header label showing the list name.
   *
   * @param listName the name of the list being exported
   * @return the configured label
   */
  private Label createHeaderLabel(String listName) {
    Label header = new Label("Export: " + listName);
    header.setStyle(
        "-fx-font-size: 16px; "
        + "-fx-font-weight: bold; "
        + "-fx-text-fill: #202020;");
    return header;
  }

  // ===== AI-GENERATED END =====

  /**
   * Handles copying the formatted text to the system clipboard.
   *
   * @param text the text to copy
   */
  private void handleCopyToClipboard(String text) {
    ClipboardContent content = new ClipboardContent();
    content.putString(text);
    Clipboard.getSystemClipboard().setContent(content);

    // Visual feedback: change button text briefly
    copyButton.setText(COPIED_BUTTON_TEXT);

    // Reset button text after 2 seconds
    new Thread(() -> {
      try {
        Thread.sleep(2000);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
      // Use Platform.runLater to update UI from background thread
      javafx.application.Platform.runLater(() -> copyButton.setText(COPY_BUTTON_TEXT));
    }).start();
  }

  /**
   * Shows the dialog and waits for it to be closed.
   */
  public void showAndWait() {
    stage.showAndWait();
  }
}
