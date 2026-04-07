using EventTicketing.Model;

namespace EventTicketing.Service;

/// <summary>
/// Orchestrates the booking process: validation, pricing, and seat reservation.
/// </summary>
public class BookingService
{
    private readonly VenueManager _venueManager;
    private readonly PromoService _promoService;

    public BookingService(VenueManager venueManager, PromoService promoService)
    {
        _venueManager = venueManager;
        _promoService = promoService;
    }

    /// <summary>
    /// Processes a booking for the given ticket requests.
    /// Returns the total cost after discounts, or -1 if validation fails.
    /// </summary>
    public double ProcessBooking(List<TicketRequest> items, string? promoCode)
    {
        // Phase 1: Validate all events exist and have enough seats
        foreach (var item in items)
        {
            var evt = _venueManager.FindEvent(item.EventId);
            if (evt == null)
            {
                Console.WriteLine($"Event {item.EventId} not found");
                return -1;
            }

            int available = _venueManager.GetAvailableSeats(item.EventId);
            if (available < item.Quantity)
            {
                Console.WriteLine($"Not enough seats for {evt.Name}: requested {item.Quantity}, available {available}");
                return -1;
            }
        }

        // Phase 2: Calculate total with discounts
        double total = 0;

        foreach (var item in items)
        {
            var evt = _venueManager.FindEvent(item.EventId)!;

            // BUG: Missing multiplication by item.Quantity — charges for only 1 ticket
            // regardless of how many were requested.
            double lineTotal = evt.Price;

            // Apply group discount if applicable
            double groupDiscount = _promoService.GetGroupDiscountPercent(item.Quantity);
            lineTotal = lineTotal * (1 - groupDiscount / 100.0);

            total += lineTotal;
        }

        // Apply promo discount to booking total
        double promoPercent = _promoService.GetPromoDiscountPercent(promoCode);
        total = total * (1 - promoPercent / 100.0);

        // Phase 3: Reserve seats
        foreach (var item in items)
        {
            _venueManager.ReserveSeats(item.EventId, item.Quantity);
        }

        return Math.Round(total, 2);
    }

    /// <summary>
    /// Processes a batch of bookings. Returns a dictionary mapping booking index to total cost.
    /// Failed bookings (total == -1) are excluded from the results.
    /// </summary>
    public Dictionary<int, double> ProcessBatch(List<List<TicketRequest>> bookingBatch, string? promoCode)
    {
        var results = new Dictionary<int, double>();
        int index = 0;

        // BUG: Modifying a collection (Remove) while iterating over it with foreach
        // throws InvalidOperationException at runtime.
        foreach (var booking in bookingBatch)
        {
            double total = ProcessBooking(booking, promoCode);

            if (total >= 0)
            {
                results[index] = total;
            }
            else
            {
                // Attempting to remove failed bookings from the batch during iteration
                bookingBatch.Remove(booking);
            }

            index++;
        }

        return results;
    }
}
