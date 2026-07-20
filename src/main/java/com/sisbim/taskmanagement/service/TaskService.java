package com.sisbim.taskmanagement.service;

import com.sisbim.taskmanagement.dto.TaskCreateRequest;
import com.sisbim.taskmanagement.dto.TaskResponse;
import com.sisbim.taskmanagement.dto.TaskUpdateRequest;
import com.sisbim.taskmanagement.mapper.TaskMapper;
import com.sisbim.taskmanagement.model.Task;
import com.sisbim.taskmanagement.model.TaskStatus;
import com.sisbim.taskmanagement.model.User;
import com.sisbim.taskmanagement.repository.TaskRepository;
import com.sisbim.taskmanagement.repository.UserRepository;
import com.sisbim.taskmanagement.result.ServiceResult;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;

    public TaskService(
            TaskRepository taskRepository,
            UserRepository userRepository,
            TaskMapper taskMapper
    ) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.taskMapper = taskMapper;
    }

    public ServiceResult<TaskResponse> createTask(
            TaskCreateRequest request
    ) {
        ServiceResult<Set<User>> userResult =
                findUsersByIds(request.getUserIds());

        if (!userResult.isSuccess()) {
            return ServiceResult.failure(
                    userResult.getMessage(),
                    userResult.getStatusCode()
            );
        }

        TaskStatus status = request.getStatus();

        if (status == null) {
            status = TaskStatus.TODO;
        }

        Task task = new Task(
                request.getTitle(),
                request.getDescription(),
                status,
                userResult.getData()
        );

        Task savedTask = taskRepository.save(task);
        TaskResponse response = taskMapper.toResponse(savedTask);

        return ServiceResult.success(
                response,
                "Task başarıyla oluşturuldu",
                HttpStatus.CREATED.value()
        );
    }

    public ServiceResult<List<TaskResponse>> getAllTasks() {
        List<TaskResponse> tasks = taskRepository.findAll()
                .stream()
                .map(taskMapper::toResponse)
                .toList();

        return ServiceResult.success(
                tasks,
                "Tasklar başarıyla listelendi",
                HttpStatus.OK.value()
        );
    }

    public ServiceResult<TaskResponse> getTaskById(Long id) {
        return taskRepository.findById(id)
                .map(task -> ServiceResult.success(
                        taskMapper.toResponse(task),
                        "Task başarıyla getirildi",
                        HttpStatus.OK.value()
                ))
                .orElseGet(() -> ServiceResult.failure(
                        "Task not found with id: " + id,
                        HttpStatus.NOT_FOUND.value()
                ));
    }

    public ServiceResult<TaskResponse> updateTask(
            Long id,
            TaskUpdateRequest request
    ) {
        Task task = taskRepository.findById(id).orElse(null);

        if (task == null) {
            return ServiceResult.failure(
                    "Task not found with id: " + id,
                    HttpStatus.NOT_FOUND.value()
            );
        }

        ServiceResult<Set<User>> userResult =
                findUsersByIds(request.getUserIds());

        if (!userResult.isSuccess()) {
            return ServiceResult.failure(
                    userResult.getMessage(),
                    userResult.getStatusCode()
            );
        }

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setUsers(userResult.getData());

        Task updatedTask = taskRepository.save(task);
        TaskResponse response = taskMapper.toResponse(updatedTask);

        return ServiceResult.success(
                response,
                "Task başarıyla güncellendi",
                HttpStatus.OK.value()
        );
    }

    public ServiceResult<Void> deleteTask(Long id) {
        Task task = taskRepository.findById(id).orElse(null);

        if (task == null) {
            return ServiceResult.failure(
                    "Task not found with id: " + id,
                    HttpStatus.NOT_FOUND.value()
            );
        }

        taskRepository.delete(task);

        return ServiceResult.success(
                null,
                "Task başarıyla silindi",
                HttpStatus.NO_CONTENT.value()
        );
    }

    private ServiceResult<Set<User>> findUsersByIds(
            Set<Long> userIds
    ) {
        Set<User> users = userIds.stream()
                .map(userRepository::findById)
                .filter(optionalUser -> optionalUser.isPresent())
                .map(optionalUser -> optionalUser.get())
                .collect(Collectors.toSet());

        if (users.size() != userIds.size()) {
            return ServiceResult.failure(
                    "Bir veya daha fazla user bulunamadı",
                    HttpStatus.NOT_FOUND.value()
            );
        }

        return ServiceResult.success(
                users,
                "Userlar bulundu",
                HttpStatus.OK.value()
        );
    }
}