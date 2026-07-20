package com.sisbim.taskmanagement.service;

import com.sisbim.taskmanagement.dto.UserCreateRequest;
import com.sisbim.taskmanagement.dto.UserResponse;
import com.sisbim.taskmanagement.mapper.UserMapper;
import com.sisbim.taskmanagement.model.Role;
import com.sisbim.taskmanagement.model.User;
import com.sisbim.taskmanagement.repository.UserRepository;
import com.sisbim.taskmanagement.result.ServiceResult;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class UserServiceTest {

    private UserService createUserService(UserRepository userRepository) {
        UserMapper userMapper = new UserMapper();
        return new UserService(userRepository, userMapper);
    }

    @Test
    void getUserById_TP_existingUserReturnsSuccess() {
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

        ServiceResult<UserResponse> result =
                userService.getUserById(1L);

        assertTrue(result.isSuccess());
        assertEquals(HttpStatus.OK.value(), result.getStatusCode());
        assertNotNull(result.getData());
    }

    @Test
    void getUserById_TN_missingUserReturnsFailure() {
        UserRepository userRepository = mock(UserRepository.class);
        UserService userService = createUserService(userRepository);

        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        ServiceResult<UserResponse> result =
                userService.getUserById(99L);

        assertFalse(result.isSuccess());
        assertEquals(
                HttpStatus.NOT_FOUND.value(),
                result.getStatusCode()
        );
        assertNull(result.getData());
    }

    @Test
    void getUserById_FP_missingUserMustNotReturnSuccess() {
        UserRepository userRepository = mock(UserRepository.class);
        UserService userService = createUserService(userRepository);

        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        ServiceResult<UserResponse> result =
                userService.getUserById(99L);

        assertNotEquals(
                HttpStatus.OK.value(),
                result.getStatusCode()
        );
        assertFalse(result.isSuccess());
        assertNull(result.getData());
    }

    @Test
    void getUserById_FN_existingUserMustNotReturnFailure() {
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

        ServiceResult<UserResponse> result =
                userService.getUserById(1L);

        assertNotEquals(
                HttpStatus.NOT_FOUND.value(),
                result.getStatusCode()
        );
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
    }
}