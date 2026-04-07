package com.ticketing.model;

/**
 * Immutable model representing a request to book tickets for a specific event.
 */
public final class TicketRequest {

    private final String eventId;
    private final int quantity;

    public TicketRequest(String eventId, int quantity) {
        this.eventId = eventId;
        this.quantity = quantity;
    }

    public String getEventId() {
        return eventId;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return String.format("TicketRequest{eventId='%s', quantity=%d}", eventId, quantity);
    }
}
