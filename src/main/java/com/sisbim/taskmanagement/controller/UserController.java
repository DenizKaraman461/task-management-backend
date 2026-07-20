package com.sisbim.taskmanagement.controller;

import com.sisbim.taskmanagement.dto.UserCreateRequest;
import com.sisbim.taskmanagement.dto.UserResponse;
import com.sisbim.taskmanagement.result.ServiceResult;
import com.sisbim.taskmanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<ServiceResult<UserResponse>> createUser(
            @Valid @RequestBody UserCreateRequest request
    ) {
        ServiceResult<UserResponse> result =
                userService.createUser(request);

        return ResponseEntity
                .status(result.getStatusCode())
                .body(result);
    }

    @GetMapping
    public ResponseEntity<ServiceResult<List<UserResponse>>> getAllUsers() {
        ServiceResult<List<UserResponse>> result =
                userService.getAllUsers();

        return ResponseEntity
                .status(result.getStatusCode())
                .body(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceResult<UserResponse>> getUserById(
            @PathVariable Long id
    ) {
        ServiceResult<UserResponse> result =
                userService.getUserById(id);

        return ResponseEntity
                .status(result.getStatusCode())
                .body(result);
    }
}