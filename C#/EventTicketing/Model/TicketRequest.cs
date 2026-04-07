namespace EventTicketing.Model;

/// <summary>
/// Represents a request to book tickets for a specific event.
/// </summary>
public class TicketRequest
{
    public string EventId { get; }
    public int Quantity { get; }

    public TicketRequest(string eventId, int quantity)
    {
        EventId = eventId;
        Quantity = quantity;
    }

    public override string ToString()
    {
        return $"TicketRequest{{EventId='{EventId}', Quantity={Quantity}}}";
    }
}
