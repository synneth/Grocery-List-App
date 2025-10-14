package no.ntnu.it1901.group12.restserver.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Health check endpoint for verifying server status.
 *
 * <p>Provides a simple endpoint to verify that the REST server is running and responding to
 * requests. 
 */
@RestController
@RequestMapping("/api")
public class HealthController {

  /**
   * Health check endpoint.
   *
   * <p>Returns a simple JSON response indicating the server is operational.
   *
   * @return Map containing status field set to "UP"
   */
  @GetMapping("/health")
  public Map<String, String> health() {
    return Map.of("status", "UP");
  }
}
