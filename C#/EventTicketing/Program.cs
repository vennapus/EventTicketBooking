using EventTicketing.Model;
using EventTicketing.Service;

// ── Set up the venue with events ──────────────────────────────────────
var venueManager = new VenueManager();
venueManager.AddEvent(new Event("EVT-001", "Rock Concert", "Madison Square Garden", 75.00), 500);
venueManager.AddEvent(new Event("EVT-002", "Comedy Night", "Laugh Factory", 35.00), 200);
venueManager.AddEvent(new Event("EVT-003", "Tech Conference", "Convention Center", 150.00), 1000);

var promoService = new PromoService();
var bookingService = new BookingService(venueManager, promoService);

// ── Scenario 1: Basic multi-event booking ─────────────────────────────
// 2 × Rock Concert ($75) + 1 × Comedy Night ($35) = expected $185.00
Console.WriteLine("=== Scenario 1: Basic Multi-Event Booking ===");
var booking1 = new List<TicketRequest>
{
    new TicketRequest("EVT-001", 2),
    new TicketRequest("EVT-002", 1)
};
double total1 = bookingService.ProcessBooking(booking1, null);
Console.WriteLine($"Total: ${total1:F2}  (expected: $185.00)");
Console.WriteLine();

// ── Scenario 2: Booking with promo code ───────────────────────────────
// 3 × Comedy Night ($35) with EARLY10 (10% off) = expected $94.50
Console.WriteLine("=== Scenario 2: Promo Code Booking ===");
var booking2 = new List<TicketRequest>
{
    new TicketRequest("EVT-002", 3)
};
// Dynamically construct the promo code — this is how user input would arrive at runtime
string promoCode = string.Concat("EARLY", "10");
double total2 = bookingService.ProcessBooking(booking2, promoCode);
Console.WriteLine($"Total: ${total2:F2}  (expected: $94.50)");
Console.WriteLine();

// ── Scenario 3: Group discount ────────────────────────────────────────
// 5 × Tech Conference ($150), group discount 8% = expected $690.00
Console.WriteLine("=== Scenario 3: Group Discount Booking ===");
var booking3 = new List<TicketRequest>
{
    new TicketRequest("EVT-003", 5)
};
double total3 = bookingService.ProcessBooking(booking3, null);
Console.WriteLine($"Total: ${total3:F2}  (expected: $690.00)");
Console.WriteLine();

// ── Scenario 4: Batch booking ─────────────────────────────────────────
// Booking A: 1 × Rock Concert (should succeed)
// Booking B: 9999 × Comedy Night (should fail — not enough seats)
// Booking C: 2 × Tech Conference (should succeed)
// Expected: 2 successful results, no exception
Console.WriteLine("=== Scenario 4: Batch Booking ===");
var batch = new List<List<TicketRequest>>
{
    new List<TicketRequest> { new TicketRequest("EVT-001", 1) },
    new List<TicketRequest> { new TicketRequest("EVT-002", 9999) },
    new List<TicketRequest> { new TicketRequest("EVT-003", 2) }
};

try
{
    var batchResults = bookingService.ProcessBatch(batch, null);
    Console.WriteLine($"Batch results: {batchResults.Count} successful bookings (expected: 2)");
    foreach (var kvp in batchResults)
    {
        Console.WriteLine($"  Booking {kvp.Key}: ${kvp.Value:F2}");
    }
}
catch (InvalidOperationException ex)
{
    Console.WriteLine($"ERROR: {ex.GetType().Name} — {ex.Message}");
}
Console.WriteLine();

// ── Scenario 5: Unknown event seat lookup ─────────────────────────────
// Should return 0 for an event not in the catalog, not throw an exception
Console.WriteLine("=== Scenario 5: Unknown Event Seat Lookup ===");
try
{
    int seats = venueManager.GetAvailableSeats("EVT-999");
    Console.WriteLine($"Available seats: {seats}  (expected: 0)");
}
catch (KeyNotFoundException ex)
{
    Console.WriteLine($"ERROR: {ex.GetType().Name} — {ex.Message}");
}
