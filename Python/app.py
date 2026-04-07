"""
Event Ticket Booking System — main entry point.
Demonstrates 5 scenarios that expose the bugs.
"""

from ticketing.model.event import Event
from ticketing.model.ticket_request import TicketRequest
from ticketing.service.promo_service import PromoService
from ticketing.service.venue_manager import VenueManager
from ticketing.service.booking_service import BookingService


def main() -> None:
    print("========================================")
    print("  Event Ticket Booking System")
    print("========================================\n")

    # ── Setup services ─────────────────────────────────────
    venue = VenueManager()
    promo_service = PromoService()
    booking_service = BookingService(venue, promo_service)

    # ── Populate event catalog ──────────────────────────────
    venue.add_event(
        Event("EVT-001", "Rock Concert",
              "Madison Square Garden", 75.00), 500)
    venue.add_event(
        Event("EVT-002", "Comedy Night",
              "Laugh Factory", 35.00), 200)
    venue.add_event(
        Event("EVT-003", "Tech Conference",
              "Convention Center", 150.00), 1000)

    # ─────────────────────────────────────────────────────────
    # Scenario 1: Simple booking, no promo
    # ─────────────────────────────────────────────────────────
    print("--- Scenario 1: Simple booking, no promo ---")
    print("    2x Rock Concert ($75.00) + 1x Comedy Night ($35.00)")

    booking1 = [
        TicketRequest("EVT-001", 2),
        TicketRequest("EVT-002", 1),
    ]
    total1 = booking_service.process_booking(booking1, None)
    print(f"    Result:   ${total1:.2f}")
    print(f"    Expected: $185.00\n")

    # ─────────────────────────────────────────────────────────
    # Scenario 2: Booking with promo code EARLY10
    # ─────────────────────────────────────────────────────────
    print("--- Scenario 2: Booking with EARLY10 promo ---")
    print("    3x Comedy Night ($35.00) with 10% off")

    booking2 = [TicketRequest("EVT-002", 3)]
    # Simulating code entered by user at runtime (non-interned string)
    code = "".join(["E", "A", "R", "L", "Y", "1", "0"])
    total2 = booking_service.process_booking(booking2, code)
    print(f"    Result:   ${total2:.2f}")
    print(f"    Expected: $94.50\n")

    # ─────────────────────────────────────────────────────────
    # Scenario 3: Group booking (exactly 5 tickets — should get 8% group discount)
    # ─────────────────────────────────────────────────────────
    print("--- Scenario 3: Group booking, 5 tickets (8% group discount expected) ---")
    print("    5x Tech Conference ($150.00)")

    booking3 = [TicketRequest("EVT-003", 5)]
    total3 = booking_service.process_booking(booking3, None)
    print(f"    Result:   ${total3:.2f}")
    print(f"    Expected: $690.00\n")

    # ─────────────────────────────────────────────────────────
    # Scenario 4: Batch processing (one booking will fail — insufficient seats)
    # ─────────────────────────────────────────────────────────
    print("--- Scenario 4: Batch processing ---")

    batch: list[list[TicketRequest]] = [
        [TicketRequest("EVT-001", 1)],       # should succeed
        [TicketRequest("EVT-001", 9999)],     # will fail
        [TicketRequest("EVT-002", 1)],        # should succeed
    ]

    try:
        batch_results = booking_service.process_batch(batch, None)
        print(f"    Batch results: {batch_results}")
    except RuntimeError as e:
        print(f"    ERROR: {type(e).__name__} during batch processing!")
    print()

    # ─────────────────────────────────────────────────────────
    # Scenario 5: Seat availability check for unknown event
    # ─────────────────────────────────────────────────────────
    print("--- Scenario 5: Seat availability for unknown event ---")
    try:
        unknown_seats = venue.get_available_seats("EVT-999")
        print(f"    Available seats: {unknown_seats}")
    except KeyError:
        print("    ERROR: KeyError when checking seats for unknown event!")

    print("\n========================================")
    print("  Processing Complete")
    print("========================================")


if __name__ == "__main__":
    main()
