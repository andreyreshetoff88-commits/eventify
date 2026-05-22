package com.skillbox.eventify.web.dto.response;

import com.skillbox.eventify.domain.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private Role role;
}
