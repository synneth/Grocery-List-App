package no.ntnu.it1901.group12.restserver.config;

import no.ntnu.it1901.group12.persistence.DataStore;
import no.ntnu.it1901.group12.persistence.JsonDataStore;
import no.ntnu.it1901.group12.restserver.service.AppStateService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration for the REST server application.
 *
 * <p>Provides beans for AppStateService and DataStore that controllers can inject.
 */
@Configuration
public class AppConfig {

  /**
   * Creates a DataStore bean for JSON persistence.
   *
   * <p>Data is stored in the user's home directory at ~/.grocery-list/data/grocery-data.json.
   * This ensures data persists correctly when the application is installed via jpackage.
   *
   * @return a JsonDataStore instance
   */
  @Bean
  public DataStore dataStore() {
    String userHome = System.getProperty("user.home");
    String dataPath = userHome + "/.grocery-list/data/grocery-data.json";
    return new JsonDataStore(dataPath);
  }

  /**
   * Creates an AppStateService bean with the data store.
   *
   * @param dataStore the data store for persistence
   * @return an AppStateService instance
   */
  @Bean
  public AppStateService appStateService(DataStore dataStore) {
    return AppStateService.create(dataStore);
  }
}
