package no.ntnu.it1901.group12.ui.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import no.ntnu.it1901.group12.restserver.dto.ListDto;

/**
 * HTTP client for communicating with the REST API server.
 *
 * <p>This class provides methods for all REST endpoints (lists, groups, items).
 * It handles JSON serialization/deserialization and HTTP error responses.
 */
public class RestApiClient {

  private final HttpClient httpClient;
  private final ObjectMapper objectMapper;
  private final String baseUrl;

  /**
   * Creates a new RestApiClient.
   *
   * @param baseUrl the base URL of the REST API 
   */
  public RestApiClient(String baseUrl) {
    this.baseUrl = baseUrl;
    this.httpClient = HttpClient.newHttpClient();
    this.objectMapper = new ObjectMapper();
  }

  /**
   * Creates a new RestApiClient with custom HttpClient (for testing).1
   *
   * @param baseUrl the base URL of the REST API
   * @param httpClient the HttpClient to use
   */
  public RestApiClient(String baseUrl, HttpClient httpClient) {
    this.baseUrl = baseUrl;
    this.httpClient = httpClient;
    this.objectMapper = new ObjectMapper();
  }

  // List operations

  /**
   * Gets all lists (both ungrouped and grouped).
   *
   * @return list of all ListDto objects
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if server returns error status
   */
  public List<ListDto> getAllLists() throws IOException, InterruptedException, HttpException {
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/lists"))
        .GET()
        .build();

    return sendRequest(request, new TypeReference<List<ListDto>>() {});
  }

  /**
   * Gets a specific list by ID.
   *
   * @param listId the URL-friendly list ID
   * @return the ListDto
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if list not found (404) or other error
   */
  public ListDto getListById(String listId) throws IOException, InterruptedException, HttpException {
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/lists/" + listId))
        .GET()
        .build();

    return sendRequest(request, ListDto.class);
  }

  /**
   * Creates a new ungrouped list.
   *
   * @param name the list name (1-40 characters, unique)
   * @return the created ListDto
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if name is invalid or duplicate (400)
   */
  public ListDto createList(String name) throws IOException, InterruptedException, HttpException {
    String requestBody = objectMapper.writeValueAsString(new CreateListRequest(name));

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/lists"))
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString(requestBody))
        .build();

    return sendRequest(request, ListDto.class);
  }

  /**
   * Renames an existing list.
   *
   * @param listId the URL-friendly list ID
   * @param newName the new list name
   * @return the updated ListDto
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if list not found (404) or name invalid (400)
   */
  public ListDto renameList(String listId, String newName)
      throws IOException, InterruptedException, HttpException {
    String requestBody = objectMapper.writeValueAsString(new RenameListRequest(newName));

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/lists/" + listId))
        .header("Content-Type", "application/json")
        .PUT(HttpRequest.BodyPublishers.ofString(requestBody))
        .build();

    return sendRequest(request, ListDto.class);
  }

  /**
   * Deletes a list and all its items.
   *
   * @param listId the URL-friendly list ID
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if list not found (404)
   */
  public void deleteList(String listId) throws IOException, InterruptedException, HttpException {
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/lists/" + listId))
        .DELETE()
        .build();

    HttpResponse<String> response = httpClient.send(request,
        HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() != 204) {
      throw new HttpException(response.statusCode(),
          "Failed to delete list: " + response.body());
    }
  }

  // Helper methods

  /**
   * Sends an HTTP request and deserializes the response.
   *
   * @param request the HTTP request
   * @param responseType the expected response class
   * @return the deserialized response
   * @throws IOException if network error or JSON parsing fails
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if server returns error status (4xx, 5xx)
   */
  private <T> T sendRequest(HttpRequest request, Class<T> responseType)
      throws IOException, InterruptedException, HttpException {
    HttpResponse<String> response = httpClient.send(request,
        HttpResponse.BodyHandlers.ofString());

    // Check for error status codes
    if (response.statusCode() >= 400) {
      throw new HttpException(response.statusCode(), response.body());
    }

    // Deserialize response
    return objectMapper.readValue(response.body(), responseType);
  }

  /**
   * Sends an HTTP request and deserializes the response (for generic types).
   *
   * @param request the HTTP request
   * @param typeReference the expected response type
   * @return the deserialized response
   * @throws IOException if network error or JSON parsing fails
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if server returns error status (4xx, 5xx)
   */
  private <T> T sendRequest(HttpRequest request, TypeReference<T> typeReference)
      throws IOException, InterruptedException, HttpException {
    HttpResponse<String> response = httpClient.send(request,
        HttpResponse.BodyHandlers.ofString());

    // Check for error status codes
    if (response.statusCode() >= 400) {
      throw new HttpException(response.statusCode(), response.body());
    }

    // Deserialize response
    return objectMapper.readValue(response.body(), typeReference);
  }

  // Request classes

  private static class CreateListRequest {
    public String name;

    public CreateListRequest(String name) {
      this.name = name;
    }
  }

  private static class RenameListRequest {
    public String name;

    public RenameListRequest(String name) {
      this.name = name;
    }
  }
}
