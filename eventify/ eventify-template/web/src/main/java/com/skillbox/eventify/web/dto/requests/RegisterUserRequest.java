package com.skillbox.eventify.web.dto.requests;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterUserRequest {
    private String firstName;
    private String lastName;
    private String patronymic;
    private String email;
    private String password;
}
