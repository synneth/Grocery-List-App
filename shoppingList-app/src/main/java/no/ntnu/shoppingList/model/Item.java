package no.ntnu.shoppingList.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

public class Item {
    @JsonProperty("name")
    private String name;

    @JsonProperty("quantity")
    private int quantity;

    @JsonProperty("price")
    private double price;

    @JsonProperty("notes")
    private String notes;

    @JsonProperty("ticked")
    private boolean ticked;

    public Item(String name, int quantity, double price, String notes){
        validateAndSetName(name);
        validateAndSetQuantity(quantity);
        validateAndSetPrice(price);
        this.notes = notes != null ? notes : "";
        this.ticked = false; // Default value per specification
    }

    // Convenience constructor for backward compatibility
    public Item(String name, int quantity) {
        this(name, quantity, -1.0, ""); // -1.0 indicates unspecified price
    }

    // Default constructor for Jackson
    public Item() {
        this("Default Item", 0, -1.0, "");
    }

    private void validateAndSetName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name cannot be null or empty");
        }
        if (name.length() > 30) {
            throw new IllegalArgumentException("Item name cannot exceed 30 characters");
        }
        this.name = name.trim();
    }

    private void validateAndSetQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        this.quantity = quantity;
    }

    private void validateAndSetPrice(double price) {
        if (price < -1.0) { // Allow -1.0 as "unspecified" value
            throw new IllegalArgumentException("Price cannot be less than 0 (use negative value for unspecified)");
        }
        this.price = price;
    }

    // Getters
    public String getName(){
        return this.name;
    }

    public int getQuantity(){
        return this.quantity;
    }

    public double getPrice() {
        return this.price;
    }

    public String getNotes() {
        return this.notes;
    }

    public boolean isTicked() {
        return this.ticked;
    }

    // Setters with validation
    public void setName(String name) {
        validateAndSetName(name);
    }

    public void setQuantity(int quantity) {
        validateAndSetQuantity(quantity);
    }

    public void setPrice(double price) {
        validateAndSetPrice(price);
    }

    public void setNotes(String notes) {
        this.notes = notes != null ? notes : "";
    }

    public void setTicked(boolean ticked) {
        this.ticked = ticked;
    }

    // Utility method to calculate total price
    @com.fasterxml.jackson.annotation.JsonIgnore
    public double getTotalPrice() {
        if (price < 0 || quantity == 0) {
            return 0.0;
        }
        return price * quantity;
    }

    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder();
        sb.append(name);
        if (quantity > 0) {
            sb.append(" (").append(quantity).append(")");
        }
        if (price >= 0) {
            sb.append(" - ").append(String.format("%.2f kr", price));
            if (quantity > 0) {
                sb.append(" (total: ").append(String.format("%.2f kr", getTotalPrice())).append(")");
            }
        }
        if (ticked) {
            sb.append(" ✓");
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Item item = (Item) obj;
        return quantity == item.quantity &&
               Double.compare(item.price, price) == 0 &&
               ticked == item.ticked &&
               Objects.equals(name, item.name) &&
               Objects.equals(notes, item.notes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, quantity, price, notes, ticked);
    }
}