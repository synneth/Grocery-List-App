package no.ntnu.shoppingList.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import no.ntnu.shoppingList.persistence.JsonShoppingListPersistence;
import no.ntnu.shoppingList.persistence.PersistenceException;
import no.ntnu.shoppingList.model.ShoppingList;

public class ShoppingListApp extends Application {

    private static final String DEFAULT_LIST_NAME = "My Shopping List";
    private JsonShoppingListPersistence persistence;
    private ShoppingListController controller;

    @Override
    public void start(Stage stage) throws Exception {
        persistence = new JsonShoppingListPersistence();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/ShoppingList.fxml"));
        Scene scene = new Scene(loader.load(), 1000, 700);

        controller = loader.getController();
        controller.setPersistence(persistence);

        // Load existing data or create new list
        loadOrCreateShoppingList();

        stage.setTitle("Grocery List Application");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(600);

        // Save data when application closes
        stage.setOnCloseRequest(e -> saveShoppingList());

        stage.show();
    }

    private void loadOrCreateShoppingList() {
        try {
            if (persistence.exists(DEFAULT_LIST_NAME)) {
                ShoppingList loadedList = persistence.load(DEFAULT_LIST_NAME);
                controller.setShoppingList(loadedList);
            } else {
                ShoppingList newList = new ShoppingList(DEFAULT_LIST_NAME);
                controller.setShoppingList(newList);
            }
        } catch (PersistenceException e) {
            // If loading fails, start with new list
            ShoppingList newList = new ShoppingList(DEFAULT_LIST_NAME);
            controller.setShoppingList(newList);
            System.err.println("Warning: Could not load shopping list, starting with new list: " + e.getMessage());
        }
    }

    private void saveShoppingList() {
        try {
            if (controller != null) {
                controller.saveShoppingList();
            }
        } catch (Exception e) {
            System.err.println("Warning: Could not save shopping list: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
