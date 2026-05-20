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
        EventResponse eventResponse = new EventResponse();

        eventResponse.setId(event.getId());
        eventResponse.setTitle(event.getTitle());
        eventResponse.setDescription(event.getDescription());
        eventResponse.setDateTime(event.getDateTime());
        eventResponse.setTotalTickets(event.getTotalTickets());
        eventResponse.setCoverUrl(event.getCoverUrl());
        eventResponse.setAvailableTickets(availableTickets);

        return eventResponse;
    }
}
