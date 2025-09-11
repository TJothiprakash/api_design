package com.jp.apidesign.features.crud.controller;

import com.jp.apidesign.features.crud.controller.UserController;
import com.jp.apidesign.features.crud.entity.User;
import com.jp.apidesign.features.crud.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebFluxTest(UserController.class)
public class UserControllerWebIT {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private UserService userService;

    @Test
    void testCreateUser() {
        User user = new User();
        user.setName("Alice");
        user.setEmail("alice@example.com");

        when(userService.createUser(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        webTestClient.post()
                .uri("/crud/users")
                .bodyValue(user)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Alice")
                .jsonPath("$.email").isEqualTo("alice@example.com");
    }
}
