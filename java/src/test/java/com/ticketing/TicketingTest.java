package com.ticketing;

import com.ticketing.model.Event;
import com.ticketing.model.TicketRequest;
import com.ticketing.service.BookingService;
import com.ticketing.service.PromoService;
import com.ticketing.service.VenueManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Event Ticket Booking System.
 */
class TicketingTest {

    private VenueManager venueManager;
    private PromoService promoService;
    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        venueManager = new VenueManager();
        promoService = new PromoService();
        bookingService = new BookingService(venueManager, promoService);

        venueManager.addEvent(new Event("TEST-001", "Test Event A", "Venue A", 50.00), 100);
        venueManager.addEvent(new Event("TEST-002", "Test Event B", "Venue B", 30.00), 50);
        venueManager.addEvent(new Event("TEST-003", "Test Event C", "Venue C", 20.00), 200);
    }

    @Test
    void testReserveSeats() {
        // Reserve 10 from 50 available → 40 remaining
        boolean success = venueManager.reserveSeats("TEST-002", 10);
        assertTrue(success, "Reservation should succeed");
        assertEquals(40, venueManager.getAvailableSeats("TEST-002"),
                "After reserving 10 of 50, should have 40 remaining");
    }

    @Test
    void testConcurrency() throws InterruptedException {
        // Set up an event with exactly 1 seat
        venueManager.addEvent(new Event("RACE-001", "Race Event", "Arena", 10.00), 1);

        int threadCount = 50;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();  // all threads start at the same time
                    boolean reserved = venueManager.reserveSeats("RACE-001", 1);
                    if (reserved) {
                        successCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();   // release all threads
        doneLatch.await();        // wait for all to finish
        executor.shutdown();

        // With the race condition bug, multiple threads may succeed.
        // After fixing with synchronization, exactly 1 should succeed.
        assertEquals(1, successCount.get(),
                "Only 1 of " + threadCount + " threads should successfully reserve the single seat");
    }
}
