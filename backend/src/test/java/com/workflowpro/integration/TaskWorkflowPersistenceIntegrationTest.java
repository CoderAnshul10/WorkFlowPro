package com.workflowpro.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.workflowpro.entity.TaskStatus;
import com.workflowpro.repository.CommentRepository;
import com.workflowpro.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpMethod.*;

class TaskWorkflowPersistenceIntegrationTest extends MySqlIntegrationTestSupport {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Test
    void managerCreatesEmployeeUpdatesAndReadsPersistedTaskAndComment() {
        String managerEmail = register("Test Manager", "MANAGER");
        String employeeEmail = register("Test Employee", "EMPLOYEE");
        JsonNode manager = login(managerEmail, "test-password-123");
        JsonNode employee = login(employeeEmail, "test-password-123");

        HttpEntity<?> createRequest = authorized(Map.of(
                "title", "Persisted integration task",
                "description", "Verify MySQL round-trip",
                "priority", "HIGH",
                "assignedToId", employee.path("userId").asLong()
        ), manager.path("token").asText());
        ResponseEntity<JsonNode> created = rest.postForEntity("/api/tasks", createRequest, JsonNode.class);

        assertThat(created.getStatusCode().value()).isEqualTo(201);
        long taskId = created.getBody().path("id").asLong();

        ResponseEntity<JsonNode> employeeTasks = rest.exchange(
                "/api/tasks", GET, authorized(employee.path("token").asText()), JsonNode.class);
        assertThat(employeeTasks.getBody().toString()).contains("Persisted integration task");

        ResponseEntity<JsonNode> comment = rest.postForEntity(
                "/api/tasks/" + taskId + "/comments",
                authorized(Map.of("content", "Stored comment"), employee.path("token").asText()),
                JsonNode.class);
        assertThat(comment.getStatusCode().value()).isEqualTo(201);

        ResponseEntity<JsonNode> status = rest.exchange(
                "/api/tasks/" + taskId + "/status",
                PATCH,
                authorized(Map.of("status", "IN_PROGRESS"), employee.path("token").asText()),
                JsonNode.class);
        assertThat(status.getStatusCode().value()).isEqualTo(200);
        assertThat(status.getBody().path("status").asText()).isEqualTo("IN_PROGRESS");

        assertThat(taskRepository.findById(taskId)).isPresent()
                .get().extracting(task -> task.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(commentRepository.countByTaskId(taskId)).isEqualTo(1);
    }
}
