package no.ntnu.it1901.group12.restserver.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
   * <p>Uses a temporary directory for data storage during tests to ensure test isolation.
   *
   * @return a JsonDataStore instance
   */
  @Bean
  public DataStore dataStore() {
    try {
      // Create a temporary directory for test data
      Path tempDir = Files.createTempDirectory("grocery-list-test-data");
      Path dataFile = tempDir.resolve("grocery-data.json");
      return new JsonDataStore(dataFile.toString());
    } catch (IOException e) {
      // Fallback to ./data/grocery-data.json
      return new JsonDataStore("./data/grocery-data.json");
    }
  }

  /**
   * Creates an AppStateService bean with the data store.
   *
   * @param dataStore the data store for persistence
   * @return an AppStateService instance
   */
  @Bean
  public AppStateService appStateService(DataStore dataStore) {
    return new AppStateService(dataStore);
  }
}
