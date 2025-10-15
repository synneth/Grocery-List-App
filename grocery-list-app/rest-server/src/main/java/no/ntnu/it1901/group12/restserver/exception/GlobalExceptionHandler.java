package no.ntnu.it1901.group12.restserver.exception;

import no.ntnu.it1901.group12.restserver.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Global exception handler for the REST API.
 *
 * <p>This class intercepts exceptions thrown by any controller and converts them into appropriate
 * HTTP error responses with a ErrorResponse format. 
 *
 * <p>Supported exception mappings:
 *
 * <ul>
 *   <li>{@link IllegalArgumentException} → 400 Bad Request (validation errors)
 *   <li>{@link ResourceNotFoundException} → 404 Not Found (resource doesn't exist)
 *   <li>{@link Exception} (catch-all) → 500 Internal Server Error (unexpected errors)
 * </ul>
 *
 * <p>Controllers can simply throw these exceptions, and this handler will automatically convert
 * them to proper HTTP responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

  /**
   * Handles IllegalArgumentException.
   *
   * <p>Returns a 400 Bad Request response with the exception message as the error description.
   *
   * @param ex the exception thrown by a controller or service
   * @return ResponseEntity with ErrorResponse body and 400 status
   */
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
    ErrorResponse error = new ErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST.value());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
  }

  /**
   * Handles ResourceNotFoundException.
   *
   * <p>Returns a 404 Not Found response with the exception message as the error description.
   *
   * @param ex the exception thrown by a controller
   * @return ResponseEntity with ErrorResponse body and 404 status
   */
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex) {
    ErrorResponse error = new ErrorResponse(ex.getMessage(), HttpStatus.NOT_FOUND.value());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
  }

  /**
   * Handles all other unexpected exceptions.
   *
   * <p>Returns a 500 Internal Server Error response with a generic error message. The actual
   * exception details are not exposed to the client for security reasons, but are logged
   * server-side.
   *
   * @param ex the exception thrown
   * @return ResponseEntity with ErrorResponse body and 500 status
   */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
    // Log the actual exception for debugging (console output for now)
    System.err.println("Unexpected error: " + ex.getMessage());
    ex.printStackTrace();

    // Return generic error message to client (don't expose internal details)
    ErrorResponse error = new ErrorResponse(
        "Internal server error",
        HttpStatus.INTERNAL_SERVER_ERROR.value()
    );
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
  }
}
