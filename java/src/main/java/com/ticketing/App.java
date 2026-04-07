package com.ticketing;

import com.ticketing.model.Event;
import com.ticketing.model.TicketRequest;
import com.ticketing.service.BookingService;
import com.ticketing.service.PromoService;
import com.ticketing.service.VenueManager;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.Map;

/**
 * Entry point for the Event Ticket Booking application.
 * Runs five scenarios to demonstrate the system (and its bugs).
 */
public class App {

    public static void main(String[] args) {
        // Set up services
        VenueManager venueManager = new VenueManager();
        PromoService promoService = new PromoService();
        BookingService bookingService = new BookingService(venueManager, promoService);

        // Populate the event catalog
        venueManager.addEvent(new Event("EVT-001", "Rock Concert", "Madison Square Garden", 75.00), 500);
        venueManager.addEvent(new Event("EVT-002", "Comedy Night", "Laugh Factory", 35.00), 200);
        venueManager.addEvent(new Event("EVT-003", "Tech Conference", "Convention Center", 150.00), 1000);

        System.out.println("=== Event Ticket Booking System ===\n");

        // ---------------------------------------------------------------
        // Scenario 1: Basic multi-event booking (no discounts)
        // 2x Rock Concert ($75) + 1x Comedy Night ($35) = expected $185.00
        // ---------------------------------------------------------------
        System.out.println("--- Scenario 1: Basic multi-event booking ---");
        List<TicketRequest> order1 = List.of(
                new TicketRequest("EVT-001", 2),
                new TicketRequest("EVT-002", 1)
        );
        double total1 = bookingService.processBooking(order1, null);
        System.out.printf("Total: $%.2f  (expected $185.00)%n%n", total1);

        // ---------------------------------------------------------------
        // Scenario 2: Promo code booking
        // 3x Comedy Night ($35) with EARLY10 (10% off) = expected $94.50
        // Using new String("EARLY10") to expose the == vs .equals() bug.
        // ---------------------------------------------------------------
        System.out.println("--- Scenario 2: Promo code booking ---");
        List<TicketRequest> order2 = List.of(
                new TicketRequest("EVT-002", 3)
        );
        String promoCode = new String("EARLY10");
        double total2 = bookingService.processBooking(order2, promoCode);
        System.out.printf("Total: $%.2f  (expected $94.50)%n%n", total2);

        // ---------------------------------------------------------------
        // Scenario 3: Group discount booking
        // 5x Tech Conference ($150), 8% group discount = expected $690.00
        // ---------------------------------------------------------------
        System.out.println("--- Scenario 3: Group discount booking ---");
        List<TicketRequest> order3 = List.of(
                new TicketRequest("EVT-003", 5)
        );
        double total3 = bookingService.processBooking(order3, null);
        System.out.printf("Total: $%.2f  (expected $690.00)%n%n", total3);

        // ---------------------------------------------------------------
        // Scenario 4: Batch booking (triggers ConcurrentModificationException)
        // Batch contains 3 bookings: 1 fail (qty 9999), then 2 successes
        // ---------------------------------------------------------------
        System.out.println("--- Scenario 4: Batch booking ---");
        List<List<TicketRequest>> batch = new ArrayList<>();
        batch.add(List.of(new TicketRequest("EVT-002", 9999)));  // will fail — not enough seats
        batch.add(List.of(new TicketRequest("EVT-001", 1)));
        batch.add(List.of(new TicketRequest("EVT-003", 1)));
        try {
            Map<Integer, Double> batchResults = bookingService.processBatch(batch, null);
            System.out.println("Batch results: " + batchResults);
            System.out.println("Expected: 2 successful bookings (no exception)\n");
        } catch (ConcurrentModificationException e) {
            System.out.println("ERROR: ConcurrentModificationException — " + e.getMessage());
            System.out.println("Expected: 2 successful bookings (no exception)\n");
        }

        // ---------------------------------------------------------------
        // Scenario 5: Unknown event seat lookup (triggers NullPointerException)
        // ---------------------------------------------------------------
        System.out.println("--- Scenario 5: Unknown event seat lookup ---");
        try {
            int seats = venueManager.getAvailableSeats("EVT-999");
            System.out.printf("Available seats: %d  (expected 0, no exception)%n", seats);
        } catch (NullPointerException e) {
            System.out.println("ERROR: NullPointerException — " + e.getMessage());
            System.out.println("Expected: Available seats: 0 (no exception)");
        }
    }
}
