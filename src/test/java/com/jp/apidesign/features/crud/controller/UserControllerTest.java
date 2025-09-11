package com.jp.apidesign.features.crud.controller;

import com.jp.apidesign.features.crud.entity.User;
import com.jp.apidesign.features.crud.service.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class UserControllerTest {

    @Mock
    private UserService userService;   // Mock dependency

    @InjectMocks
    private UserController userController;  // Controller with mocked service injected

    public UserControllerTest() {
        MockitoAnnotations.openMocks(this); // Initialize mocks
    }

    @Test
    void testCreateUser() {
        User user = new User();
        user.setName("Alice");
        user.setEmail("alice@example.com");

        when(userService.createUser(user)).thenReturn(user);

        var response = userController.createUser(user);

        assertNotNull(response);
        assertNotNull(response.getBody());
        assertEquals("Alice", response.getBody().getName());
        verify(userService, times(1)).createUser(user);
    }
}
