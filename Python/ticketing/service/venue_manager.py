"""
Manages the event catalog and seat availability.
Supports concurrent access for seat reservation.
"""

from ticketing.model.event import Event


class VenueManager:

    def __init__(self) -> None:
        self._catalog = {}
        self._seats = {}

    def add_event(self, event: Event, available_seats: int) -> None:
        self._catalog[event.event_id] = event
        self._seats[event.event_id] = available_seats

    def find_event(self, event_id: str):
        return self._catalog.get(event_id)

    def get_available_seats(self, event_id: str) -> int:
        """Return the number of available seats for a given event."""
        # BUG: dict[key] raises KeyError for unknown keys instead of returning 0
        return self._seats[event_id]

    def reserve_seats(self, event_id: str, quantity: int) -> bool:
        """Attempt to reserve the requested number of seats.
        Returns True if the reservation was successful, False if insufficient seats."""
        # BUG: check-then-act is not atomic — race condition under threading
        available = self._seats.get(event_id, 0)
        if available >= quantity:
            self._seats[event_id] = available - quantity
            return True
        return False

    def get_all_events(self):
        return list(self._catalog.values())
