package com.workflowpro.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.workflowpro.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpMethod.GET;

class AuthPersistenceIntegrationTest extends MySqlIntegrationTestSupport {

    @Autowired
    private UserRepository userRepository;

    @Test
    void registrationPersistsUserAndLoginReadsItBack() {
        String email = register("Persistence User", "EMPLOYEE");

        JsonNode credentials = login(email, "test-password-123");
        assertThat(credentials).isNotNull();
        assertThat(credentials.path("token").asText()).isNotBlank();
        assertThat(credentials.path("role").asText()).isEqualTo("EMPLOYEE");

        ResponseEntity<JsonNode> currentUser = rest.exchange(
                url("/api/users/me"), GET, authorized(credentials.path("token").asText()), JsonNode.class);

        assertThat(currentUser.getStatusCode().value()).isEqualTo(200);
        assertThat(currentUser.getBody().path("email").asText()).isEqualTo(email);
        assertThat(userRepository.findByEmail(email)).isPresent();

        ResponseEntity<JsonNode> rejectedLogin = rest.postForEntity("/api/auth/login", java.util.Map.of(
                "email", email,
                "password", "wrong-password"
        ), JsonNode.class);
        assertThat(rejectedLogin.getStatusCode().value()).isEqualTo(401);
    }
}
