package no.ntnu.it1901.group12.restserver.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import no.ntnu.it1901.group12.restserver.dto.ErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Unit tests for GlobalExceptionHandler.
 *
 * <p>This test class verifies that the GlobalExceptionHandler correctly converts exceptions to
 * appropriate HTTP error responses with the expected ErrorResponse format.
 */
class GlobalExceptionHandlerTest {

  private GlobalExceptionHandler exceptionHandler;

  @BeforeEach
  void setUp() {
    exceptionHandler = new GlobalExceptionHandler();
  }

  @Test
  void testHandleIllegalArgument_Returns400WithErrorResponse() {
    // Given
    IllegalArgumentException exception =
        new IllegalArgumentException("Validation failed: name is too long");

    // When
    ResponseEntity<ErrorResponse> response = exceptionHandler.handleIllegalArgument(exception);

    // Then
    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals("Validation failed: name is too long", response.getBody().getError());
    assertEquals(400, response.getBody().getStatus());
    assertNotNull(response.getBody().getTimestamp());
  }

  @Test
  void testHandleResourceNotFound_Returns404WithErrorResponse() {
    // Given
    ResourceNotFoundException exception =
        new ResourceNotFoundException("Group not found: shopping");

    // When
    ResponseEntity<ErrorResponse> response = exceptionHandler.handleResourceNotFound(exception);

    // Then
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals("Group not found: shopping", response.getBody().getError());
    assertEquals(404, response.getBody().getStatus());
    assertNotNull(response.getBody().getTimestamp());
  }

  @Test
  void testHandleGenericException_Returns500WithErrorResponse() {
    // Given
    RuntimeException exception = new RuntimeException("Unexpected database error");

    // When
    ResponseEntity<ErrorResponse> response = exceptionHandler.handleGenericException(exception);

    // Then
    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals("Internal server error", response.getBody().getError());
    assertEquals(500, response.getBody().getStatus());
    assertNotNull(response.getBody().getTimestamp());
  }

  @Test
  void testErrorResponseContainsAllRequiredFields() {
    // Given
    IllegalArgumentException exception = new IllegalArgumentException("Test error");

    // When
    ResponseEntity<ErrorResponse> response = exceptionHandler.handleIllegalArgument(exception);

    // Then
    assertNotNull(response.getBody());
    assertNotNull(response.getBody().getError());
    assertNotNull(response.getBody().getStatus());
    assertNotNull(response.getBody().getTimestamp());
  }

  @Test
  void testMultipleDifferentValidationErrors() {
    // Test empty name
    IllegalArgumentException emptyName = new IllegalArgumentException("List name cannot be empty");
    ResponseEntity<ErrorResponse> response1 = exceptionHandler.handleIllegalArgument(emptyName);
    assertEquals("List name cannot be empty", response1.getBody().getError());

    // Test name too long
    IllegalArgumentException nameTooLong =
        new IllegalArgumentException("List name cannot exceed 40 characters");
    ResponseEntity<ErrorResponse> response2 = exceptionHandler.handleIllegalArgument(nameTooLong);
    assertEquals("List name cannot exceed 40 characters", response2.getBody().getError());

    // Test duplicate name
    IllegalArgumentException duplicate =
        new IllegalArgumentException("List name must be unique");
    ResponseEntity<ErrorResponse> response3 = exceptionHandler.handleIllegalArgument(duplicate);
    assertEquals("List name must be unique", response3.getBody().getError());
  }
}
