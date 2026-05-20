package com.skillbox.eventify.web.controller;

import com.skillbox.eventify.domain.entity.User;
import com.skillbox.eventify.domain.service.UserService;
import com.skillbox.eventify.web.dto.requests.LoginRequest;
import com.skillbox.eventify.web.dto.requests.RegisterUserRequest;
import com.skillbox.eventify.web.dto.response.AuthResponse;
import com.skillbox.eventify.web.dto.response.ErrorResponse;
import com.skillbox.eventify.web.dto.response.UserResponse;
import com.skillbox.eventify.web.mapper.AuthMapper;
import com.skillbox.eventify.web.security.CustomUserDetails;
import com.skillbox.eventify.web.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auth", description = "Аутентификация и регистрация")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/register")
    @Operation(
            summary = "Регистрация нового пользователя",
            description = "Создаёт нового пользователя с ролью USER. Email должен быть уникальным."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Данные для регистрации",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(value = """
                                {
                                    "email": "ivan@example.com",
                                    "password": "password123",
                                    "firstName": "Иван",
                                    "lastName": "Иванов",
                                    "patronymic": "Иванович"
                                }
                            """)
            )
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Пользователь успешно зарегистрирован",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UserResponse.class),
                            examples = @ExampleObject(value = """
                                        {
                                            "id": "123e4567-e89b-12d3-a456-426614174000",
                                            "firstName": "Иван",
                                            "lastName": "Иванов",
                                            "patronymic": "Иванович",
                                            "email": "ivan@example.com",
                                            "role": "USER",
                                            "createdAt": "2024-01-01T12:00:00Z"
                                        }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверные данные (email, password, firstName или lastName отсутствуют или невалидны)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "ValidationError",
                                    value = """
                                            {
                                                "code": "VALIDATION_FAILED",
                                                "level": "error",
                                                "message": "Some fields are filled incorrectly",
                                                "details": [
                                                    {
                                                        "field": "email",
                                                        "message": "Email is required"
                                                    },
                                                    {
                                                        "field": "password",
                                                        "message": "Password must be at least 8 characters"
                                                    }
                                                ]
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Пользователь с таким email уже существует",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "ConflictError",
                                    value = """
                                            {
                                                "code": "CONFLICT",
                                                "level": "error",
                                                "message": "Email already exists: ivan@example.com",
                                                "details": null
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterUserRequest request) {
        User user = userService.registerUser(AuthMapper.toUser(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(AuthMapper.toResponse(user));
    }

    @PostMapping("/login")
    @Operation(
            summary = "Вход в систему",
            description = "Аутентифицирует пользователя и возвращает JWT-токен для дальнейших запросов"
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Учётные данные пользователя",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(value = """
                                {
                                    "email": "ivan@example.com",
                                    "password": "password123"
                                }
                            """)
            )
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Успешная аутентификация, возвращён JWT-токен",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponse.class),
                            examples = @ExampleObject(value = """
                                        {
                                            "token": "eyJhbGciOiJIUzI1NiJ9...",
                                            "role": "USER",
                                            "email": "ivan@example.com",
                                            "firstName": "Иван",
                                            "lastName": "Иванов"
                                        }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Неверный email или пароль",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "UnauthorizedError",
                                    value = """
                                            {
                                                "code": "UNAUTHORIZED",
                                                "level": "error",
                                                "message": "Invalid email or password",
                                                "details": null
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь с таким email не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "NotFoundError",
                                    value = """
                                            {
                                                "code": "USER_NOT_FOUND",
                                                "level": "error",
                                                "message": "User with email ivan@example.com not found",
                                                "details": null
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userService.findUserByEmail(request.getEmail());

        CustomUserDetails customUserDetails = new CustomUserDetails(user);
        String token = jwtService.generateToken(customUserDetails);

        AuthResponse response = new AuthResponse(
                token,
                user.getRole(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName()
        );
        return ResponseEntity.ok(response);
    }
}
