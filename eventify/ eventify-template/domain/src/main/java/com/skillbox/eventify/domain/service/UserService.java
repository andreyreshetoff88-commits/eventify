package com.skillbox.eventify.domain.service;

import com.skillbox.eventify.domain.entity.User;

import java.util.UUID;

public interface UserService {
    User registerUser(User user);

    User findUserByEmail(String email);

    User findUserById(UUID id);
}
