package com.skillbox.eventify.web.mapper;

import com.skillbox.eventify.domain.entity.User;
import com.skillbox.eventify.web.dto.response.UserResponse;
import com.skillbox.eventify.web.dto.requests.RegisterUserRequest;

public class AuthMapper {
    public static UserResponse toResponse(User user) {
        UserResponse dto = new UserResponse();
        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setPatronymic(user.getPatronymic());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }

    public static User toUser(RegisterUserRequest request) {
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPatronymic(request.getPatronymic());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        return user;
    }
}
