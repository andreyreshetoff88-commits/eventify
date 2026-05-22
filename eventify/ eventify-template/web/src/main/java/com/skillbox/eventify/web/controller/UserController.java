package com.skillbox.eventify.web.controller;

import com.skillbox.eventify.domain.entity.NotificationPreferences;
import com.skillbox.eventify.domain.entity.User;
import com.skillbox.eventify.domain.service.NotificationPreferencesService;
import com.skillbox.eventify.domain.service.UserService;
import com.skillbox.eventify.web.dto.requests.UpdateNotificationPreferencesRequest;
import com.skillbox.eventify.web.dto.response.ErrorResponse;
import com.skillbox.eventify.web.dto.response.NotificationPreferencesResponse;
import com.skillbox.eventify.web.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "User", description = "Настройки уведомлений пользователя")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;
    private final NotificationPreferencesService preferencesService;

    @GetMapping("/notifications")
    @Operation(
            summary = "Получить настройки уведомлений",
            description = "Возвращает текущие настройки уведомлений для авторизованного пользователя"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Настройки уведомлений успешно получены",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = NotificationPreferencesResponse.class),
                            examples = @ExampleObject(
                                    name = "SuccessResponse",
                                    value = """
                                            {
                                                "notifyNewEvents": true,
                                                "notifyUpcoming": false,
                                                "notifyBeforeHours": 24
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Не авторизован",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "UnauthorizedError",
                                    value = """
                                            {
                                                "code": "UNAUTHORIZED",
                                                "level": "error",
                                                "message": "Authentication required",
                                                "details": null
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<NotificationPreferencesResponse> getNotifications() {
        User currentUser = userService.findUserById(SecurityUtils.getCurrentUserId());
        NotificationPreferences prefs = preferencesService.getByUser(currentUser);

        NotificationPreferencesResponse response = new NotificationPreferencesResponse();
        response.setNotifyNewEvents(prefs.isNotifyNewEvents());
        response.setNotifyUpcoming(prefs.isNotifyUpcoming());
        response.setNotifyBeforeHours(prefs.getNotifyBeforeHours());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/notifications")
    @Operation(
            summary = "Обновить настройки уведомлений",
            description = "Обновляет настройки уведомлений для авторизованного пользователя"
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Новые настройки уведомлений",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UpdateNotificationPreferencesRequest.class),
                    examples = @ExampleObject(
                            name = "UpdateRequest",
                            value = """
                                    {
                                        "notifyNewEvents": true,
                                        "notifyUpcoming": true,
                                        "notifyBeforeHours": 12
                                    }
                                    """
                    )
            )
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Настройки успешно обновлены",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = NotificationPreferencesResponse.class),
                            examples = @ExampleObject(
                                    name = "SuccessResponse",
                                    value = """
                                            {
                                                "notifyNewEvents": true,
                                                "notifyUpcoming": true,
                                                "notifyBeforeHours": 12
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверные данные (notifyBeforeHours должен быть от 1 до 24)",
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
                                                        "field": "notifyBeforeHours",
                                                        "message": "must be between 1 and 24"
                                                    }
                                                ]
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Не авторизован",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "UnauthorizedError",
                                    value = """
                                            {
                                                "code": "UNAUTHORIZED",
                                                "level": "error",
                                                "message": "Authentication required",
                                                "details": null
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<NotificationPreferencesResponse> updateNotifications(
            @Valid @RequestBody UpdateNotificationPreferencesRequest request
    ) {
        User currentUser = userService.findUserById(SecurityUtils.getCurrentUserId());
        NotificationPreferences prefs = preferencesService.update(
                currentUser,
                request.isNotifyNewEvents(),
                request.isNotifyUpcoming(),
                request.getNotifyBeforeHours()
        );

        NotificationPreferencesResponse response = new NotificationPreferencesResponse();
        response.setNotifyNewEvents(prefs.isNotifyNewEvents());
        response.setNotifyUpcoming(prefs.isNotifyUpcoming());
        response.setNotifyBeforeHours(prefs.getNotifyBeforeHours());

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/notifications")
    @Operation(
            summary = "Отменить уведомления",
            description = "Сбрасывает настройки уведомлений до значений по умолчанию (удаляет запись из БД)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Настройки успешно удалены (сброшены)"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Не авторизован",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "UnauthorizedError",
                                    value = """
                                            {
                                                "code": "UNAUTHORIZED",
                                                "level": "error",
                                                "message": "Authentication required",
                                                "details": null
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Настройки уведомлений не найдены",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "NotFoundError",
                                    value = """
                                            {
                                                "code": "NOTIFICATION_PREFERENCES_NOT_FOUND",
                                                "level": "error",
                                                "message": "Notification preferences not found for this user",
                                                "details": null
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<Void> deleteNotifications() {
        User currentUser = userService.findUserById(SecurityUtils.getCurrentUserId());
        preferencesService.delete(currentUser);
        return ResponseEntity.noContent().build();
    }
}