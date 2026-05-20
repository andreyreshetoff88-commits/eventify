package com.skillbox.eventify.web.controller;

import com.skillbox.eventify.domain.entity.Booking;
import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.domain.entity.User;
import com.skillbox.eventify.domain.exception.ForbiddenException;
import com.skillbox.eventify.domain.model.Page;
import com.skillbox.eventify.domain.model.PageRequest;
import com.skillbox.eventify.domain.model.SortDirection;
import com.skillbox.eventify.domain.service.BookingService;
import com.skillbox.eventify.domain.service.EventService;
import com.skillbox.eventify.domain.service.UserService;
import com.skillbox.eventify.web.dto.requests.CreateBookingRequest;
import com.skillbox.eventify.web.dto.requests.UpdateBookingRequest;
import com.skillbox.eventify.web.dto.response.BookingResponse;
import com.skillbox.eventify.web.dto.response.ErrorResponse;
import com.skillbox.eventify.web.mapper.BookingMapper;
import com.skillbox.eventify.web.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Bookings", description = "Операции с бронированиями")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;
    private final EventService eventService;
    private final UserService userService;

    @PostMapping
    @Operation(
            summary = "Создать бронирование",
            description = "Создаёт новое бронирование на указанное мероприятие. Пользователь должен быть авторизован."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Данные для создания бронирования",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(value = """
                            {
                                "eventId": "123e4567-e89b-12d3-a456-426614174000",
                                "ticketCount": 2
                            }
                            """)
            )
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Бронирование успешно создано",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = BookingResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                        "id": "123e4567-e89b-12d3-a456-426614174000",
                                        "event": {
                                            "id": "123e4567-e89b-12d3-a456-426614174001",
                                            "title": "Концерт",
                                            "dateTime": "2024-12-31T20:00:00Z",
                                            "totalTickets": 100,
                                            "availableTickets": 98
                                        },
                                        "customerEmail": "user@example.com",
                                        "ticketCount": 2,
                                        "createdAt": "2024-01-01T12:00:00Z",
                                        "expiryTime": "2024-01-01T12:15:00Z",
                                        "confirmed": false,
                                        "timezone": "UTC"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Ошибка валидации (неверные данные или нет свободных мест)",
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
                                                        "field": "ticketCount",
                                                        "message": "must be greater than 0"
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
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Мероприятие не найдено",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "NotFoundError",
                                    value = """
                                            {
                                                "code": "EVENT_NOT_FOUND",
                                                "level": "error",
                                                "message": "Event with id 123e4567-e89b-12d3-a456-426614174000 not found",
                                                "details": null
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody CreateBookingRequest request) {
        Event event = eventService.getEvent(request.getEventId());
        User user = userService.findUserById(SecurityUtils.getCurrentUserId());

        if (bookingService.existsByUserAndEvent(user, event)) {
            throw new IllegalStateException("You have already booked this event");
        }

        Booking booking = BookingMapper.toBooking(event, request.getTicketCount());
        BookingResponse response = BookingMapper.toResponse(
                bookingService.createBooking(user, booking),
                eventService.calculateAvailableTickets(event)
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Обновить бронирование",
            description = "Изменяет количество билетов в существующем бронировании"
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Новые данные для бронирования",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(value = """
                            {
                                "ticketCount": 3
                            }
                            """)
            )
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Бронирование обновлено",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = BookingResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                        "id": "123e4567-e89b-12d3-a456-426614174000",
                                        "event": {
                                            "id": "123e4567-e89b-12d3-a456-426614174001",
                                            "title": "Концерт",
                                            "description": "Рок-концерт",
                                            "dateTime": "2024-12-31T20:00:00Z",
                                            "totalTickets": 100,
                                            "availableTickets": 97,
                                            "coverUrl": "https://example.com/cover.jpg"
                                        },
                                        "customerEmail": "user@example.com",
                                        "ticketCount": 3,
                                        "createdAt": "2024-01-01T12:00:00Z",
                                        "expiryTime": "2024-01-01T12:15:00Z",
                                        "confirmed": false,
                                        "timezone": "UTC"
                                    }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Ошибка валидации",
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
                                                        "field": "ticketCount",
                                                        "message": "must be greater than 0"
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
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Доступ запрещён (не ваш билет)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "ForbiddenError",
                                    value = """
                                            {
                                                "code": "FORBIDDEN",
                                                "level": "error",
                                                "message": "You are not allowed to update this booking",
                                                "details": null
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Бронирование не найдено",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "NotFoundError",
                                    value = """
                                            {
                                                "code": "BOOKING_NOT_FOUND",
                                                "level": "error",
                                                "message": "Booking with id 123e4567-e89b-12d3-a456-426614174000 not found",
                                                "details": null
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<BookingResponse> updateBooking(
            @Parameter(description = "Идентификатор бронирования", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id,
            @Valid @RequestBody UpdateBookingRequest request
    ) {
        Booking existingBooking = bookingService.getBooking(id);
        User currentUser = userService.findUserById(SecurityUtils.getCurrentUserId());

        if (!existingBooking.getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You are not allowed to update this booking");
        }

        Booking booking = new Booking();
        booking.setTicketCount(request.getTicketCount());

        Booking updatedBooking = bookingService.updateBooking(id, booking);
        BookingResponse response = BookingMapper.toResponse(
                updatedBooking,
                eventService.calculateAvailableTickets(updatedBooking.getEvent())
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Отменить бронирование",
            description = "Отменяет существующее бронирование. Только владелец может отменить"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Бронирование отменено"),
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
                    responseCode = "403",
                    description = "Доступ запрещён (не ваш билет)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "ForbiddenError",
                                    value = """
                                            {
                                                "code": "FORBIDDEN",
                                                "level": "error",
                                                "message": "You are not allowed to cancel this booking",
                                                "details": null
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Бронирование не найдено",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "NotFoundError",
                                    value = """
                                            {
                                                "code": "BOOKING_NOT_FOUND",
                                                "level": "error",
                                                "message": "Booking with id 123e4567-e89b-12d3-a456-426614174000 not found",
                                                "details": null
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<Void> cancelBooking(
            @Parameter(description = "Идентификатор бронирования", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id
    ) {
        Booking booking = bookingService.getBooking(id);
        User currentUser = userService.findUserById(SecurityUtils.getCurrentUserId());

        if (!booking.getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You are not allowed to cancel this booking");
        }

        bookingService.cancelBooking(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Получить бронирование по ID",
            description = "Возвращает информацию о конкретном бронировании. Только владелец или админ"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Бронирование найдено",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = BookingResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                        "id": "123e4567-e89b-12d3-a456-426614174000",
                                        "event": {
                                            "id": "123e4567-e89b-12d3-a456-426614174001",
                                            "title": "Концерт",
                                            "description": "Рок-концерт",
                                            "dateTime": "2024-12-31T20:00:00Z",
                                            "totalTickets": 100,
                                            "availableTickets": 97,
                                            "coverUrl": "https://example.com/cover.jpg"
                                        },
                                        "customerEmail": "user@example.com",
                                        "ticketCount": 3,
                                        "createdAt": "2024-01-01T12:00:00Z",
                                        "expiryTime": "2024-01-01T12:15:00Z",
                                        "confirmed": false,
                                        "timezone": "UTC"
                                    }
                                    """)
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
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Доступ запрещён",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "ForbiddenError",
                                    value = """
                                            {
                                                "code": "FORBIDDEN",
                                                "level": "error",
                                                "message": "You are not allowed to view the booking",
                                                "details": null
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Бронирование не найдено",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(
                                    name = "NotFoundError",
                                    value = """
                                            {
                                                "code": "BOOKING_NOT_FOUND",
                                                "level": "error",
                                                "message": "Booking with id 123e4567-e89b-12d3-a456-426614174000 not found",
                                                "details": null
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<BookingResponse> getBooking(
            @Parameter(description = "Идентификатор бронирования", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id
    ) {
        Booking booking = bookingService.getBooking(id);
        User currentUser = userService.findUserById(SecurityUtils.getCurrentUserId());

        if (!booking.getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You are not allowed to view the booking");
        }

        BookingResponse response = BookingMapper.toResponse(
                booking,
                eventService.calculateAvailableTickets(booking.getEvent())
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(
            summary = "Получить свои бронирования",
            description = "Возвращает список всех бронирований текущего пользователя с пагинацией"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список бронирований",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Page.class),
                            examples = @ExampleObject(value = """
                                    {
                                        "content": [
                                            {
                                                "id": "123e4567-e89b-12d3-a456-426614174000",
                                                "event": {
                                                    "id": "123e4567-e89b-12d3-a456-426614174001",
                                                    "title": "Концерт",
                                                    "description": "Рок-концерт",
                                                    "dateTime": "2024-12-31T20:00:00Z",
                                                    "totalTickets": 100,
                                                    "availableTickets": 97,
                                                    "coverUrl": "https://example.com/cover.jpg"
                                                },
                                                "customerEmail": "user@example.com",
                                                "ticketCount": 3,
                                                "createdAt": "2024-01-01T12:00:00Z",
                                                "expiryTime": "2024-01-01T12:15:00Z",
                                                "confirmed": false,
                                                "timezone": "UTC"
                                            }
                                        ],
                                        "page": 0,
                                        "size": 10,
                                        "totalElements": 1,
                                        "totalPages": 1
                                    }
                                    """)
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
    public ResponseEntity<Page<BookingResponse>> getBookings(
            @Parameter(description = "Номер страницы (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Поле для сортировки", example = "createdAt")
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Направление сортировки (ASC/DESC)", example = "DESC")
            @RequestParam(defaultValue = "DESC") SortDirection direction
    ) {
        User currentUser = userService.findUserById(SecurityUtils.getCurrentUserId());
        PageRequest pageRequest = new PageRequest(page, size, sortBy, direction);

        Page<Booking> bookingPage = bookingService.getUserBookings(currentUser, pageRequest);

        Page<BookingResponse> responsePage = new Page<>(
                bookingPage.getContent().stream()
                        .map(booking -> BookingMapper.toResponse(
                                booking, eventService.calculateAvailableTickets(booking.getEvent()))
                        ).toList(),
                bookingPage.getPage(),
                bookingPage.getSize(),
                bookingPage.getTotalElements()
        );

        return ResponseEntity.ok(responsePage);
    }
}
