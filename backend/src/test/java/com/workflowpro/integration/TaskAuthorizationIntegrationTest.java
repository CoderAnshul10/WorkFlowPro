package com.workflowpro.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpMethod.GET;

class TaskAuthorizationIntegrationTest extends MySqlIntegrationTestSupport {

    @Test
    void rejectsAnonymousAndEmployeeTaskCreationButAllowsManagerFlow() {
        ResponseEntity<JsonNode> anonymousTasks = rest.exchange(
                "/api/tasks", GET, new HttpEntity<>(new HttpHeaders()), JsonNode.class);
        assertThat(anonymousTasks.getStatusCode().value()).isEqualTo(401);

        String employeeEmail = register("Access Employee", "EMPLOYEE");
        JsonNode employee = login(employeeEmail, "test-password-123");
        ResponseEntity<JsonNode> employeeCreate = rest.postForEntity(
                "/api/tasks",
                authorized(Map.of("title", "Forbidden task"), employee.path("token").asText()),
                JsonNode.class);
        assertThat(employeeCreate.getStatusCode().value()).isEqualTo(403);

        String managerEmail = register("Access Manager", "MANAGER");
        JsonNode manager = login(managerEmail, "test-password-123");
        ResponseEntity<JsonNode> employeeDirectory = rest.exchange(
                "/api/users/employees", GET, authorized(manager.path("token").asText()), JsonNode.class);
        assertThat(employeeDirectory.getStatusCode().value()).isEqualTo(200);

        ResponseEntity<JsonNode> managerCreate = rest.postForEntity(
                "/api/tasks",
                authorized(Map.of("title", "Authorized task"), manager.path("token").asText()),
                JsonNode.class);

        assertThat(managerCreate.getStatusCode().value()).isEqualTo(201);
        long taskId = managerCreate.getBody().path("id").asLong();
        ResponseEntity<JsonNode> persistedTask = rest.exchange(
                "/api/tasks/" + taskId, GET, authorized(manager.path("token").asText()), JsonNode.class);
        assertThat(persistedTask.getBody().path("title").asText()).isEqualTo("Authorized task");
    }

}
