package no.ntnu.shoppingList.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import no.ntnu.shoppingList.model.Item;
import no.ntnu.shoppingList.model.ShoppingList;

public class ShoppingListController {

    @FXML
    private TextField nameField;

    @FXML
    private TextField quantityField;

    @FXML
    private ListView<Item> listView;

    @FXML
    private Label titleLabel;

    private ShoppingList shoppingList;

    private ObservableList<Item> observableItems;

    @FXML
    public void initialize() {
        // Lager handlelisten med tittel
        shoppingList = new ShoppingList("Min Handleliste");

        // ObservableList kobles til ListView
        observableItems = FXCollections.observableArrayList(shoppingList.getItems());
        listView.setItems(observableItems);

        // Viser tittel
        titleLabel.setText(shoppingList.getTitle());
    }

    @FXML
    private void addItem() {
        String name = nameField.getText();
        String qtyText = quantityField.getText();

        if (name.isEmpty() || qtyText.isEmpty()) return;

        try {
            int quantity = Integer.parseInt(qtyText);
            Item item = new Item(name, quantity);
            shoppingList.addItem(item);
            observableItems.add(item); // Oppdater UI

            // Tøm feltene
            nameField.clear();
            quantityField.clear();
        } catch (NumberFormatException e) {
            // Validering
            Alert alert = new Alert(Alert.AlertType.ERROR, "Quantity må være et tall");
            alert.showAndWait();
        }
    }

    @FXML
    private void removeItem() {
        Item selected = listView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            shoppingList.removeItem(selected);
            observableItems.remove(selected);
        }
    }

    @FXML
    private void changeTitle() {
        TextInputDialog dialog = new TextInputDialog(shoppingList.getTitle());
        dialog.setTitle("Endre tittel");
        dialog.setHeaderText("Endre handlelistens tittel");
        dialog.setContentText("Ny tittel:");

        dialog.showAndWait().ifPresent(newTitle -> {
            shoppingList.changeTitle(newTitle);
            titleLabel.setText(newTitle);
        });
    }
}
