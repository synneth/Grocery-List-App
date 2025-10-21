package no.ntnu.it1901.group12.restserver.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;
import no.ntnu.it1901.group12.restserver.dto.ListDto;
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
 * Integration tests for ListController.
 *
 * <p>These tests verify the full HTTP flow with a real Spring Boot application context and
 * AppStateService.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ListIntegrationTest {

  @Autowired
  private TestRestTemplate restTemplate;

  @Autowired
  private ObjectMapper objectMapper;

  /**
   * Clean up before each test by deleting all lists.
   */
  @BeforeEach
  void setUp() {
    // Clean up: Delete all existing lists
    ResponseEntity<ListDto[]> listsResponse = restTemplate.getForEntity(
        "/api/lists", ListDto[].class);
    if (listsResponse.getBody() != null) {
      for (ListDto list : listsResponse.getBody()) {
        restTemplate.exchange("/api/lists/" + list.getId(),
            HttpMethod.DELETE, null, Void.class);
      }
    }
  }

  @Test
  void testCreateAndRetrieveList() {
    // Create list
    Map<String, String> request = new HashMap<>();
    request.put("name", "Groceries");
    ResponseEntity<ListDto> createResponse = restTemplate.postForEntity(
        "/api/lists", request, ListDto.class);

    assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    assertThat(createResponse.getBody().getName()).isEqualTo("Groceries");
    assertThat(createResponse.getBody().getId()).isEqualTo("groceries");
    String listId = createResponse.getBody().getId();

    // Retrieve list
    ResponseEntity<ListDto> getResponse = restTemplate.getForEntity(
        "/api/lists/" + listId, ListDto.class);

    assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(getResponse.getBody().getName()).isEqualTo("Groceries");
  }

  @Test
  void testRenameListPersistsChanges() {
    // Create list
    Map<String, String> createRequest = new HashMap<>();
    createRequest.put("name", "Original Name");
    ResponseEntity<ListDto> createResponse = restTemplate.postForEntity(
        "/api/lists", createRequest, ListDto.class);
    String listId = createResponse.getBody().getId();

    // Rename list
    Map<String, String> renameRequest = new HashMap<>();
    renameRequest.put("name", "Updated Name");
    HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(renameRequest);
    ResponseEntity<ListDto> renameResponse = restTemplate.exchange(
        "/api/lists/" + listId,
        HttpMethod.PUT,
        requestEntity,
        ListDto.class);

    assertThat(renameResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(renameResponse.getBody().getName()).isEqualTo("Updated Name");

    // Verify rename persisted
    ResponseEntity<ListDto> getResponse = restTemplate.getForEntity(
        "/api/lists/updated-name", ListDto.class);

    assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(getResponse.getBody().getName()).isEqualTo("Updated Name");
  }

  @Test
  void testDeleteListRemovesIt() {
    // Create list
    Map<String, String> request = new HashMap<>();
    request.put("name", "Temporary List");
    ResponseEntity<ListDto> createResponse = restTemplate.postForEntity(
        "/api/lists", request, ListDto.class);
    String listId = createResponse.getBody().getId();

    // Delete list
    ResponseEntity<Void> deleteResponse = restTemplate.exchange(
        "/api/lists/" + listId,
        HttpMethod.DELETE,
        null,
        Void.class);

    assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

    // Verify list is gone
    ResponseEntity<ListDto> getResponse = restTemplate.getForEntity(
        "/api/lists/" + listId, ListDto.class);

    assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
  }

  @Test
  void testCreateMultipleListsAndRetrieveAll() {
    // Create three lists
    Map<String, String> list1 = new HashMap<>();
    list1.put("name", "Groceries");
    restTemplate.postForEntity("/api/lists", list1, ListDto.class);

    Map<String, String> list2 = new HashMap<>();
    list2.put("name", "Hardware");
    restTemplate.postForEntity("/api/lists", list2, ListDto.class);

    Map<String, String> list3 = new HashMap<>();
    list3.put("name", "Books");
    restTemplate.postForEntity("/api/lists", list3, ListDto.class);

    // Get all lists
    ResponseEntity<ListDto[]> response = restTemplate.getForEntity(
        "/api/lists", ListDto[].class);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody()).hasSize(3);
    assertThat(response.getBody()).extracting("name")
        .containsExactlyInAnyOrder("Groceries", "Hardware", "Books");
  }

  @Test
  void testCreateDuplicateListNameFails() {
    // Create first list
    Map<String, String> request = new HashMap<>();
    request.put("name", "Groceries");
    restTemplate.postForEntity("/api/lists", request, ListDto.class);

    // Try to create duplicate
    ResponseEntity<Map> response = restTemplate.postForEntity(
        "/api/lists", request, Map.class);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
  }
}
