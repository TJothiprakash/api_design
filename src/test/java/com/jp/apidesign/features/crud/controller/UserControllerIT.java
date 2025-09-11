package com.jp.apidesign.features.crud.controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.jp.apidesign.features.crud.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test") // uses application-test.properties
public class UserControllerIT {

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    private WebTestClient webClient;

    @BeforeEach
    void setup() {
        webClient = WebTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    @Test
    void testCreateUser() throws Exception {
        User user = new User();
        user.setName("Alice");
        user.setEmail("alice@example.com");

        webClient.post().uri("/crud/users")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(objectMapper.writeValueAsString(user))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Alice")
                .jsonPath("$.email").isEqualTo("alice@example.com");
    }

  /*  @Test
    void testReadUser() throws Exception {
        // First, create a user
        User user = new User();
        user.setName("Bob");
        user.setEmail("bob@example.com");

        User created = webClient.post().uri("/crud/users")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(objectMapper.writeValueAsString(user))
                .exchange()
                .expectStatus().isOk()
                .expectBody(User.class)
                .returnResult()
                .getResponseBody();

        // Then, fetch user by ID
        webClient.get().uri("/crud/users/{id}", created.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Bob")
                .jsonPath("$.email").isEqualTo("bob@example.com");
    }

    @Test
    void testUpdateUser() throws Exception {
        // Create a user
        User user = new User();
        user.setName("Charlie");
        user.setEmail("charlie@example.com");

        User created = webClient.post().uri("/crud/users")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(objectMapper.writeValueAsString(user))
                .exchange()
                .expectStatus().isOk()
                .expectBody(User.class)
                .returnResult()
                .getResponseBody();

        // Update user
        created.setName("Charlie Updated");

        webClient.put().uri("/crud/users/{id}", created.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(objectMapper.writeValueAsString(created))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Charlie Updated")
                .jsonPath("$.email").isEqualTo("charlie@example.com");
    }

    @Test
    void testDeleteUser() throws Exception {
        // Create a user
        User user = new User();
        user.setName("Dave");
        user.setEmail("dave@example.com");

        User created = webClient.post().uri("/crud/users")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(objectMapper.writeValueAsString(user))
                .exchange()
                .expectStatus().isOk(~)
                .expectBody(User.class)
                .returnResult()
                .getResponseBody();

        // Delete user
        webClient.delete().uri("/crud/users/{id}", created.getId())
                .exchange()
                .expectStatus().isOk();

        // Verify deletion
        webClient.get().uri("/crud/users/{id}", created.getId())
                .exchange()
                .expectStatus().isNotFound();
    }*/
}
