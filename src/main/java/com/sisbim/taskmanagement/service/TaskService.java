package com.sisbim.taskmanagement.service;

import com.sisbim.taskmanagement.dto.TaskCreateRequest;
import com.sisbim.taskmanagement.dto.TaskResponse;
import com.sisbim.taskmanagement.dto.TaskUpdateRequest;
import com.sisbim.taskmanagement.dto.UserResponse;
import com.sisbim.taskmanagement.exception.TaskNotFoundException;
import com.sisbim.taskmanagement.exception.UserNotFoundException;
import com.sisbim.taskmanagement.model.Task;
import com.sisbim.taskmanagement.model.TaskStatus;
import com.sisbim.taskmanagement.model.User;
import com.sisbim.taskmanagement.repository.TaskRepository;
import com.sisbim.taskmanagement.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public TaskResponse createTask(TaskCreateRequest request) {
        Set<User> users = findUsersByIds(request.getUserIds());

        TaskStatus status = request.getStatus();
        if (status == null) {
            status = TaskStatus.TODO;
        }

        Task task = new Task(
                request.getTitle(),
                request.getDescription(),
                status,
                users
        );

        Task savedTask = taskRepository.save(task);

        return mapToTaskResponse(savedTask);
    }

    public List<TaskResponse> getAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(this::mapToTaskResponse)
                .toList();
    }

    public TaskResponse getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        return mapToTaskResponse(task);
    }

    public TaskResponse updateTask(Long id, TaskUpdateRequest request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        Set<User> users = findUsersByIds(request.getUserIds());

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setUsers(users);

        Task updatedTask = taskRepository.save(task);

        return mapToTaskResponse(updatedTask);
    }

    public void deleteTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        taskRepository.delete(task);
    }

    private Set<User> findUsersByIds(Set<Long> userIds) {
        return userIds.stream()
                .map(userId -> userRepository.findById(userId)
                        .orElseThrow(() -> new UserNotFoundException(userId)))
                .collect(Collectors.toSet());
    }

    private TaskResponse mapToTaskResponse(Task task) {
        Set<UserResponse> users = task.getUsers()
                .stream()
                .map(this::mapToUserResponse)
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

    private UserResponse mapToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}