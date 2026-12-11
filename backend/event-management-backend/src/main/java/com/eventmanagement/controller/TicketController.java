package com.eventmanagement.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.eventmanagement.dto.TicketRequest;
import com.eventmanagement.dto.TicketResponse;
import com.eventmanagement.service.TicketService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = "http://localhost:5173")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // Create ticket
    @PostMapping("/create/{eventId}")
    public ResponseEntity<TicketResponse> createTicket(
            @PathVariable Long eventId,
            @Valid @RequestBody TicketRequest request,
            Authentication authentication) {

        TicketResponse ticket = ticketService.createTicket(
                eventId,
                request,
                authentication.getName());

        return new ResponseEntity<>(ticket, HttpStatus.CREATED);
    }

    // Organization: Get tickets
    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<TicketResponse>> getTickets(
            @PathVariable Long eventId,
            Authentication authentication) {

        List<TicketResponse> tickets = ticketService.getTickets(
                eventId,
                authentication.getName());

        return ResponseEntity.ok(tickets);
    }

    // Public: Get tickets
    @GetMapping("/public/event/{eventId}")
    public ResponseEntity<List<TicketResponse>> getPublicTickets(
            @PathVariable Long eventId) {

        List<TicketResponse> tickets =
                ticketService.getPublicTickets(eventId);

        return ResponseEntity.ok(tickets);
    }
}