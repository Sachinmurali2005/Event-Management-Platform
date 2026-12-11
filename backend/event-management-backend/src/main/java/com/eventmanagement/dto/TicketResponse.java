package com.eventmanagement.dto;

import java.math.BigDecimal;

import com.eventmanagement.entity.Ticket;

public class TicketResponse {

    private Long id;
    private String ticketName;
    private String description;
    private BigDecimal price;
    private Integer totalQuantity;
    private Integer soldQuantity;
    private Integer availableQuantity;

    public TicketResponse(Ticket ticket) {
        this.id = ticket.getId();
        this.ticketName = ticket.getTicketName();
        this.description = ticket.getDescription();
        this.price = ticket.getPrice();
        this.totalQuantity = ticket.getTotalQuantity();
        this.soldQuantity = ticket.getSoldQuantity();
        this.availableQuantity =
                ticket.getTotalQuantity() - ticket.getSoldQuantity();
    }

    public Long getId() { return id; }
    public String getTicketName() { return ticketName; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public Integer getTotalQuantity() { return totalQuantity; }
    public Integer getSoldQuantity() { return soldQuantity; }
    public Integer getAvailableQuantity() { return availableQuantity; }
}