import threading
from concurrent.futures import ThreadPoolExecutor, as_completed

import pytest

from ticketing.model.event import Event
from ticketing.model.ticket_request import TicketRequest
from ticketing.service.promo_service import PromoService
from ticketing.service.venue_manager import VenueManager
from ticketing.service.booking_service import BookingService


@pytest.fixture
def services():
    """Set up venue, promo service, and booking service for each test."""
    venue = VenueManager()
    promo_service = PromoService()
    booking_service = BookingService(venue, promo_service)

    venue.add_event(Event("TEST-001", "Test Concert", "Test Venue A", 50.00), 100)
    venue.add_event(Event("TEST-002", "Test Show", "Test Venue B", 30.00), 50)
    venue.add_event(Event("TEST-003", "Test Meetup", "Test Venue C", 20.00), 200)

    return venue, promo_service, booking_service


# ==================== Venue / Seat Tests ====================


class TestVenue:

    def test_reserve_seats_decrements_correctly(self, services):
        venue, _, _ = services
        assert venue.reserve_seats("TEST-002", 10) is True
        assert venue.get_available_seats("TEST-002") == 40


# ==================== Concurrency Tests ====================


class TestConcurrency:

    def test_concurrent_reservations_should_not_oversell(self, services):
        """Only 1 seat available — exactly 1 of 50 threads should succeed."""
        venue, _, _ = services
        venue.add_event(Event("EVT-RACE", "Race Condition Show", "Test Venue", 10.00), 1)

        thread_count = 50
        barrier = threading.Barrier(thread_count)
        success_count = 0
        lock = threading.Lock()

        def try_reserve():
            nonlocal success_count
            barrier.wait()  # all threads start simultaneously
            if venue.reserve_seats("EVT-RACE", 1):
                with lock:
                    success_count += 1

        with ThreadPoolExecutor(max_workers=thread_count) as executor:
            futures = [executor.submit(try_reserve) for _ in range(thread_count)]
            for f in as_completed(futures):
                f.result()  # propagate exceptions

        assert success_count == 1, (
            f"Only 1 reservation should succeed when seats is 1, "
            f"but {success_count} succeeded (race condition!)"
        )
