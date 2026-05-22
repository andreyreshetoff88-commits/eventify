package com.skillbox.eventify.web.mapper;

import com.skillbox.eventify.domain.entity.User;
import com.skillbox.eventify.web.dto.requests.RegisterUserRequest;

public class AuthMapper {
    public static User toUser(RegisterUserRequest request) {
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        return user;
    }
}
