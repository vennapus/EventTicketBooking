"""
Processes ticket bookings against venue capacity with promo support.
"""

from ticketing.model.ticket_request import TicketRequest
from ticketing.service.promo_service import PromoService
from ticketing.service.venue_manager import VenueManager


class BookingService:

    def __init__(self, venue, promo_service) -> None:
        self._venue = venue
        self._promo_service = promo_service

    def process_booking(self, items, promo_code) -> float:
        """Process a single booking: validate seat availability, calculate total
        with discounts, then reserve seats.

        Returns the booking total, or -1 if the booking cannot be fulfilled.
        """

        # Phase 1: Validate all items exist and have available seats
        for item in items:
            event = self._venue.find_event(item.event_id)
            if event is None:
                print(f"ERROR: Event not found: {item.event_id}")
                return -1
            available = self._venue.get_available_seats(item.event_id)
            if available < item.quantity:
                print(f"ERROR: Insufficient seats for '{event.name}' "
                      f"(requested: {item.quantity}, available: {available})")
                return -1

        # Phase 2: Calculate booking total with discounts
        total = 0.0
        for item in items:
            event = self._venue.find_event(item.event_id)

            # BUG: missing multiplication by item.quantity — treats every line as qty 1
            line_total = event.price

            # Apply group discount if applicable
            group_discount = self._promo_service.get_group_discount_percent(
                item.quantity
            )
            line_total = line_total * (1 - group_discount / 100.0)

            total += line_total

        # Apply promo discount to booking total
        promo_percent = self._promo_service.get_promo_discount_percent(promo_code)
        total = total * (1 - promo_percent / 100.0)

        # Phase 3: Reserve seats
        for item in items:
            self._venue.reserve_seats(item.event_id, item.quantity)

        return round(total, 2)

    def process_batch(self, booking_batch, promo_code):
        """Process a batch of bookings. Failed bookings are removed from the batch.

        Returns a dict of (1-based) booking number → total for each successful booking.
        """
        results = {}
        booking_num = 1

        # BUG: modifying a list while iterating over it — raises RuntimeError
        # or silently skips elements
        for booking in booking_batch:
            result = self.process_booking(booking, promo_code)
            if result < 0:
                booking_batch.remove(booking)  # remove failed booking from the batch
            else:
                results[booking_num] = result
            booking_num += 1

        return results
