package com.skillbox.eventify.web.mapper;

import com.skillbox.eventify.domain.entity.Event;
import com.skillbox.eventify.web.dto.requests.CreateEventRequest;
import com.skillbox.eventify.web.dto.requests.UpdateEventRequest;
import com.skillbox.eventify.web.dto.response.EventResponse;

public class EventMapper {

    public static Event toEntity(CreateEventRequest request) {
        Event event = new Event();
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setDateTime(request.getDateTime());
        event.setTotalTickets(request.getTotalTickets());
        event.setCoverUrl(request.getCoverUrl());
        return event;
    }

    public static Event toEntity(UpdateEventRequest request) {
        Event event = new Event();
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setDateTime(request.getDateTime());
        event.setTotalTickets(request.getTotalTickets());
        event.setCoverUrl(request.getCoverUrl());
        return event;
    }

    public static EventResponse toResponse(Event event, int availableTickets) {
        EventResponse response = new EventResponse();
        response.setId(event.getId());
        response.setTitle(event.getTitle());
        response.setDescription(event.getDescription());
        response.setDateTime(event.getDateTime());
        response.setTotalTickets(event.getTotalTickets());
        response.setAvailableTickets(availableTickets);
        response.setCoverUrl(event.getCoverUrl());
        return response;
    }
}