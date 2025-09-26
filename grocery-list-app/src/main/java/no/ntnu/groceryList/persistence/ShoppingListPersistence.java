package no.ntnu.groceryList.persistence;

import java.util.List;
import no.ntnu.groceryList.model.ShoppingList;

public interface ShoppingListPersistence {
    void save(ShoppingList list) throws PersistenceException;
    ShoppingList load(String title) throws PersistenceException;
    List<ShoppingList> loadAll() throws PersistenceException;
    void delete(String title) throws PersistenceException;
}