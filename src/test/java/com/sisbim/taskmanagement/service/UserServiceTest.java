package com.sisbim.taskmanagement.service;

import com.sisbim.taskmanagement.dto.UserCreateRequest;
import com.sisbim.taskmanagement.dto.UserResponse;
import com.sisbim.taskmanagement.exception.UserNotFoundException;
import com.sisbim.taskmanagement.mapper.UserMapper;
import com.sisbim.taskmanagement.model.Role;
import com.sisbim.taskmanagement.model.User;
import com.sisbim.taskmanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class UserServiceTest {

    private UserService createUserService(UserRepository userRepository) {
        UserMapper userMapper = new UserMapper();
        return new UserService(userRepository, userMapper);
    }

    @Test
    void createUser_success() {
        UserRepository userRepository = mock(UserRepository.class);
        UserService userService = createUserService(userRepository);

        UserCreateRequest request = new UserCreateRequest();
        request.setName("Deniz");
        request.setEmail("deniz@example.com");
        request.setRole(Role.USER);

        User savedUser = new User(
                "Deniz",
                "deniz@example.com",
                Role.USER
        );
        savedUser.onCreate();

        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        UserResponse response = userService.createUser(request);

        assertEquals("Deniz", response.getName());
        assertEquals("deniz@example.com", response.getEmail());
        assertEquals(Role.USER, response.getRole());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void getUserById_success() {
        UserRepository userRepository = mock(UserRepository.class);
        UserService userService = createUserService(userRepository);

        User user = new User(
                "Deniz",
                "deniz@example.com",
                Role.USER
        );
        user.onCreate();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        UserResponse response = userService.getUserById(1L);

        assertEquals("Deniz", response.getName());
        assertEquals("deniz@example.com", response.getEmail());
        assertEquals(Role.USER, response.getRole());

        verify(userRepository).findById(1L);
    }

    @Test
    void getUserById_notFound_throwsException() {
        UserRepository userRepository = mock(UserRepository.class);
        UserService userService = createUserService(userRepository);

        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> userService.getUserById(99L)
        );

        verify(userRepository).findById(99L);
    }

    @Test
    void getAllUsers_success() {
        UserRepository userRepository = mock(UserRepository.class);
        UserService userService = createUserService(userRepository);

        User firstUser = new User(
                "Deniz",
                "deniz@example.com",
                Role.USER
        );
        firstUser.onCreate();

        User secondUser = new User(
                "Ahmet",
                "ahmet@example.com",
                Role.ADMIN
        );
        secondUser.onCreate();

        when(userRepository.findAll())
                .thenReturn(List.of(firstUser, secondUser));

        List<UserResponse> responses = userService.getAllUsers();

        assertEquals(2, responses.size());
        assertEquals("Deniz", responses.get(0).getName());
        assertEquals(Role.USER, responses.get(0).getRole());
        assertEquals("Ahmet", responses.get(1).getName());
        assertEquals(Role.ADMIN, responses.get(1).getRole());

        verify(userRepository).findAll();
    }
}