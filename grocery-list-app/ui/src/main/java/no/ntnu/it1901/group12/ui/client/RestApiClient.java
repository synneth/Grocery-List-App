package no.ntnu.it1901.group12.ui.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import no.ntnu.it1901.group12.restserver.dto.GroupDto;
import no.ntnu.it1901.group12.restserver.dto.ItemDto;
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
  @SuppressFBWarnings(
      value = "SIC_INNER_SHOULD_BE_STATIC_ANON",
      justification = "Anonymous TypeReference required by Jackson for generic type "
          + "deserialization")
  public List<ListDto> getAllLists() throws IOException, InterruptedException,
      HttpException {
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
  public ListDto getListById(String listId) throws IOException, InterruptedException,
      HttpException {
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

  // Group operations

  /**
   * Gets all groups.
   *
   * @return list of all GroupDto objects
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if server returns error status
   */
  @SuppressFBWarnings(
      value = "SIC_INNER_SHOULD_BE_STATIC_ANON",
      justification = "Anonymous TypeReference required by Jackson for generic type "
          + "deserialization")
  public List<GroupDto> getAllGroups() throws IOException, InterruptedException,
      HttpException {
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/groups"))
        .GET()
        .build();

    return sendRequest(request, new TypeReference<List<GroupDto>>() {});
  }

  /**
   * Gets a specific group by ID.
   *
   * @param groupId the URL-friendly group ID
   * @return the GroupDto
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if group not found (404) or other error
   */
  public GroupDto getGroupById(String groupId)
      throws IOException, InterruptedException, HttpException {
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/groups/" + groupId))
        .GET()
        .build();

    return sendRequest(request, GroupDto.class);
  }

  /**
   * Creates a new group.
   *
   * @param name the group name (1-40 characters, unique)
   * @return the created GroupDto
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if name is invalid or duplicate (400)
   */
  public GroupDto createGroup(String name)
      throws IOException, InterruptedException, HttpException {
    String requestBody = objectMapper.writeValueAsString(new CreateGroupRequest(name));

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/groups"))
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString(requestBody))
        .build();

    return sendRequest(request, GroupDto.class);
  }

  /**
   * Renames an existing group.
   *
   * @param groupId the URL-friendly group ID
   * @param newName the new group name
   * @return the updated GroupDto
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if group not found (404) or name invalid (400)
   */
  public GroupDto renameGroup(String groupId, String newName)
      throws IOException, InterruptedException, HttpException {
    String requestBody = objectMapper.writeValueAsString(new RenameGroupRequest(newName));

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/groups/" + groupId))
        .header("Content-Type", "application/json")
        .PUT(HttpRequest.BodyPublishers.ofString(requestBody))
        .build();

    return sendRequest(request, GroupDto.class);
  }

  /**
   * Deletes a group (only if empty).
   *
   * @param groupId the URL-friendly group ID
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if group not found (404) or group not empty (400)
   */
  public void deleteGroup(String groupId) throws IOException, InterruptedException, HttpException {
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/groups/" + groupId))
        .DELETE()
        .build();

    HttpResponse<String> response = httpClient.send(request,
        HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() != 204) {
      throw new HttpException(response.statusCode(),
          "Failed to delete group: " + response.body());
    }
  }

  /**
   * Ungroups all lists in a group (converts them to ungrouped lists).
   *
   * @param groupId the URL-friendly group ID
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if group not found (404)
   */
  public void ungroupLists(String groupId)
      throws IOException, InterruptedException, HttpException {
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/groups/" + groupId + "/ungroup"))
        .POST(HttpRequest.BodyPublishers.noBody())
        .build();

    HttpResponse<String> response = httpClient.send(request,
        HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() != 204) {
      throw new HttpException(response.statusCode(),
          "Failed to ungroup lists: " + response.body());
    }
  }

  /**
   * Adds a list to a group.
   *
   * @param groupId the URL-friendly group ID
   * @param listId the URL-friendly list ID
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if group or list not found (404)
   */
  public void addListToGroup(String groupId, String listId)
      throws IOException, InterruptedException, HttpException {
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/groups/" + groupId + "/lists/" + listId))
        .POST(HttpRequest.BodyPublishers.noBody())
        .build();

    HttpResponse<String> response = httpClient.send(request,
        HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() != 204) {
      throw new HttpException(response.statusCode(),
          "Failed to add list to group: " + response.body());
    }
  }

  /**
   * Removes a list from a group (converts it to ungrouped list).
   *
   * @param groupId the URL-friendly group ID
   * @param listId the URL-friendly list ID
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if group or list not found (404)
   */
  public void removeListFromGroup(String groupId, String listId)
      throws IOException, InterruptedException, HttpException {
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/groups/" + groupId + "/lists/" + listId))
        .DELETE()
        .build();

    HttpResponse<String> response = httpClient.send(request,
        HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() != 204) {
      throw new HttpException(response.statusCode(),
          "Failed to remove list from group: " + response.body());
    }
  }

  // Item operations

  /**
   * Gets all items in a list.
   *
   * @param listId the URL-friendly list ID
   * @return list of ItemDto objects
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if list not found (404) or other error
   */
  @SuppressFBWarnings(
      value = "SIC_INNER_SHOULD_BE_STATIC_ANON",
      justification = "Anonymous TypeReference required by Jackson for generic type "
          + "deserialization")
  public List<ItemDto> getItems(String listId)
      throws IOException, InterruptedException, HttpException {
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/lists/" + listId + "/items"))
        .GET()
        .build();

    return sendRequest(request, new TypeReference<List<ItemDto>>() {});
  }

  /**
   * Adds an item to a list.
   *
   * @param listId the URL-friendly list ID
   * @param name the item name (1-80 characters)
   * @param quantity optional quantity string
   * @return the created ItemDto
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if list not found (404) or item name invalid (400)
   */
  public ItemDto addItem(String listId, String name, String quantity)
      throws IOException, InterruptedException, HttpException {
    String requestBody = objectMapper.writeValueAsString(new AddItemRequest(name, quantity));

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/lists/" + listId + "/items"))
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString(requestBody))
        .build();

    return sendRequest(request, ItemDto.class);
  }

  /**
   * Updates an existing item in a list.
   *
   * @param listId the URL-friendly list ID
   * @param index the item index (0-based)
   * @param name the new item name
   * @param quantity the new quantity
   * @param checked the checked state
   * @return the updated ItemDto
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if list or item not found (404) or name invalid (400)
   */
  public ItemDto updateItem(String listId, int index, String name, String quantity, boolean checked)
      throws IOException, InterruptedException, HttpException {
    String requestBody = objectMapper.writeValueAsString(
        new UpdateItemRequest(name, quantity, checked));

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/lists/" + listId + "/items/" + index))
        .header("Content-Type", "application/json")
        .PUT(HttpRequest.BodyPublishers.ofString(requestBody))
        .build();

    return sendRequest(request, ItemDto.class);
  }

  /**
   * Deletes an item from a list.
   *
   * @param listId the URL-friendly list ID
   * @param index the item index (0-based)
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if list or item not found (404)
   */
  public void deleteItem(String listId, int index)
      throws IOException, InterruptedException, HttpException {
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/lists/" + listId + "/items/" + index))
        .DELETE()
        .build();

    HttpResponse<String> response = httpClient.send(request,
        HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() != 204) {
      throw new HttpException(response.statusCode(),
          "Failed to delete item: " + response.body());
    }
  }

  /**
   * Clears all checked items from a list.
   *
   * @param listId the URL-friendly list ID
   * @return the number of items deleted
   * @throws IOException if network error occurs
   * @throws InterruptedException if request is interrupted
   * @throws HttpException if list not found (404)
   */
  public int clearCheckedItems(String listId)
      throws IOException, InterruptedException, HttpException {
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(baseUrl + "/lists/" + listId + "/items/checked"))
        .DELETE()
        .build();

    ClearCheckedResponse response = sendRequest(request, ClearCheckedResponse.class);
    return response.deletedCount;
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

  @SuppressFBWarnings(
      value = "URF_UNREAD_PUBLIC_OR_PROTECTED_FIELD",
      justification = "Field is read by Jackson via reflection during JSON serialization")
  private static class CreateListRequest {
    public String name;

    public CreateListRequest(String name) {
      this.name = name;
    }
  }

  @SuppressFBWarnings(
      value = "URF_UNREAD_PUBLIC_OR_PROTECTED_FIELD",
      justification = "Field is read by Jackson via reflection during JSON serialization")
  private static class RenameListRequest {
    public String name;

    public RenameListRequest(String name) {
      this.name = name;
    }
  }

  @SuppressFBWarnings(
      value = "URF_UNREAD_PUBLIC_OR_PROTECTED_FIELD",
      justification = "Field is read by Jackson via reflection during JSON serialization")
  private static class CreateGroupRequest {
    public String name;

    public CreateGroupRequest(String name) {
      this.name = name;
    }
  }

  @SuppressFBWarnings(
      value = "URF_UNREAD_PUBLIC_OR_PROTECTED_FIELD",
      justification = "Field is read by Jackson via reflection during JSON serialization")
  private static class RenameGroupRequest {
    public String name;

    public RenameGroupRequest(String name) {
      this.name = name;
    }
  }

  @SuppressFBWarnings(
      value = "URF_UNREAD_PUBLIC_OR_PROTECTED_FIELD",
      justification = "Fields are read by Jackson via reflection during JSON serialization")
  private static class AddItemRequest {
    public String name;
    public String quantity;

    public AddItemRequest(String name, String quantity) {
      this.name = name;
      this.quantity = quantity;
    }
  }

  @SuppressFBWarnings(
      value = "URF_UNREAD_PUBLIC_OR_PROTECTED_FIELD",
      justification = "Fields are read by Jackson via reflection during JSON serialization")
  private static class UpdateItemRequest {
    public String name;
    public String quantity;
    public boolean checked;

    public UpdateItemRequest(String name, String quantity, boolean checked) {
      this.name = name;
      this.quantity = quantity;
      this.checked = checked;
    }
  }

  @SuppressFBWarnings(
      value = "URF_UNREAD_PUBLIC_OR_PROTECTED_FIELD",
      justification = "Field is read by Jackson via reflection during JSON deserialization")
  private static class ClearCheckedResponse {
    public int deletedCount;
  }
}
