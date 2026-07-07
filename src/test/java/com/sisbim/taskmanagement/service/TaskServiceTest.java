package com.sisbim.taskmanagement.service;

import com.sisbim.taskmanagement.dto.TaskCreateRequest;
import com.sisbim.taskmanagement.dto.TaskResponse;
import com.sisbim.taskmanagement.exception.UserNotFoundException;
import com.sisbim.taskmanagement.model.Role;
import com.sisbim.taskmanagement.model.Task;
import com.sisbim.taskmanagement.model.TaskStatus;
import com.sisbim.taskmanagement.model.User;
import com.sisbim.taskmanagement.repository.TaskRepository;
import com.sisbim.taskmanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TaskServiceTest {

    @Test
    void createTask_success() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = new TaskService(taskRepository, userRepository);

        User user = new User("Deniz", "deniz@example.com", Role.USER);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            task.onCreate();
            return task;
        });

        TaskCreateRequest request = new TaskCreateRequest();
        request.setTitle("Rapor hazirla");
        request.setDescription("Analiz dokumanini guncelle");
        request.setStatus(TaskStatus.TODO);
        request.setUserIds(Set.of(1L));

        TaskResponse response = taskService.createTask(request);

        assertEquals("Rapor hazirla", response.getTitle());
        assertEquals("Analiz dokumanini guncelle", response.getDescription());
        assertEquals(TaskStatus.TODO, response.getStatus());
        assertEquals(1, response.getUsers().size());
        assertNotNull(response.getCreatedAt());
        assertNotNull(response.getUpdatedAt());
    }

    @Test
    void createTask_userNotFound_throwsException() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = new TaskService(taskRepository, userRepository);

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        TaskCreateRequest request = new TaskCreateRequest();
        request.setTitle("Rapor hazirla");
        request.setDescription("Analiz dokumanini guncelle");
        request.setStatus(TaskStatus.TODO);
        request.setUserIds(Set.of(99L));

        assertThrows(UserNotFoundException.class, () -> {
            taskService.createTask(request);
        });

        verify(taskRepository, never()).save(any(Task.class));
    }
}