package no.ntnu.it1901.group12.restserver.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;
import no.ntnu.it1901.group12.restserver.dto.GroupDto;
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
 * Integration tests for GroupController.
 *
 * <p>These tests verify the full HTTP flow with a real Spring Boot application context and
 * AppStateService. 
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GroupIntegrationTest {

  @Autowired
  private TestRestTemplate restTemplate;

  @Autowired
  private ObjectMapper objectMapper;

  /**
   * Clean up before each test by deleting all groups.
   */
  @BeforeEach
  void setUp() {
    // Clean up: Delete all existing groups
    ResponseEntity<GroupDto[]> groupsResponse = restTemplate.getForEntity(
        "/api/groups", GroupDto[].class);
    if (groupsResponse.getBody() != null) {
      for (GroupDto group : groupsResponse.getBody()) {
        // Ungroup all lists first (if group has lists)
        if (!group.getLists().isEmpty()) {
          restTemplate.postForEntity("/api/groups/" + group.getId() + "/ungroup",
              null, Void.class);
        } else {
          // Delete empty group
          restTemplate.exchange("/api/groups/" + group.getId(),
              HttpMethod.DELETE, null, Void.class);
        }
      }
    }
  }

  @Test
  void testRenameGroupPersistsChanges() {
    // Create group
    Map<String, String> createRequest = new HashMap<>();
    createRequest.put("name", "Original Name");
    ResponseEntity<GroupDto> createResponse = restTemplate.postForEntity(
        "/api/groups", createRequest, GroupDto.class);
    String groupId = createResponse.getBody().getId();

    // Rename group
    Map<String, String> renameRequest = new HashMap<>();
    renameRequest.put("name", "Updated Name");
    HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(renameRequest);
    ResponseEntity<GroupDto> renameResponse = restTemplate.exchange(
        "/api/groups/" + groupId,
        HttpMethod.PUT,
        requestEntity,
        GroupDto.class);

    assertThat(renameResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(renameResponse.getBody().getName()).isEqualTo("Updated Name");

    // Verify rename persisted
    ResponseEntity<GroupDto> getResponse = restTemplate.getForEntity(
        "/api/groups/updated-name", GroupDto.class);

    assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(getResponse.getBody().getName()).isEqualTo("Updated Name");
  }

  @Test
  void testDeleteEmptyGroupSucceeds() {
    // Create empty group
    Map<String, String> request = new HashMap<>();
    request.put("name", "Empty Group");
    ResponseEntity<GroupDto> createResponse = restTemplate.postForEntity(
        "/api/groups", request, GroupDto.class);
    String groupId = createResponse.getBody().getId();

    // Delete empty group
    ResponseEntity<Void> deleteResponse = restTemplate.exchange(
        "/api/groups/" + groupId,
        HttpMethod.DELETE,
        null,
        Void.class);

    assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

    // Verify group is deleted
    ResponseEntity<GroupDto> getResponse = restTemplate.getForEntity(
        "/api/groups/" + groupId, GroupDto.class);

    assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
  }

  @Test
  void testMultipleGroupOperations() {
    // Create three groups
    Map<String, String> group1Request = new HashMap<>();
    group1Request.put("name", "Shopping");
    ResponseEntity<GroupDto> group1Response = restTemplate.postForEntity(
        "/api/groups", group1Request, GroupDto.class);
    String group1Id = group1Response.getBody().getId();

    Map<String, String> group2Request = new HashMap<>();
    group2Request.put("name", "Work");
    restTemplate.postForEntity("/api/groups", group2Request, GroupDto.class);

    Map<String, String> group3Request = new HashMap<>();
    group3Request.put("name", "Personal");
    ResponseEntity<GroupDto> group3Response = restTemplate.postForEntity(
        "/api/groups", group3Request, GroupDto.class);
    String group3Id = group3Response.getBody().getId();

    // Verify all groups exist
    ResponseEntity<GroupDto[]> allGroups = restTemplate.getForEntity(
        "/api/groups", GroupDto[].class);
    assertThat(allGroups.getBody()).hasSize(3);

    // Rename one group
    Map<String, String> renameRequest = new HashMap<>();
    renameRequest.put("name", "Grocery Shopping");
    HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(renameRequest);
    restTemplate.exchange("/api/groups/" + group1Id,
        HttpMethod.PUT, requestEntity, GroupDto.class);

    // Delete one group
    restTemplate.exchange("/api/groups/" + group3Id,
        HttpMethod.DELETE, null, Void.class);

    // Verify final state
    ResponseEntity<GroupDto[]> finalGroups = restTemplate.getForEntity(
        "/api/groups", GroupDto[].class);
    assertThat(finalGroups.getBody()).hasSize(2);
    assertThat(finalGroups.getBody()).extracting("name")
        .containsExactlyInAnyOrder("Grocery Shopping", "Work");
  }
}
