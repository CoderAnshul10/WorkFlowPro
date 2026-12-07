package com.workflowpro.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.workflowpro.repository.TaskRepository;
import com.workflowpro.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("mysql")
abstract class MySqlIntegrationTestSupport {

    @Autowired
    protected TestRestTemplate rest;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    private final List<String> testEmails = new ArrayList<>();

    @BeforeEach
    void enablePatchRequests() {
        rest.getRestTemplate().setRequestFactory(new JdkClientHttpRequestFactory());
    }

    protected String register(String fullName, String role) {
        String email = "workflowpro-test-" + java.util.UUID.randomUUID() + "@example.test";
        testEmails.add(email);
        ResponseEntity<JsonNode> response = rest.postForEntity("/api/auth/register", Map.of(
                "fullName", fullName,
                "email", email,
                "password", "test-password-123",
                "role", role
        ), JsonNode.class);
        assertThat(response.getStatusCode().value()).isEqualTo(201);
        return email;
    }

    protected JsonNode login(String email, String password) {
        ResponseEntity<JsonNode> response = rest.postForEntity("/api/auth/login", Map.of(
                "email", email,
                "password", password
        ), JsonNode.class);
        return response.getBody();
    }

    protected HttpEntity<?> authorized(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return new HttpEntity<>(headers);
    }

    protected HttpEntity<?> authorized(Object body, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return new HttpEntity<>(body, headers);
    }

    protected String url(String path) {
        return path;
    }

    @AfterEach
    void removeTestData() {
        Set<Long> userIds = new HashSet<>();
        testEmails.stream()
                .map(userRepository::findByEmail)
                .flatMap(java.util.Optional::stream)
                .forEach(user -> userIds.add(user.getId()));

        Set<Long> taskIds = new HashSet<>();
        userIds.forEach(userId -> {
            taskRepository.findByCreatedById(userId).forEach(task -> taskIds.add(task.getId()));
            taskRepository.findByAssignedToId(userId).forEach(task -> taskIds.add(task.getId()));
        });
        taskRepository.deleteAllById(taskIds);
        userRepository.deleteAllById(userIds);
    }
}
