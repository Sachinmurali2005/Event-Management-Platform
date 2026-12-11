package com.eventmanagement.service;

import java.util.UUID;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eventmanagement.dto.RegistrationRequest;
import com.eventmanagement.dto.RegistrationResponse;
import com.eventmanagement.entity.Event;
import com.eventmanagement.entity.Ticket;
import com.eventmanagement.entity.Registration;
import com.eventmanagement.repository.EventRepository;
import com.eventmanagement.repository.TicketRepository;
import com.eventmanagement.repository.RegistrationRepository;

@Service
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;

    public RegistrationService(
            RegistrationRepository registrationRepository,
            EventRepository eventRepository,
            TicketRepository ticketRepository) {

        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.ticketRepository = ticketRepository;
    }

    // Participant Registration
    @Transactional
    public RegistrationResponse registerParticipant(
            Long eventId,
            RegistrationRequest request) {

        // Check whether event exists and is published
        Event event = eventRepository
                .findByIdAndStatus(eventId, "PUBLISHED")
                .orElseThrow(() ->
                        new RuntimeException("Published event not found"));

        // Find selected ticket
        Ticket ticket = ticketRepository
                .findById(request.getTicketId())
                .orElseThrow(() ->
                        new RuntimeException("Ticket not found"));

        // Check whether ticket belongs to this event
        if (!ticket.getEvent().getId().equals(eventId)) {
            throw new RuntimeException(
                    "Ticket does not belong to this event");
        }

        // Check ticket availability
        if (ticket.getSoldQuantity() >= ticket.getTotalQuantity()) {
            throw new RuntimeException("Tickets are sold out");
        }

        // Increase sold quantity
        ticket.setSoldQuantity(ticket.getSoldQuantity() + 1);
        ticketRepository.save(ticket);

        // Create registration
        Registration registration = new Registration();

        registration.setParticipantName(request.getParticipantName());
        registration.setEmail(request.getEmail());
        registration.setPhone(request.getPhone());
        registration.setEvent(event);
        registration.setTicket(ticket);

        // Generate unique registration code
        registration.setRegistrationCode(
                "EVT-" + UUID.randomUUID()
                        .toString().substring(0, 8).toUpperCase());

        Registration savedRegistration =
                registrationRepository.save(registration);

        return new RegistrationResponse(savedRegistration);
    }

    // Get all registrations for logged-in organization
    public List<RegistrationResponse> getAllRegistrations(String email) {

        return registrationRepository
                .findByEvent_Organization_Email(email)
                .stream()
                .map(RegistrationResponse::new)
                .toList();
    }
}