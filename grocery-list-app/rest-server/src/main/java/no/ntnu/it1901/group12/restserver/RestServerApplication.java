package no.ntnu.it1901.group12.restserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the REST API server.
 *
 * <p>This Spring Boot application provides REST endpoints. http://localhost:8080/api.
 *
 * <p>To start the server, run this class or use the Maven command: mvn spring-boot:run
 */
@SpringBootApplication
public class RestServerApplication {

  /**
   * Main method to start the Spring Boot application.
   *
   * @param args command line arguments
   */
  public static void main(String[] args) {
    SpringApplication.run(RestServerApplication.class, args);
  }
}
