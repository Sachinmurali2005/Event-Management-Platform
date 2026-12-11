package com.eventmanagement.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.eventmanagement.dto.TicketRequest;
import com.eventmanagement.dto.TicketResponse;
import com.eventmanagement.entity.Event;
import com.eventmanagement.entity.Ticket;
import com.eventmanagement.repository.EventRepository;
import com.eventmanagement.repository.TicketRepository;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;

    public TicketService(
            TicketRepository ticketRepository,
            EventRepository eventRepository) {

        this.ticketRepository = ticketRepository;
        this.eventRepository = eventRepository;
    }

    // Create ticket category
    public TicketResponse createTicket(
            Long eventId,
            TicketRequest request,
            String email) {

        Event event = eventRepository
                .findByIdAndOrganization_Email(eventId, email)
                .orElseThrow(() ->
                        new RuntimeException("Event not found"));

        Ticket ticket = new Ticket();

        ticket.setTicketName(request.getTicketName());
        ticket.setDescription(request.getDescription());
        ticket.setPrice(request.getPrice());
        ticket.setTotalQuantity(request.getTotalQuantity());
        ticket.setEvent(event);

        Ticket savedTicket = ticketRepository.save(ticket);

        return new TicketResponse(savedTicket);
    }

    // Organization: Get tickets
    public List<TicketResponse> getTickets(
            Long eventId,
            String email) {

        Event event = eventRepository
                .findByIdAndOrganization_Email(eventId, email)
                .orElseThrow(() ->
                        new RuntimeException("Event not found"));

        return ticketRepository.findByEvent_Id(event.getId())
                .stream()
                .map(TicketResponse::new)
                .toList();
    }

    // Public: Get tickets for published events
    public List<TicketResponse> getPublicTickets(Long eventId) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new RuntimeException("Event not found"));

        if (!"PUBLISHED".equalsIgnoreCase(event.getStatus())) {
            throw new RuntimeException("Event is not published");
        }

        return ticketRepository.findByEvent_Id(eventId)
                .stream()
                .map(TicketResponse::new)
                .toList();
    }
}