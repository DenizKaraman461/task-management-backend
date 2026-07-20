package com.sisbim.taskmanagement.service;

import com.sisbim.taskmanagement.dto.TaskCreateRequest;
import com.sisbim.taskmanagement.dto.TaskResponse;
import com.sisbim.taskmanagement.dto.TaskUpdateRequest;
import com.sisbim.taskmanagement.mapper.TaskMapper;
import com.sisbim.taskmanagement.mapper.UserMapper;
import com.sisbim.taskmanagement.model.Role;
import com.sisbim.taskmanagement.model.Task;
import com.sisbim.taskmanagement.model.TaskStatus;
import com.sisbim.taskmanagement.model.User;
import com.sisbim.taskmanagement.repository.TaskRepository;
import com.sisbim.taskmanagement.repository.UserRepository;
import com.sisbim.taskmanagement.result.ServiceResult;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class TaskServiceTest {

    private TaskService createTaskService(
            TaskRepository taskRepository,
            UserRepository userRepository
    ) {
        UserMapper userMapper = new UserMapper();
        TaskMapper taskMapper = new TaskMapper(userMapper);

        return new TaskService(
                taskRepository,
                userRepository,
                taskMapper
        );
    }

    private User createUser() {
        User user = new User(
                "Deniz",
                "deniz@example.com",
                Role.USER
        );
        user.onCreate();
        return user;
    }

    private Task createTask(User user) {
        Task task = new Task(
                "Rapor hazirla",
                "Analiz dokumanini guncelle",
                TaskStatus.TODO,
                Set.of(user)
        );
        task.onCreate();
        return task;
    }

    private TaskCreateRequest createTaskRequest(Long userId) {
        TaskCreateRequest request = new TaskCreateRequest();
        request.setTitle("Rapor hazirla");
        request.setDescription("Analiz dokumanini guncelle");
        request.setStatus(TaskStatus.TODO);
        request.setUserIds(Set.of(userId));
        return request;
    }

    private TaskUpdateRequest createUpdateRequest(Long userId) {
        TaskUpdateRequest request = new TaskUpdateRequest();
        request.setTitle("Rapor guncellendi");
        request.setDescription("Yeni aciklama");
        request.setStatus(TaskStatus.IN_PROGRESS);
        request.setUserIds(Set.of(userId));
        return request;
    }

    @Test
    void createTask_TP_existingUserReturnsSuccess() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        User user = createUser();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> {
                    Task task = invocation.getArgument(0);
                    task.onCreate();
                    return task;
                });

        ServiceResult<TaskResponse> result =
                taskService.createTask(createTaskRequest(1L));

        assertTrue(result.isSuccess());
        assertEquals(HttpStatus.CREATED.value(), result.getStatusCode());
        assertNotNull(result.getData());
        assertEquals("Rapor hazirla", result.getData().getTitle());

        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void createTask_TN_missingUserReturnsFailure() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        ServiceResult<TaskResponse> result =
                taskService.createTask(createTaskRequest(99L));

        assertFalse(result.isSuccess());
        assertEquals(HttpStatus.NOT_FOUND.value(), result.getStatusCode());
        assertNull(result.getData());

        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void createTask_FP_missingUserMustNotReturnSuccess() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        ServiceResult<TaskResponse> result =
                taskService.createTask(createTaskRequest(99L));

        assertNotEquals(HttpStatus.CREATED.value(), result.getStatusCode());
        assertFalse(result.isSuccess());
        assertNull(result.getData());

        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void createTask_FN_existingUserMustNotReturnFailure() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        User user = createUser();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> {
                    Task task = invocation.getArgument(0);
                    task.onCreate();
                    return task;
                });

        ServiceResult<TaskResponse> result =
                taskService.createTask(createTaskRequest(1L));

        assertNotEquals(HttpStatus.NOT_FOUND.value(), result.getStatusCode());
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
    }

    @Test
    void getTaskById_TP_existingTaskReturnsSuccess() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        Task task = createTask(createUser());

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        ServiceResult<TaskResponse> result =
                taskService.getTaskById(1L);

        assertTrue(result.isSuccess());
        assertEquals(HttpStatus.OK.value(), result.getStatusCode());
        assertNotNull(result.getData());
    }

    @Test
    void getTaskById_TN_missingTaskReturnsFailure() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        when(taskRepository.findById(99L))
                .thenReturn(Optional.empty());

        ServiceResult<TaskResponse> result =
                taskService.getTaskById(99L);

        assertFalse(result.isSuccess());
        assertEquals(HttpStatus.NOT_FOUND.value(), result.getStatusCode());
        assertNull(result.getData());
    }

    @Test
    void getTaskById_FP_missingTaskMustNotReturnSuccess() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        when(taskRepository.findById(99L))
                .thenReturn(Optional.empty());

        ServiceResult<TaskResponse> result =
                taskService.getTaskById(99L);

        assertNotEquals(HttpStatus.OK.value(), result.getStatusCode());
        assertFalse(result.isSuccess());
        assertNull(result.getData());
    }

    @Test
    void getTaskById_FN_existingTaskMustNotReturnFailure() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        Task task = createTask(createUser());

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        ServiceResult<TaskResponse> result =
                taskService.getTaskById(1L);

        assertNotEquals(HttpStatus.NOT_FOUND.value(), result.getStatusCode());
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
    }

    @Test
    void updateTaskByTaskExistence_TP_existingTaskReturnsSuccess() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        User user = createUser();
        Task task = createTask(user);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ServiceResult<TaskResponse> result =
                taskService.updateTask(1L, createUpdateRequest(1L));

        assertTrue(result.isSuccess());
        assertEquals(HttpStatus.OK.value(), result.getStatusCode());
        assertNotNull(result.getData());
        assertEquals("Rapor guncellendi", result.getData().getTitle());
    }

    @Test
    void updateTaskByTaskExistence_TN_missingTaskReturnsFailure() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        when(taskRepository.findById(99L))
                .thenReturn(Optional.empty());

        ServiceResult<TaskResponse> result =
                taskService.updateTask(99L, createUpdateRequest(1L));

        assertFalse(result.isSuccess());
        assertEquals(HttpStatus.NOT_FOUND.value(), result.getStatusCode());
        assertNull(result.getData());

        verify(taskRepository, never()).save(any(Task.class));
        verify(userRepository, never()).findById(anyLong());
    }

    @Test
    void updateTaskByTaskExistence_FP_missingTaskMustNotReturnSuccess() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        when(taskRepository.findById(99L))
                .thenReturn(Optional.empty());

        ServiceResult<TaskResponse> result =
                taskService.updateTask(99L, createUpdateRequest(1L));

        assertNotEquals(HttpStatus.OK.value(), result.getStatusCode());
        assertFalse(result.isSuccess());
        assertNull(result.getData());

        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void updateTaskByTaskExistence_FN_existingTaskMustNotReturnFailure() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        User user = createUser();
        Task task = createTask(user);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ServiceResult<TaskResponse> result =
                taskService.updateTask(1L, createUpdateRequest(1L));

        assertNotEquals(HttpStatus.NOT_FOUND.value(), result.getStatusCode());
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
    }

    @Test
    void updateTaskByUserExistence_TP_existingUserReturnsSuccess() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        User user = createUser();
        Task task = createTask(user);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ServiceResult<TaskResponse> result =
                taskService.updateTask(1L, createUpdateRequest(1L));

        assertTrue(result.isSuccess());
        assertEquals(HttpStatus.OK.value(), result.getStatusCode());
        assertNotNull(result.getData());

        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void updateTaskByUserExistence_TN_missingUserReturnsFailure() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        Task task = createTask(createUser());

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));
        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        ServiceResult<TaskResponse> result =
                taskService.updateTask(1L, createUpdateRequest(99L));

        assertFalse(result.isSuccess());
        assertEquals(HttpStatus.NOT_FOUND.value(), result.getStatusCode());
        assertNull(result.getData());

        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void updateTaskByUserExistence_FP_missingUserMustNotReturnSuccess() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        Task task = createTask(createUser());

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));
        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        ServiceResult<TaskResponse> result =
                taskService.updateTask(1L, createUpdateRequest(99L));

        assertNotEquals(HttpStatus.OK.value(), result.getStatusCode());
        assertFalse(result.isSuccess());
        assertNull(result.getData());

        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void updateTaskByUserExistence_FN_existingUserMustNotReturnFailure() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        User user = createUser();
        Task task = createTask(user);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ServiceResult<TaskResponse> result =
                taskService.updateTask(1L, createUpdateRequest(1L));

        assertNotEquals(HttpStatus.NOT_FOUND.value(), result.getStatusCode());
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
    }

    @Test
    void deleteTask_TP_existingTaskReturnsSuccess() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        Task task = createTask(createUser());

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        ServiceResult<Void> result =
                taskService.deleteTask(1L);

        assertTrue(result.isSuccess());
        assertEquals(HttpStatus.NO_CONTENT.value(), result.getStatusCode());
        assertNull(result.getData());

        verify(taskRepository).delete(task);
    }

    @Test
    void deleteTask_TN_missingTaskReturnsFailure() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        when(taskRepository.findById(99L))
                .thenReturn(Optional.empty());

        ServiceResult<Void> result =
                taskService.deleteTask(99L);

        assertFalse(result.isSuccess());
        assertEquals(HttpStatus.NOT_FOUND.value(), result.getStatusCode());
        assertNull(result.getData());

        verify(taskRepository, never()).delete(any(Task.class));
    }

    @Test
    void deleteTask_FP_missingTaskMustNotReturnSuccess() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        when(taskRepository.findById(99L))
                .thenReturn(Optional.empty());

        ServiceResult<Void> result =
                taskService.deleteTask(99L);

        assertNotEquals(HttpStatus.NO_CONTENT.value(), result.getStatusCode());
        assertFalse(result.isSuccess());

        verify(taskRepository, never()).delete(any(Task.class));
    }

    @Test
    void deleteTask_FN_existingTaskMustNotReturnFailure() {
        TaskRepository taskRepository = mock(TaskRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        TaskService taskService = createTaskService(taskRepository, userRepository);

        Task task = createTask(createUser());

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        ServiceResult<Void> result =
                taskService.deleteTask(1L);

        assertNotEquals(HttpStatus.NOT_FOUND.value(), result.getStatusCode());
        assertTrue(result.isSuccess());

        verify(taskRepository).delete(task);
    }
}
