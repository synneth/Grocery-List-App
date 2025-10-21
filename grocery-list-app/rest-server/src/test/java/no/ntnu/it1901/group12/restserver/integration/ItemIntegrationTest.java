package no.ntnu.it1901.group12.restserver.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Integration tests for ItemController.
 *
 * <p>These tests verify the full HTTP flow with a real Spring Boot application context.
 * Items are nested resources under lists, so each test creates a list first.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ItemIntegrationTest {

  @Autowired
  private TestRestTemplate restTemplate;

  @Autowired
  private ObjectMapper objectMapper;

  private String listId;

  /**
   * Create a test list before each test.
   */
  @BeforeEach
  void setUp() {
    Map<String, String> listRequest = new HashMap<>();
    listRequest.put("name", "Test List");
    ResponseEntity<Map> response = restTemplate.postForEntity(
        "/api/lists", listRequest, Map.class);
    listId = (String) response.getBody().get("id");
  }

  /**
   * Delete the test list after each test.
   */
  @AfterEach
  void tearDown() {
    restTemplate.exchange("/api/lists/" + listId,
        HttpMethod.DELETE, null, Void.class);
  }

  @Test
  void testAddAndRetrieveItem() {
    // Add item
    Map<String, String> itemRequest = new HashMap<>();
    itemRequest.put("name", "Milk");
    itemRequest.put("quantity", "1L");
    ResponseEntity<Map> createResponse = restTemplate.postForEntity(
        "/api/lists/" + listId + "/items", itemRequest, Map.class);

    assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    assertThat(createResponse.getBody().get("name")).isEqualTo("Milk");

    // Retrieve items
    ResponseEntity<List> getResponse = restTemplate.getForEntity(
        "/api/lists/" + listId + "/items", List.class);

    assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(getResponse.getBody()).hasSize(1);
  }

  @Test
  void testUpdateItemPersistsChanges() {
    // Add item
    Map<String, String> addRequest = new HashMap<>();
    addRequest.put("name", "Milk");
    addRequest.put("quantity", "1L");
    restTemplate.postForEntity("/api/lists/" + listId + "/items", addRequest, Map.class);

    // Update item
    Map<String, Object> updateRequest = new HashMap<>();
    updateRequest.put("name", "Whole Milk");
    updateRequest.put("quantity", "2L");
    updateRequest.put("checked", true);
    HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(updateRequest);
    ResponseEntity<Map> updateResponse = restTemplate.exchange(
        "/api/lists/" + listId + "/items/0",
        HttpMethod.PUT,
        requestEntity,
        Map.class);

    assertThat(updateResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(updateResponse.getBody().get("name")).isEqualTo("Whole Milk");
    assertThat(updateResponse.getBody().get("checked")).isEqualTo(true);

    // Verify changes persisted
    ResponseEntity<List> getResponse = restTemplate.getForEntity(
        "/api/lists/" + listId + "/items", List.class);
    Map<String, Object> item = (Map<String, Object>) getResponse.getBody().get(0);
    assertThat(item.get("name")).isEqualTo("Whole Milk");
    assertThat(item.get("quantity")).isEqualTo("2L");
  }

  @Test
  void testDeleteItemRemovesIt() {
    // Add two items
    restTemplate.postForEntity("/api/lists/" + listId + "/items",
        Map.of("name", "Milk"), Map.class);
    restTemplate.postForEntity("/api/lists/" + listId + "/items",
        Map.of("name", "Bread"), Map.class);

    // Delete first item
    ResponseEntity<Void> deleteResponse = restTemplate.exchange(
        "/api/lists/" + listId + "/items/0",
        HttpMethod.DELETE,
        null,
        Void.class);

    assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

    // Verify only one item remains
    ResponseEntity<List> getResponse = restTemplate.getForEntity(
        "/api/lists/" + listId + "/items", List.class);
    assertThat(getResponse.getBody()).hasSize(1);
  }

  @Test
  void testClearCheckedItemsRemovesOnlyCheckedItems() {
    // Add three items
    restTemplate.postForEntity("/api/lists/" + listId + "/items",
        Map.of("name", "Item1"), Map.class);
    restTemplate.postForEntity("/api/lists/" + listId + "/items",
        Map.of("name", "Item2"), Map.class);
    restTemplate.postForEntity("/api/lists/" + listId + "/items",
        Map.of("name", "Item3"), Map.class);

    // Check first and third items
    HttpEntity<Map<String, Object>> request1 = new HttpEntity<>(
        Map.of("name", "Item1", "checked", true));
    restTemplate.exchange("/api/lists/" + listId + "/items/0",
        HttpMethod.PUT, request1, Map.class);

    HttpEntity<Map<String, Object>> request3 = new HttpEntity<>(
        Map.of("name", "Item3", "checked", true));
    restTemplate.exchange("/api/lists/" + listId + "/items/2",
        HttpMethod.PUT, request3, Map.class);

    // Clear checked items
    ResponseEntity<Map> clearResponse = restTemplate.exchange(
        "/api/lists/" + listId + "/items/checked",
        HttpMethod.DELETE,
        null,
        Map.class);

    assertThat(clearResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(clearResponse.getBody().get("deletedCount")).isEqualTo(2);

    // Verify only unchecked item remains
    ResponseEntity<List> getResponse = restTemplate.getForEntity(
        "/api/lists/" + listId + "/items", List.class);
    assertThat(getResponse.getBody()).hasSize(1);
    Map<String, Object> remainingItem = (Map<String, Object>) getResponse.getBody().get(0);
    assertThat(remainingItem.get("name")).isEqualTo("Item2");
  }

  @Test
  void testAddMultipleItemsInCorrectOrder() {
    // Add three items
    restTemplate.postForEntity("/api/lists/" + listId + "/items",
        Map.of("name", "First"), Map.class);
    restTemplate.postForEntity("/api/lists/" + listId + "/items",
        Map.of("name", "Second"), Map.class);
    restTemplate.postForEntity("/api/lists/" + listId + "/items",
        Map.of("name", "Third"), Map.class);

    // Get items and verify order
    ResponseEntity<List> response = restTemplate.getForEntity(
        "/api/lists/" + listId + "/items", List.class);

    assertThat(response.getBody()).hasSize(3);
    assertThat(((Map) response.getBody().get(0)).get("name")).isEqualTo("First");
    assertThat(((Map) response.getBody().get(1)).get("name")).isEqualTo("Second");
    assertThat(((Map) response.getBody().get(2)).get("name")).isEqualTo("Third");
  }
}
