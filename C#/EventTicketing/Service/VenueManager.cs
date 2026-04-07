using EventTicketing.Model;

namespace EventTicketing.Service;

/// <summary>
/// Manages the event catalog and seat availability.
/// </summary>
public class VenueManager
{
    private readonly Dictionary<string, Event> _catalog = new();
    private readonly Dictionary<string, int> _seats = new();

    /// <summary>
    /// Adds an event to the catalog with the given number of seats.
    /// </summary>
    public void AddEvent(Event evt, int seats)
    {
        _catalog[evt.EventId] = evt;
        _seats[evt.EventId] = seats;
    }

    /// <summary>
    /// Finds an event by its ID. Returns null if not found.
    /// </summary>
    public Event? FindEvent(string eventId)
    {
        _catalog.TryGetValue(eventId, out var evt);
        return evt;
    }

    /// <summary>
    /// Returns the number of available seats for the given event.
    /// Should return 0 for unknown events.
    /// </summary>
    public int GetAvailableSeats(string eventId)
    {
        // BUG: Direct indexer access throws KeyNotFoundException for unknown event IDs.
        // Should use TryGetValue and return 0 if the event is not found.
        return _seats[eventId];
    }

    /// <summary>
    /// Reserves the specified number of seats for the given event.
    /// Returns true if successful, false if insufficient seats.
    /// </summary>
    public bool ReserveSeats(string eventId, int quantity)
    {
        // BUG: Non-atomic check-then-act — reading available, checking, and writing
        // are separate operations with no synchronization. Under concurrent access,
        // multiple threads could read the same seat count before any of them update it,
        // leading to overselling.
        int available = _seats[eventId];
        if (available >= quantity)
        {
            _seats[eventId] = available - quantity;
            return true;
        }
        return false;
    }

    /// <summary>
    /// Returns a list of all events in the catalog.
    /// </summary>
    public List<Event> GetAllEvents()
    {
        return new List<Event>(_catalog.Values);
    }
}
