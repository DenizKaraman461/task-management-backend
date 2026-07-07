package com.sisbim.taskmanagement.dto;

import com.sisbim.taskmanagement.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public class TaskUpdateRequest {

    @NotBlank(message = "Title boş olamaz")
    @Size(max = 100, message = "Title en fazla 100 karakter olabilir")
    private String title;

    @Size(max = 500, message = "Description en fazla 500 karakter olabilir")
    private String description;

    @NotNull(message = "Status boş olamaz")
    private TaskStatus status;

    @NotEmpty(message = "En az bir userId gönderilmelidir")
    private Set<Long> userIds;

    public TaskUpdateRequest() {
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

    public Set<Long> getUserIds() {
        return userIds;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public void setUserIds(Set<Long> userIds) {
        this.userIds = userIds;
    }
}