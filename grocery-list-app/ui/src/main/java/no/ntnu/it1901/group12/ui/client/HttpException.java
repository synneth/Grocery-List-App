package no.ntnu.it1901.group12.ui.client;

/**
 * Exception thrown when the REST API returns an error status code.
 *
 * <p>This exception is used to propagate HTTP error responses (4xx, 5xx) from the REST API
 * to the UI layer. It includes the HTTP status code for error handling logic.
 */
public class HttpException extends Exception {

  private final int statusCode;

  /**
   * Creates a new HttpException.
   *
   * @param statusCode the HTTP status code (e.g., 404, 400, 500)
   * @param message the error message from the server
   */
  public HttpException(int statusCode, String message) {
    super(message);
    this.statusCode = statusCode;
  }

  /**
   * Gets the HTTP status code.
   *
   * @return the status code
   */
  public int getStatusCode() {
    return statusCode;
  }
}
