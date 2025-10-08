package no.ntnu.it1901.group12.persistence;

import java.io.IOException;

/**
 * Interface for persisting and loading application state.
 *
 * <p>Defines the contract for data storage implementations that save and load the complete
 * application state to/from persistent storage.
 */
public interface DataStore {

  /**
   * Saves the application state to persistent storage.
   *
   * @param state the application state to save
   * @throws IOException if an I/O error occurs during save
   * @throws IllegalArgumentException if state is null
   */
  void save(AppState state) throws IOException;

  /**
   * Loads the application state from persistent storage.
   *
   * <p>If no saved state exists, returns an empty AppState. If the stored data is corrupted or
   * invalid, throws an IOException with a descriptive message.
   *
   * @return the loaded application state, or empty state if no data exists
   * @throws IOException if an I/O error occurs or data is corrupted
   */
  AppState load() throws IOException;
}
