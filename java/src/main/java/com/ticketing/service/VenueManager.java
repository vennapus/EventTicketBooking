package com.ticketing.service;

import com.ticketing.model.Event;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages the event catalog and seat availability.
 */
public class VenueManager {

    private final Map<String, Event> catalog = new HashMap<>();
    private final Map<String, Integer> seats = new HashMap<>();

    /**
     * Adds an event to the catalog with the given number of available seats.
     *
     * @param event the event to add
     * @param availableSeats the initial number of seats available
     */
    public void addEvent(Event event, int availableSeats) {
        catalog.put(event.getEventId(), event);
        seats.put(event.getEventId(), availableSeats);
    }

    /**
     * Finds an event by its ID.
     *
     * @param eventId the event ID to look up
     * @return the Event, or null if not found
     */
    public Event findEvent(String eventId) {
        return catalog.get(eventId);
    }

    /**
     * Returns the number of available seats for an event.
     * Should return 0 for unknown events.
     *
     * @param eventId the event ID
     * @return the number of available seats
     */
    public int getAvailableSeats(String eventId) {
        // BUG: seats.get(eventId) returns null for unknown keys.
        // Auto-unboxing null Integer to int throws NullPointerException.
        // Should use getOrDefault(eventId, 0) instead.
        return seats.get(eventId);
    }

    /**
     * Reserves the specified number of seats for an event.
     *
     * @param eventId  the event ID
     * @param quantity the number of seats to reserve
     * @return true if the reservation was successful, false otherwise
     */
    public boolean reserveSeats(String eventId, int quantity) {
        // BUG: Non-atomic check-then-act. In a concurrent environment, two threads
        // could both read the same "available" value, both pass the check, and both
        // write back — overselling seats.
        int available = seats.getOrDefault(eventId, 0);
        if (available >= quantity) {
            seats.put(eventId, available - quantity);
            return true;
        }
        return false;
    }

    /**
     * Returns a list of all events in the catalog.
     *
     * @return list of all events
     */
    public List<Event> getAllEvents() {
        return new ArrayList<>(catalog.values());
    }
}
