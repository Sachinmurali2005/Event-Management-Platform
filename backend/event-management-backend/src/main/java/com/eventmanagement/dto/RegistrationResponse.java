package com.eventmanagement.dto;

import java.time.LocalDateTime;
import com.eventmanagement.entity.Registration;

public class RegistrationResponse {

    private String registrationCode;
    private String participantName;
    private String email;
    private String phone;
    private String eventName;
    private String ticketName;
    private LocalDateTime registrationDate;

    public RegistrationResponse(Registration registration) {

        this.registrationCode = registration.getRegistrationCode();
        this.participantName = registration.getParticipantName();
        this.email = registration.getEmail();
        this.phone = registration.getPhone();
        this.eventName = registration.getEvent().getEventName();
        this.ticketName = registration.getTicket().getTicketName();
        this.registrationDate = registration.getRegistrationDate();
    }

    public String getRegistrationCode() {
        return registrationCode;
    }

    public String getParticipantName() {
        return participantName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getEventName() {
        return eventName;
    }

    public String getTicketName() {
        return ticketName;
    }

    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }
}