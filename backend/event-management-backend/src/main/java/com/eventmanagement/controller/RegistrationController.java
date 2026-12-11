
package com.eventmanagement.controller;

import java.util.List;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.eventmanagement.dto.RegistrationRequest;
import com.eventmanagement.dto.RegistrationResponse;
import com.eventmanagement.service.RegistrationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/registrations")
@CrossOrigin(origins = "http://localhost:5173")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(
            RegistrationService registrationService) {

        this.registrationService = registrationService;
    }

    // Participant Registration
    @PostMapping("/register/{eventId}")
    public ResponseEntity<RegistrationResponse> registerParticipant(
            @PathVariable Long eventId,
            @Valid @RequestBody RegistrationRequest request) {

        RegistrationResponse response =
                registrationService.registerParticipant(
                        eventId, request);

        return new ResponseEntity<>(
                response, HttpStatus.CREATED);
    }

    // Get All Registrations
    @GetMapping("/all")
    public ResponseEntity<List<RegistrationResponse>> getAllRegistrations(
            Authentication authentication) {

        List<RegistrationResponse> registrations =
                registrationService.getAllRegistrations(
                        authentication.getName());

        return ResponseEntity.ok(registrations);
    }

    // Export Registrations as CSV
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportRegistrations(
            Authentication authentication) {

        List<RegistrationResponse> registrations =
                registrationService.getAllRegistrations(
                        authentication.getName());

        StringBuilder csv = new StringBuilder();

csv.append("Registration ID,Participant Name,Email,Phone,Event,Ticket,Registration Date\n");
        for (RegistrationResponse r : registrations) {

            csv.append(r.getRegistrationCode()).append(",");
            csv.append(r.getParticipantName()).append(",");
            csv.append(r.getEmail()).append(",");
            csv.append(r.getPhone()).append(",");
            csv.append(r.getEventName()).append(",");
            csv.append(r.getTicketName()).append(",");
            csv.append(r.getRegistrationDate()).append("\n");
        }

        byte[] data = csv.toString()
                .getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=registrations.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(data);
    }
}
