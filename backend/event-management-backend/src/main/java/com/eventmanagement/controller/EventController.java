package com.eventmanagement.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.eventmanagement.dto.EventRequest;
import com.eventmanagement.entity.Event;
import com.eventmanagement.service.EventService;
import com.eventmanagement.dto.PublicEventResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "http://localhost:5173")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    // Create Event
    @PostMapping("/create")
    public ResponseEntity<Event> createEvent(
            @Valid @RequestBody EventRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        Event event = eventService.createEvent(request, email);

        return new ResponseEntity<>(event, HttpStatus.CREATED);
    }

    // Fetch All Events
    @GetMapping("/all")
    public ResponseEntity<List<Event>> getAllEvents(
            Authentication authentication) {

        String email = authentication.getName();

        List<Event> events = eventService.getAllEvents(email);

        return ResponseEntity.ok(events);
    }

    // Update Event
    @PutMapping("/update/{id}")
    public ResponseEntity<Event> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        Event updatedEvent =
                eventService.updateEvent(id, request, email);

        return ResponseEntity.ok(updatedEvent);
    }
    @DeleteMapping("/delete/{id}")
public ResponseEntity<String> deleteEvent(
        @PathVariable Long id,
        Authentication authentication) {

    String email = authentication.getName();

    String response = eventService.deleteEvent(id, email);

    return ResponseEntity.ok(response);
}
@PutMapping("/publish/{id}")
public ResponseEntity<Event> publishEvent(
        @PathVariable Long id,
        Authentication authentication) {

    String email = authentication.getName();

    Event event = eventService.publishEvent(id, email);

    return ResponseEntity.ok(event);
}
@GetMapping("/public/all")
public ResponseEntity<List<Event>> getPublishedEvents() {

    List<Event> events = eventService.getPublishedEvents();

    return ResponseEntity.ok(events);
}
@GetMapping("/public/{id}")
public ResponseEntity<PublicEventResponse> getPublicEventById(
        @PathVariable Long id) {

    PublicEventResponse event = eventService.getPublicEventById(id);

    return ResponseEntity.ok(event);
}
}