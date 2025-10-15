package no.ntnu.it1901.group12.restserver.exception;

/**
 * Exception thrown when a requested resource is not found.
 *
 * <p>This exception is used throughout the REST API to indicate that a requested resource (list,
 * group, or item) does not exist. It is automatically converted to a 404 Not Found HTTP response
 * by the GlobalExceptionHandler.
 */
public class ResourceNotFoundException extends RuntimeException {

  /**
   * Constructs a new ResourceNotFoundException with the specified message.
   *
   * @param message the detail message explaining what resource was not found
   */
  public ResourceNotFoundException(String message) {
    super(message);
  }
}
