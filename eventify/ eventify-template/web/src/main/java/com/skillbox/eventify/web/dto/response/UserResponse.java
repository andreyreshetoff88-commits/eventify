package com.skillbox.eventify.web.dto.response;

import com.skillbox.eventify.domain.entity.Role;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
public class UserResponse {
    private UUID id;
    private String firstName;
    private String lastName;
    private String patronymic;
    private String email;
    private Role role;
    private LocalDateTime createdAt;
}
