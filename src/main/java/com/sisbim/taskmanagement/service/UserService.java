package com.sisbim.taskmanagement.service;

import com.sisbim.taskmanagement.dto.UserCreateRequest;
import com.sisbim.taskmanagement.dto.UserResponse;
import com.sisbim.taskmanagement.mapper.UserMapper;
import com.sisbim.taskmanagement.model.User;
import com.sisbim.taskmanagement.repository.UserRepository;
import com.sisbim.taskmanagement.result.ServiceResult;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(
            UserRepository userRepository,
            UserMapper userMapper
    ) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public ServiceResult<UserResponse> createUser(
            UserCreateRequest request
    ) {
        User user = new User(
                request.getName(),
                request.getEmail(),
                request.getRole()
        );

        User savedUser = userRepository.save(user);
        UserResponse response = userMapper.toResponse(savedUser);

        return ServiceResult.success(
                response,
                "User başarıyla oluşturuldu",
                HttpStatus.CREATED.value()
        );
    }

    public ServiceResult<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();

        return ServiceResult.success(
                users,
                "Userlar başarıyla listelendi",
                HttpStatus.OK.value()
        );
    }

    public ServiceResult<UserResponse> getUserById(Long id) {
        return userRepository.findById(id)
                .map(user -> ServiceResult.success(
                        userMapper.toResponse(user),
                        "User başarıyla getirildi",
                        HttpStatus.OK.value()
                ))
                .orElseGet(() -> ServiceResult.failure(
                        "User not found with id: " + id,
                        HttpStatus.NOT_FOUND.value()
                ));
    }
}