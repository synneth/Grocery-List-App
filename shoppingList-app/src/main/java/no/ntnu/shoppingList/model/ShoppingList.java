package no.ntnu.shoppingList.model;

import java.util.ArrayList;
import java.util.List;

public class ShoppingList {
    private List<Item> shoppingList;
    private String title;

    public ShoppingList(String title) {
        this.shoppingList = new ArrayList<>();
        this.title = title;
    }

    public void removeItem(Item item) {
        this.shoppingList.remove(item);
    }

    public void addItem(Item item) {
        this.shoppingList.add(item);
    }

    public void changeTitle(String newTitle) {
        this.title = newTitle;
    }

    public List<Item> getItems() {
        return shoppingList;
    }

    public String getTitle() {
        return title;
    }
}