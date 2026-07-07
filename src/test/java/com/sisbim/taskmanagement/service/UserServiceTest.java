package com.sisbim.taskmanagement.service;

import com.sisbim.taskmanagement.dto.UserCreateRequest;
import com.sisbim.taskmanagement.dto.UserResponse;
import com.sisbim.taskmanagement.model.Role;
import com.sisbim.taskmanagement.model.User;
import com.sisbim.taskmanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class UserServiceTest {

    @Test
    void createUser_success() {
        UserRepository userRepository = mock(UserRepository.class);
        UserService userService = new UserService(userRepository);

        UserCreateRequest request = new UserCreateRequest();
        request.setName("Deniz");
        request.setEmail("deniz@example.com");
        request.setRole(Role.USER);

        User savedUser = new User("Deniz", "deniz@example.com", Role.USER);

        when(userRepository.save(org.mockito.ArgumentMatchers.any(User.class)))
                .thenReturn(savedUser);

        UserResponse response = userService.createUser(request);

        assertEquals("Deniz", response.getName());
        assertEquals("deniz@example.com", response.getEmail());
        assertEquals(Role.USER, response.getRole());
    }
}