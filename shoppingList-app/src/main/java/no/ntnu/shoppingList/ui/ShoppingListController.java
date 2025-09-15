package no.ntnu.shoppingList.ui;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.GridPane;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.util.Callback;
import javafx.util.converter.DoubleStringConverter;
import javafx.util.converter.IntegerStringConverter;
import no.ntnu.shoppingList.model.Item;
import no.ntnu.shoppingList.model.ShoppingList;
import no.ntnu.shoppingList.persistence.JsonShoppingListPersistence;
import no.ntnu.shoppingList.persistence.PersistenceException;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class ShoppingListController {

    @FXML private Label titleLabel;
    @FXML private TableView<Item> itemsTable;
    @FXML private TableColumn<Item, Boolean> tickedColumn;
    @FXML private TableColumn<Item, String> nameColumn;
    @FXML private TableColumn<Item, Integer> quantityColumn;
    @FXML private TableColumn<Item, Double> priceColumn;
    @FXML private TableColumn<Item, Double> totalPriceColumn;
    @FXML private TableColumn<Item, String> notesColumn;
    @FXML private Button addItemButton;
    @FXML private Button removeItemsButton;
    @FXML private Button cancelDeleteButton;
    @FXML private Button executeDeleteButton;

    private ShoppingList shoppingList;
    private JsonShoppingListPersistence persistence;
    private ObservableList<Item> observableItems;
    private boolean deleteMode = false;
    private Set<Item> itemsMarkedForDeletion = new HashSet<>();

    @FXML
    public void initialize() {
        setupTableColumns();
        setupContextMenu();
        observableItems = FXCollections.observableArrayList();
        itemsTable.setItems(observableItems);
    }

    public void setShoppingList(ShoppingList shoppingList) {
        this.shoppingList = shoppingList;
        updateUI();
    }

    public void setPersistence(JsonShoppingListPersistence persistence) {
        this.persistence = persistence;
    }

    public void saveShoppingList() {
        if (persistence != null && shoppingList != null) {
            try {
                persistence.save(shoppingList);
            } catch (PersistenceException e) {
                showErrorAlert("Save Failed", "Could not save shopping list: " + e.getMessage());
            }
        }
    }

    private void updateUI() {
        if (shoppingList != null) {
            // Update title label if available (FXML injection)
            if (titleLabel != null) {
                titleLabel.setText(shoppingList.getTitle());
            }

            // Clear and repopulate items if available
            if (observableItems != null) {
                observableItems.clear();
                observableItems.addAll(shoppingList.getItems());
            }

            // Refresh table if available
            if (itemsTable != null) {
                itemsTable.refresh();
            }
        }
    }

    private void setupTableColumns() {
        // Ticked column with checkboxes
        tickedColumn.setCellValueFactory(cellData -> {
            Item item = cellData.getValue();
            SimpleBooleanProperty property = new SimpleBooleanProperty(item.isTicked());
            property.addListener((obs, oldValue, newValue) -> {
                item.setTicked(newValue);
                saveShoppingList();
            });
            return property;
        });
        tickedColumn.setCellFactory(CheckBoxTableCell.forTableColumn(tickedColumn));

        // Name column - editable
        nameColumn.setCellValueFactory(cellData -> {
            Item item = cellData.getValue();
            SimpleStringProperty property = new SimpleStringProperty(item.getName());
            return property;
        });
        nameColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        nameColumn.setOnEditCommit(event -> {
            Item item = event.getRowValue();
            String newName = event.getNewValue();
            if (newName != null && !newName.trim().isEmpty() && newName.length() <= 30) {
                try {
                    item.setName(newName.trim());
                    saveShoppingList();
                } catch (IllegalArgumentException e) {
                    showErrorAlert("Invalid Name", e.getMessage());
                    itemsTable.refresh();
                }
            } else {
                showErrorAlert("Invalid Name", "Name must be 1-30 characters long");
                itemsTable.refresh();
            }
        });

        // Quantity column - editable
        quantityColumn.setCellValueFactory(cellData -> {
            Item item = cellData.getValue();
            return new SimpleIntegerProperty(item.getQuantity()).asObject();
        });
        quantityColumn.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        quantityColumn.setOnEditCommit(event -> {
            Item item = event.getRowValue();
            Integer newQuantity = event.getNewValue();
            if (newQuantity != null && newQuantity >= 0) {
                try {
                    item.setQuantity(newQuantity);
                    saveShoppingList();
                    itemsTable.refresh(); // Refresh to update total price
                } catch (IllegalArgumentException e) {
                    showErrorAlert("Invalid Quantity", e.getMessage());
                    itemsTable.refresh();
                }
            } else {
                showErrorAlert("Invalid Quantity", "Quantity must be 0 or greater");
                itemsTable.refresh();
            }
        });

        // Price column - editable
        priceColumn.setCellValueFactory(cellData -> {
            Item item = cellData.getValue();
            double price = item.getPrice();
            return new SimpleDoubleProperty(price < 0 ? 0.0 : price).asObject();
        });
        priceColumn.setCellFactory(TextFieldTableCell.forTableColumn(new DoubleStringConverter()));
        priceColumn.setOnEditCommit(event -> {
            Item item = event.getRowValue();
            Double newPrice = event.getNewValue();
            if (newPrice != null && newPrice >= 0) {
                try {
                    item.setPrice(newPrice);
                    saveShoppingList();
                    itemsTable.refresh(); // Refresh to update total price
                } catch (IllegalArgumentException e) {
                    showErrorAlert("Invalid Price", e.getMessage());
                    itemsTable.refresh();
                }
            } else {
                showErrorAlert("Invalid Price", "Price must be 0 or greater");
                itemsTable.refresh();
            }
        });

        // Total price column - read-only, calculated
        totalPriceColumn.setCellValueFactory(cellData -> {
            Item item = cellData.getValue();
            return new SimpleDoubleProperty(item.getTotalPrice()).asObject();
        });
        totalPriceColumn.setCellFactory(column -> new TableCell<Item, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f kr", price));
                }
            }
        });

        // Notes column - editable
        notesColumn.setCellValueFactory(cellData -> {
            Item item = cellData.getValue();
            return new SimpleStringProperty(item.getNotes());
        });
        notesColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        notesColumn.setOnEditCommit(event -> {
            Item item = event.getRowValue();
            String newNotes = event.getNewValue();
            item.setNotes(newNotes != null ? newNotes : "");
            saveShoppingList();
        });

        // Make table editable
        itemsTable.setEditable(true);
    }

    @FXML
    public Callback<TableView<Item>, TableRow<Item>> createRowFactory() {
        return tableView -> {
            TableRow<Item> row = new TableRow<>();

            row.itemProperty().addListener((obs, oldItem, newItem) -> {
                if (deleteMode && newItem != null) {
                    if (itemsMarkedForDeletion.contains(newItem)) {
                        row.setStyle("-fx-background-color: rgba(220, 53, 69, 0.3);");
                    } else {
                        row.setStyle("");
                    }
                } else {
                    row.setStyle("");
                }
            });

            row.setOnMouseClicked(event -> {
                if (deleteMode && !row.isEmpty()) {
                    Item item = row.getItem();
                    if (itemsMarkedForDeletion.contains(item)) {
                        itemsMarkedForDeletion.remove(item);
                    } else {
                        itemsMarkedForDeletion.add(item);
                    }
                    row.setStyle(itemsMarkedForDeletion.contains(item) ?
                        "-fx-background-color: rgba(220, 53, 69, 0.3);" : "");
                }
            });

            return row;
        };
    }

    private void setupContextMenu() {
        ContextMenu contextMenu = new ContextMenu();

        MenuItem editItem = new MenuItem("Edit");
        editItem.setOnAction(e -> {
            Item selectedItem = itemsTable.getSelectionModel().getSelectedItem();
            if (selectedItem != null) {
                showEditItemDialog(selectedItem);
            }
        });

        MenuItem deleteItem = new MenuItem("Delete");
        deleteItem.setOnAction(e -> {
            Item selectedItem = itemsTable.getSelectionModel().getSelectedItem();
            if (selectedItem != null) {
                deleteItem(selectedItem);
            }
        });

        contextMenu.getItems().addAll(editItem, deleteItem);
        itemsTable.setContextMenu(contextMenu);
    }

    @FXML
    private void editTitle() {
        TextInputDialog dialog = new TextInputDialog(shoppingList.getTitle());
        dialog.setTitle("Edit List Title");
        dialog.setHeaderText("Change the shopping list title");
        dialog.setContentText("New title:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newTitle -> {
            if (!newTitle.trim().isEmpty()) {
                try {
                    shoppingList.changeTitle(newTitle.trim());
                    titleLabel.setText(newTitle.trim());
                    saveShoppingList();
                } catch (IllegalArgumentException e) {
                    showErrorAlert("Invalid Title", e.getMessage());
                }
            } else {
                showErrorAlert("Invalid Title", "Title cannot be empty");
            }
        });
    }

    @FXML
    private void showAddItemDialog() {
        showEditItemDialog(null);
    }

    private void showEditItemDialog(Item existingItem) {
        Dialog<Item> dialog = new Dialog<>();
        dialog.setTitle(existingItem == null ? "Add New Item" : "Edit Item");
        dialog.setHeaderText(existingItem == null ? "Enter item details:" : "Edit item details:");

        ButtonType addButtonType = new ButtonType(existingItem == null ? "Add Item" : "Update Item", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField nameField = new TextField();
        nameField.setPromptText("Item name (required)");
        TextField quantityField = new TextField();
        quantityField.setPromptText("Quantity (optional)");
        TextField priceField = new TextField();
        priceField.setPromptText("Price in kr (optional)");
        TextArea notesField = new TextArea();
        notesField.setPromptText("Notes (optional)");
        notesField.setPrefRowCount(3);

        if (existingItem != null) {
            nameField.setText(existingItem.getName());
            quantityField.setText(existingItem.getQuantity() > 0 ? String.valueOf(existingItem.getQuantity()) : "");
            priceField.setText(existingItem.getPrice() >= 0 ? String.valueOf(existingItem.getPrice()) : "");
            notesField.setText(existingItem.getNotes());
        }

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Quantity:"), 0, 1);
        grid.add(quantityField, 1, 1);
        grid.add(new Label("Price (kr):"), 0, 2);
        grid.add(priceField, 1, 2);
        grid.add(new Label("Notes:"), 0, 3);
        grid.add(notesField, 1, 3);

        Node addButton = dialog.getDialogPane().lookupButton(addButtonType);
        addButton.setDisable(true);

        nameField.textProperty().addListener((observable, oldValue, newValue) -> {
            addButton.setDisable(newValue.trim().isEmpty());
        });

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    String name = nameField.getText().trim();
                    if (name.isEmpty()) {
                        throw new IllegalArgumentException("Name is required");
                    }

                    int quantity = 0;
                    if (!quantityField.getText().trim().isEmpty()) {
                        quantity = Integer.parseInt(quantityField.getText().trim());
                    }

                    double price = -1.0;
                    if (!priceField.getText().trim().isEmpty()) {
                        price = Double.parseDouble(priceField.getText().trim());
                    }

                    String notes = notesField.getText().trim();

                    if (existingItem != null) {
                        existingItem.setName(name);
                        existingItem.setQuantity(quantity);
                        existingItem.setPrice(price);
                        existingItem.setNotes(notes);
                        return existingItem;
                    } else {
                        return new Item(name, quantity, price, notes);
                    }
                } catch (NumberFormatException e) {
                    showErrorAlert("Invalid Input", "Quantity and price must be valid numbers");
                    return null;
                } catch (IllegalArgumentException e) {
                    showErrorAlert("Invalid Input", e.getMessage());
                    return null;
                }
            }
            return null;
        });

        Optional<Item> result = dialog.showAndWait();
        result.ifPresent(item -> {
            if (existingItem == null) {
                shoppingList.addItem(item);
                observableItems.add(item);
            }
            saveShoppingList();
            itemsTable.refresh();
        });
    }

    @FXML
    private void toggleDeleteMode() {
        deleteMode = true;
        itemsMarkedForDeletion.clear();

        removeItemsButton.setVisible(false);
        cancelDeleteButton.setVisible(true);
        executeDeleteButton.setVisible(true);
        addItemButton.setDisable(true);

        itemsTable.refresh();
    }

    @FXML
    private void cancelDeleteMode() {
        deleteMode = false;
        itemsMarkedForDeletion.clear();

        removeItemsButton.setVisible(true);
        cancelDeleteButton.setVisible(false);
        executeDeleteButton.setVisible(false);
        addItemButton.setDisable(false);

        itemsTable.refresh();
    }

    @FXML
    private void executeDelete() {
        if (!itemsMarkedForDeletion.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Deletion");
            alert.setHeaderText("Delete selected items");
            alert.setContentText("Are you sure you want to delete " + itemsMarkedForDeletion.size() + " item(s)?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                for (Item item : itemsMarkedForDeletion) {
                    shoppingList.removeItem(item);
                    observableItems.remove(item);
                }
                saveShoppingList();
            }
        }
        cancelDeleteMode();
    }

    private void deleteItem(Item item) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        alert.setHeaderText("Delete item");
        alert.setContentText("Are you sure you want to delete '" + item.getName() + "'?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            shoppingList.removeItem(item);
            observableItems.remove(item);
            saveShoppingList();
        }
    }

    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}