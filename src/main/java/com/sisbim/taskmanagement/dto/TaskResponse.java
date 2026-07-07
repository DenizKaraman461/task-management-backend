package com.sisbim.taskmanagement.dto;

import com.sisbim.taskmanagement.model.TaskStatus;

import java.time.LocalDateTime;
import java.util.Set;

public class TaskResponse {

    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Set<UserResponse> users;

    public TaskResponse() {
    }

    public TaskResponse(Long id,
                        String title,
                        String description,
                        TaskStatus status,
                        LocalDateTime createdAt,
                        LocalDateTime updatedAt,
                        Set<UserResponse> users) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.users = users;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Set<UserResponse> getUsers() {
        return users;
    }
}