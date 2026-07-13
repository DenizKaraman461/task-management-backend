package com.sisbim.taskmanagement.mapper;

import com.sisbim.taskmanagement.dto.UserResponse;
import com.sisbim.taskmanagement.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}