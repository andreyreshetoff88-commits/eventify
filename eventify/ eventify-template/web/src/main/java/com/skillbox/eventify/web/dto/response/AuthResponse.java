package com.skillbox.eventify.web.dto.response;

import com.skillbox.eventify.domain.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private Role role;
    private String email;
    private String firstName;
    private String lastName;
}
