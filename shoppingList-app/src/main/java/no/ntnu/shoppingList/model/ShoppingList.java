package no.ntnu.shoppingList.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class ShoppingList {
    @JsonProperty("items")
    private List<Item> shoppingList;

    @JsonProperty("title")
    private String title;

    public ShoppingList(String title) {
        validateAndSetTitle(title);
        this.shoppingList = new ArrayList<>();
    }

    // Default constructor for Jackson
    public ShoppingList() {
        this("Default List");
    }

    private void validateAndSetTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Shopping list title cannot be null or empty");
        }
        this.title = title.trim();
    }

    public void removeItem(Item item) {
        if (item != null) {
            this.shoppingList.remove(item);
        }
    }

    public void addItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot add null item to shopping list");
        }
        this.shoppingList.add(item);
    }

    public void changeTitle(String newTitle) {
        validateAndSetTitle(newTitle);
    }

    public List<Item> getItems() {
        // Return unmodifiable view to prevent external modification
        return Collections.unmodifiableList(shoppingList);
    }

    public String getTitle() {
        return title;
    }

    // Utility methods
    @com.fasterxml.jackson.annotation.JsonIgnore
    public int getItemCount() {
        return shoppingList.size();
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public boolean isEmpty() {
        return shoppingList.isEmpty();
    }

    public void clear() {
        shoppingList.clear();
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public boolean contains(Item item) {
        return shoppingList.contains(item);
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public double getTotalPrice() {
        return shoppingList.stream()
                .mapToDouble(Item::getTotalPrice)
                .sum();
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public int getTotalItemCount() {
        return shoppingList.stream()
                .mapToInt(Item::getQuantity)
                .sum();
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public long getTickedItemCount() {
        return shoppingList.stream()
                .filter(Item::isTicked)
                .count();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Shopping List: ").append(title);
        sb.append(" (").append(shoppingList.size()).append(" items");

        if (!shoppingList.isEmpty()) {
            double total = getTotalPrice();
            if (total > 0) {
                sb.append(", total: ").append(String.format("%.2f kr", total));
            }

            long tickedCount = getTickedItemCount();
            if (tickedCount > 0) {
                sb.append(", ").append(tickedCount).append(" completed");
            }
        }

        sb.append(")");
        return sb.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ShoppingList that = (ShoppingList) obj;
        return Objects.equals(title, that.title) &&
               Objects.equals(shoppingList, that.shoppingList);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, shoppingList);
    }
}