public class ShoppingList {
    private List<Item> shoppingList;
    private String title;

    public shoppingList(String title) {
        this.shoppingList = new ArrayList<Item>;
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