package com.eventmanagement.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.eventmanagement.entity.Event;

public class PublicEventResponse {

    private Long id;
    private String eventName;
    private String description;
    private LocalDate eventDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String venue;
    private String city;
    private String category;
    private String status;

    public PublicEventResponse(Event event) {
        this.id = event.getId();
        this.eventName = event.getEventName();
        this.description = event.getDescription();
        this.eventDate = event.getEventDate();
        this.startTime = event.getStartTime();
        this.endTime = event.getEndTime();
        this.venue = event.getVenue();
        this.city = event.getCity();
        this.category = event.getCategory();
        this.status = event.getStatus();
    }

    public Long getId() { return id; }
    public String getEventName() { return eventName; }
    public String getDescription() { return description; }
    public LocalDate getEventDate() { return eventDate; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public String getVenue() { return venue; }
    public String getCity() { return city; }
    public String getCategory() { return category; }
    public String getStatus() { return status; }
}