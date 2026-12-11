package com.eventmanagement.service;

import org.springframework.stereotype.Service;

import com.eventmanagement.dto.EventRequest;
import com.eventmanagement.dto.PublicEventResponse;
import com.eventmanagement.entity.Event;
import com.eventmanagement.entity.Organization;
import com.eventmanagement.repository.EventRepository;
import com.eventmanagement.repository.OrganizationRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final OrganizationRepository organizationRepository;

    public EventService(
            EventRepository eventRepository,
            OrganizationRepository organizationRepository) {

        this.eventRepository = eventRepository;
        this.organizationRepository = organizationRepository;
    }

    public Event createEvent(EventRequest request, String email) {

        // Find the logged-in organization
        Organization organization = organizationRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Organization not found"));

        // Create new event
        Event event = new Event();

        event.setEventName(request.getEventName());
        event.setDescription(request.getDescription());
        event.setEventDate(request.getEventDate());
        event.setStartTime(request.getStartTime());
        event.setEndTime(request.getEndTime());
        event.setVenue(request.getVenue());
        event.setCity(request.getCity());
        event.setCategory(request.getCategory());

        // Connect event with organization
        event.setOrganization(organization);

        // Save event in database
        return eventRepository.save(event);
    }
    public List<Event> getAllEvents(String email) {

    return eventRepository.findByOrganization_Email(email);
}
public Event updateEvent(Long id, EventRequest request, String email) {

    // Find event belonging to the logged-in organization
    Event event = eventRepository.findByIdAndOrganization_Email(id, email)
            .orElseThrow(() ->
                    new RuntimeException("Event not found"));

    event.setEventName(request.getEventName());
    event.setDescription(request.getDescription());
    event.setEventDate(request.getEventDate());
    event.setStartTime(request.getStartTime());
    event.setEndTime(request.getEndTime());
    event.setVenue(request.getVenue());
    event.setCity(request.getCity());
    event.setCategory(request.getCategory());

    return eventRepository.save(event);
}
public String deleteEvent(Long id, String email) {

    Event event = eventRepository
            .findByIdAndOrganization_Email(id, email)
            .orElseThrow(() ->
                    new RuntimeException("Event not found"));

    eventRepository.delete(event);

    return "Event deleted successfully";
}
public Event publishEvent(Long id, String email) {

    Event event = eventRepository
            .findByIdAndOrganization_Email(id, email)
            .orElseThrow(() -> new RuntimeException("Event not found"));

    event.setStatus("PUBLISHED");

    return eventRepository.save(event);
}
public List<Event> getPublishedEvents() {

    return eventRepository.findByStatus("PUBLISHED");
}
// public Event getPublicEventById(Long id) {

//     return eventRepository.findByIdAndStatus(id, "PUBLISHED")
//             .orElseThrow(() ->
//                 new RuntimeException("Published event not found"));
// }
public PublicEventResponse getPublicEventById(Long id) {

    Event event = eventRepository
            .findByIdAndStatus(id, "PUBLISHED")
            .orElseThrow(() ->
        new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Published event not found"));

    return new PublicEventResponse(event);
}
}