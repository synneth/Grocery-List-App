package no.ntnu.it1901.group12.restserver.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Data Transfer Object for error responses in the REST API.
 *
 * <p>This class represents the standard error response format used across all REST endpoints.
 */
public class ErrorResponse {

  private String error;
  private int status;
  private String timestamp;

  /**
   * Default constructor for Jackson deserialization.
   */
  public ErrorResponse() {
    // Jackson will use setters to populate fields
  }

  /**
   * Constructs an ErrorResponse with the specified error message and HTTP status code.
   *
   * <p>The timestamp is automatically set to the current date and time.
   *
   * @param error the error message describing what went wrong
   * @param status the HTTP status code 
   */
  public ErrorResponse(String error, int status) {
    this.error = error;
    this.status = status;
    this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
  }

  /**
   * Constructs an ErrorResponse with all fields specified.
   *
   * @param error the error message describing what went wrong
   * @param status the HTTP status code (e.g., 400, 404, 500)
   * @param timestamp the timestamp when the error occurred
   */
  public ErrorResponse(String error, int status, String timestamp) {
    this.error = error;
    this.status = status;
    this.timestamp = timestamp;
  }

  /**
   * Returns the error message.
   *
   * @return the error message
   */
  public String getError() {
    return error;
  }

  /**
   * Sets the error message.
   *
   * @param error the error message
   */
  public void setError(String error) {
    this.error = error;
  }

  /**
   * Returns the HTTP status code.
   *
   * @return the status code
   */
  public int getStatus() {
    return status;
  }

  /**
   * Sets the HTTP status code.
   *
   * @param status the status code
   */
  public void setStatus(int status) {
    this.status = status;
  }

  /**
   * Returns the timestamp when the error occurred.
   *
   * @return the timestamp in ISO-8601 format
   */
  public String getTimestamp() {
    return timestamp;
  }

  /**
   * Sets the timestamp.
   *
   * @param timestamp the timestamp in ISO-8601 format
   */
  public void setTimestamp(String timestamp) {
    this.timestamp = timestamp;
  }
}
