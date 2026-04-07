package com.ticketing.service;

import com.ticketing.model.Event;
import com.ticketing.model.TicketRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Orchestrates the booking workflow: validation, pricing, and seat reservation.
 */
public class BookingService {

    private final VenueManager venueManager;
    private final PromoService promoService;

    public BookingService(VenueManager venueManager, PromoService promoService) {
        this.venueManager = venueManager;
        this.promoService = promoService;
    }

    /**
     * Processes a booking for the given ticket requests, optionally applying a promo code.
     *
     * @param items     list of ticket requests (event + quantity)
     * @param promoCode optional promo code (null for none)
     * @return the total price after discounts, or -1 if the booking cannot be fulfilled
     */
    public double processBooking(List<TicketRequest> items, String promoCode) {
        // Phase 1: Validate — ensure all events exist and have enough seats
        for (TicketRequest item : items) {
            Event event = venueManager.findEvent(item.getEventId());
            if (event == null) {
                System.out.println("Event not found: " + item.getEventId());
                return -1;
            }
            int available = venueManager.getAvailableSeats(item.getEventId());
            if (available < item.getQuantity()) {
                System.out.println("Not enough seats for " + event.getName()
                        + " (requested " + item.getQuantity() + ", available " + available + ")");
                return -1;
            }
        }

        // Phase 2: Calculate total with discounts
        double total = 0;
        for (TicketRequest item : items) {
            Event event = venueManager.findEvent(item.getEventId());

            // Calculate line total
            double lineTotal = event.getPrice();

            // Apply group discount if applicable
            double groupDiscount = promoService.getGroupDiscountPercent(item.getQuantity());
            lineTotal = lineTotal * (1 - groupDiscount / 100.0);

            total += lineTotal;
        }

        // Apply promo discount to booking total
        double promoPercent = promoService.getPromoDiscountPercent(promoCode);
        total = total * (1 - promoPercent / 100.0);

        // Phase 3: Reserve seats
        for (TicketRequest item : items) {
            venueManager.reserveSeats(item.getEventId(), item.getQuantity());
        }

        return Math.round(total * 100.0) / 100.0;
    }

    /**
     * Processes a batch of bookings.
     *
     * @param bookingBatch list of bookings, each a list of ticket requests
     * @param promoCode    optional promo code applied to all bookings
     * @return map of booking index to total (only successful bookings)
     */
    public Map<Integer, Double> processBatch(List<List<TicketRequest>> bookingBatch, String promoCode) {
        Map<Integer, Double> results = new HashMap<>();
        int index = 0;
        // BUG: Calls bookingBatch.remove(booking) inside a for-each loop over
        // bookingBatch, which causes ConcurrentModificationException.
        for (List<TicketRequest> booking : bookingBatch) {
            double total = processBooking(booking, promoCode);
            if (total >= 0) {
                results.put(index, total);
            } else {
                // Attempt to remove failed bookings from the batch — but modifying
                // a collection while iterating over it throws ConcurrentModificationException.
                bookingBatch.remove(booking);
            }
            index++;
        }
        return results;
    }
}
