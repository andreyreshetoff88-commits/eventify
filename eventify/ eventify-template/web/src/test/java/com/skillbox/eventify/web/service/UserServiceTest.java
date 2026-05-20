package com.skillbox.eventify.web.service;

import com.skillbox.eventify.domain.entity.Role;
import com.skillbox.eventify.domain.entity.User;
import com.skillbox.eventify.domain.exception.EmailAlreadyExistsException;
import com.skillbox.eventify.domain.exception.UserNotFoundException;
import com.skillbox.eventify.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;
    private UUID testId;
    private String testEmail;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testEmail = "user@example.com";

        testUser = new User();
        testUser.setId(testId);
        testUser.setEmail(testEmail);
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setPatronymic("Smith");
        testUser.setPassword("rawPassword");
        testUser.setRole(Role.USER);
    }

    @Test
    @DisplayName("Should register new user with encoded password and USER role")
    void registerUser_ShouldEncodePasswordAndSetRole() {
        // Given
        when(userRepository.existsByEmail(testEmail)).thenReturn(false);
        when(passwordEncoder.encode("rawPassword")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User saved = inv.getArgument(0);
            saved.setId(testId);
            return saved;
        });

        // When
        User result = userService.registerUser(testUser);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(testId);
        assertThat(result.getEmail()).isEqualTo(testEmail);
        assertThat(result.getPassword()).isEqualTo("encodedPassword");
        assertThat(result.getRole()).isEqualTo(Role.USER);
        assertThat(result.getFirstName()).isEqualTo("John");
        assertThat(result.getLastName()).isEqualTo("Doe");

        verify(userRepository).existsByEmail(testEmail);
        verify(passwordEncoder).encode("rawPassword");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when email already exists")
    void registerUser_WhenEmailExists_ShouldThrowException() {
        // Given
        when(userRepository.existsByEmail(testEmail)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> userService.registerUser(testUser))
                .isInstanceOf(EmailAlreadyExistsException.class)
                .hasMessage("Email already exists: " + testEmail);

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when email is null")
    void registerUser_WhenEmailNull_ShouldThrowException() {
        // Given
        testUser.setEmail(null);

        // When & Then
        assertThatThrownBy(() -> userService.registerUser(testUser))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Email is required");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when email is blank")
    void registerUser_WhenEmailBlank_ShouldThrowException() {
        // Given
        testUser.setEmail("   ");

        // When & Then
        assertThatThrownBy(() -> userService.registerUser(testUser))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Email is required");
    }

    @Test
    @DisplayName("Should throw exception when firstName is null")
    void registerUser_WhenFirstNameNull_ShouldThrowException() {
        // Given
        testUser.setFirstName(null);

        // When & Then
        assertThatThrownBy(() -> userService.registerUser(testUser))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("First name is required");
    }

    @Test
    @DisplayName("Should throw exception when firstName is blank")
    void registerUser_WhenFirstNameBlank_ShouldThrowException() {
        // Given
        testUser.setFirstName("   ");

        // When & Then
        assertThatThrownBy(() -> userService.registerUser(testUser))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("First name is required");
    }

    @Test
    @DisplayName("Should throw exception when lastName is null")
    void registerUser_WhenLastNameNull_ShouldThrowException() {
        // Given
        testUser.setLastName(null);

        // When & Then
        assertThatThrownBy(() -> userService.registerUser(testUser))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Last name is required");
    }

    @Test
    @DisplayName("Should throw exception when lastName is blank")
    void registerUser_WhenLastNameBlank_ShouldThrowException() {
        // Given
        testUser.setLastName("   ");

        // When & Then
        assertThatThrownBy(() -> userService.registerUser(testUser))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Last name is required");
    }

    @Test
    @DisplayName("Should throw exception when password is null")
    void registerUser_WhenPasswordNull_ShouldThrowException() {
        // Given
        testUser.setPassword(null);

        // When & Then
        assertThatThrownBy(() -> userService.registerUser(testUser))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password is required");
    }

    @Test
    @DisplayName("Should throw exception when password is blank")
    void registerUser_WhenPasswordBlank_ShouldThrowException() {
        // Given
        testUser.setPassword("   ");

        // When & Then
        assertThatThrownBy(() -> userService.registerUser(testUser))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password is required");
    }

    @Test
    @DisplayName("Should find user by email when exists")
    void findUserByEmail_WhenExists_ShouldReturnUser() {
        // Given
        when(userRepository.findByEmail(testEmail)).thenReturn(Optional.of(testUser));

        // When
        User result = userService.findUserByEmail(testEmail);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo(testEmail);
        assertThat(result.getId()).isEqualTo(testId);

        verify(userRepository).findByEmail(testEmail);
    }

    @Test
    @DisplayName("Should throw UserNotFoundException when email not found")
    void findUserByEmail_WhenNotFound_ShouldThrowException() {
        // Given
        String nonExistentEmail = "notfound@example.com";
        when(userRepository.findByEmail(nonExistentEmail)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.findUserByEmail(nonExistentEmail))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User with email " + nonExistentEmail + " not found");
    }

    @Test
    @DisplayName("Should find user by id when exists")
    void findUserById_WhenExists_ShouldReturnUser() {
        // Given
        when(userRepository.findById(testId)).thenReturn(Optional.of(testUser));

        // When
        User result = userService.findUserById(testId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(testId);
        assertThat(result.getEmail()).isEqualTo(testEmail);

        verify(userRepository).findById(testId);
    }

    @Test
    @DisplayName("Should throw UserNotFoundException when id not found")
    void findUserById_WhenNotFound_ShouldThrowException() {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        when(userRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> userService.findUserById(nonExistentId))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User with id " + nonExistentId + " not found");
    }
}