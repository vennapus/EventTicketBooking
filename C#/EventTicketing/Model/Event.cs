namespace EventTicketing.Model;

/// <summary>
/// Represents an event available for ticket booking.
/// </summary>
public class Event
{
    public string EventId { get; }
    public string Name { get; }
    public string Venue { get; }
    public double Price { get; }

    public Event(string eventId, string name, string venue, double price)
    {
        EventId = eventId;
        Name = name;
        Venue = venue;
        Price = price;
    }

    public override string ToString()
    {
        return $"Event{{EventId='{EventId}', Name='{Name}', Venue='{Venue}', Price={Price:F2}}}";
    }
}
