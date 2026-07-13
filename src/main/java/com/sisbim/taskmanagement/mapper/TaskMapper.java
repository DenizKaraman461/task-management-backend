package com.sisbim.taskmanagement.mapper;

import com.sisbim.taskmanagement.dto.TaskResponse;
import com.sisbim.taskmanagement.dto.UserResponse;
import com.sisbim.taskmanagement.model.Task;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class TaskMapper {

    private final UserMapper userMapper;

    public TaskMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public TaskResponse toResponse(Task task) {
        Set<UserResponse> users = task.getUsers()
                .stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toSet());

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getCreatedAt(),
                task.getUpdatedAt(),
                users
        );
    }
}