package com.sisbim.taskmanagement.controller;

import com.sisbim.taskmanagement.dto.TaskCreateRequest;
import com.sisbim.taskmanagement.dto.TaskResponse;
import com.sisbim.taskmanagement.dto.TaskUpdateRequest;
import com.sisbim.taskmanagement.result.ServiceResult;
import com.sisbim.taskmanagement.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<ServiceResult<TaskResponse>> createTask(
            @Valid @RequestBody TaskCreateRequest request
    ) {
        ServiceResult<TaskResponse> result =
                taskService.createTask(request);

        return ResponseEntity
                .status(result.getStatusCode())
                .body(result);
    }

    @GetMapping
    public ResponseEntity<ServiceResult<List<TaskResponse>>> getAllTasks() {
        ServiceResult<List<TaskResponse>> result =
                taskService.getAllTasks();

        return ResponseEntity
                .status(result.getStatusCode())
                .body(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceResult<TaskResponse>> getTaskById(
            @PathVariable Long id
    ) {
        ServiceResult<TaskResponse> result =
                taskService.getTaskById(id);

        return ResponseEntity
                .status(result.getStatusCode())
                .body(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServiceResult<TaskResponse>> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskUpdateRequest request
    ) {
        ServiceResult<TaskResponse> result =
                taskService.updateTask(id, request);

        return ResponseEntity
                .status(result.getStatusCode())
                .body(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ServiceResult<Void>> deleteTask(
            @PathVariable Long id
    ) {
        ServiceResult<Void> result =
                taskService.deleteTask(id);

        if (result.isSuccess()) {
            return ResponseEntity
                    .status(result.getStatusCode())
                    .build();
        }

        return ResponseEntity
                .status(result.getStatusCode())
                .body(result);
    }
}