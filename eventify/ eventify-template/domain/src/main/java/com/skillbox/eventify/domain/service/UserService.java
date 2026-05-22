package com.skillbox.eventify.domain.service;

import com.skillbox.eventify.domain.entity.User;

public interface UserService {
    User registerUser(User user);

    User findUserByEmail(String email);

    User findUserById(Long id);
}
