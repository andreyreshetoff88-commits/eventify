package com.skillbox.eventify.web.controller;

import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.domain.model.Page;
import com.skillbox.eventify.domain.model.PageRequest;
import com.skillbox.eventify.domain.model.SortDirection;
import com.skillbox.eventify.domain.service.EventService;
import com.skillbox.eventify.web.dto.response.ErrorResponse;
import com.skillbox.eventify.web.dto.response.EventResponse;
import com.skillbox.eventify.web.mapper.EventMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Tag(name = "Events", description = "Управление мероприятиями")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventController {
    private final EventService eventService;

    @GetMapping
    @Operation(
            summary = "Получить список мероприятий",
            description = "Возвращает список всех мероприятий с возможностью фильтрации по дате, пагинации и сортировки"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список мероприятий успешно получен",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Page.class),
                            examples = @ExampleObject(value = """
                                    {
                                        "content": [
                                            {
                                                "id": "123e4567-e89b-12d3-a456-426614174000",
                                                "title": "Концерт",
                                                "description": "Рок-концерт",
                                                "dateTime": "2024-12-31T20:00:00Z",
                                                "totalTickets": 100,
                                                "availableTickets": 95,
                                                "coverUrl": "https://example.com/cover.jpg"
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
    public ResponseEntity<Page<EventResponse>> getEvents(
            @Parameter(description = "Номер страницы (0-based)", example = "0")
            @RequestParam(defaultValue = "0")
            int page,
            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10")
            int size,
            @Parameter(description = "Поле для сортировки (dateTime, title, totalTickets)", example = "dateTime")
            @RequestParam(defaultValue = "dateTime")
            String sortBy,
            @Parameter(description = "Направление сортировки (ASC/DESC)", example = "ASC")
            @RequestParam(defaultValue = "ASC")
            SortDirection direction,
            @Parameter(description = "Фильтр: мероприятия после этой даты (ISO 8601)", example = "2024-01-01T00:00:00Z")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,
            @Parameter(description = "Фильтр: мероприятия до этой даты (ISO 8601)", example = "2024-12-31T23:59:59Z")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to
    ) {
        PageRequest pageRequest = new PageRequest(page, size, sortBy, direction);
        Page<Event> eventPage = eventService.getEvents(pageRequest, from, to);

        Page<EventResponse> responsePage = new Page<>(
                eventPage.getContent().stream()
                        .map(event -> EventMapper
                                .toResponse(event, eventService.calculateAvailableTickets(event)))
                        .toList(),
                eventPage.getPage(),
                eventPage.getSize(),
                eventPage.getTotalElements()
        );

        return ResponseEntity.ok(responsePage);
    }

    @GetMapping("{id}")
    @Operation(
            summary = "Получить мероприятие по ID",
            description = "Возвращает мероприятии по ID"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Мероприятие найдено",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = EventResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                        "id": "123e4567-e89b-12d3-a456-426614174000",
                                        "title": "Концерт",
                                        "description": "Рок-концерт",
                                        "dateTime": "2024-12-31T20:00:00Z",
                                        "totalTickets": 100,
                                        "availableTickets": 95,
                                        "coverUrl": "https://example.com/cover.jpg"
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
    public ResponseEntity<EventResponse> getEvent(
            @Parameter(
                    description = "Идентификатор мероприятия (UUID)",
                    required = true,
                    example = "123e4567-e89b-12d3-a456-426614174000"
            )
            @PathVariable UUID id
    ) {
        Event event = eventService.getEvent(id);
        return ResponseEntity.ok(EventMapper
                .toResponse(event, eventService.calculateAvailableTickets(event)));
    }
}
