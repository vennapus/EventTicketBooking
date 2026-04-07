package com.ticketing.model;

/**
 * Immutable model representing an event in the ticketing system.
 */
public final class Event {

    private final String eventId;
    private final String name;
    private final String venue;
    private final double price;

    public Event(String eventId, String name, String venue, double price) {
        this.eventId = eventId;
        this.name = name;
        this.venue = venue;
        this.price = price;
    }

    public String getEventId() {
        return eventId;
    }

    public String getName() {
        return name;
    }

    public String getVenue() {
        return venue;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return String.format("Event{id='%s', name='%s', venue='%s', price=%.2f}",
                eventId, name, venue, price);
    }
}
