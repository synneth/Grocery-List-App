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
   * <p>Data is stored at grocery-list-app/data/grocery-data.json.
   * The path ../data/ goes up from rest-server/ to grocery-list-app/.
   *
   * @return a JsonDataStore instance
   */
  @Bean
  public DataStore dataStore() {
    return new JsonDataStore("../data/grocery-data.json");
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
