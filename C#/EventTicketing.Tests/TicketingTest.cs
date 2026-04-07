using Xunit;
using EventTicketing.Model;
using EventTicketing.Service;

namespace EventTicketing.Tests;

/// <summary>
/// Tests for the Event Ticket Booking System.
/// </summary>
public class TicketingTest
{
    private readonly VenueManager _venueManager;
    private readonly PromoService _promoService;
    private readonly BookingService _bookingService;

    public TicketingTest()
    {
        _venueManager = new VenueManager();
        _venueManager.AddEvent(new Event("TEST-001", "Test Event A", "Venue A", 50.00), 100);
        _venueManager.AddEvent(new Event("TEST-002", "Test Event B", "Venue B", 30.00), 50);
        _venueManager.AddEvent(new Event("TEST-003", "Test Event C", "Venue C", 20.00), 200);

        _promoService = new PromoService();
        _bookingService = new BookingService(_venueManager, _promoService);
    }

    [Fact]
    public void ReserveSeats()
    {
        // Reserve 10 seats from TEST-002 (50 available) -> 40 remaining
        bool success = _venueManager.ReserveSeats("TEST-002", 10);
        Assert.True(success);
        Assert.Equal(40, _venueManager.GetAvailableSeats("TEST-002"));
    }

    [Fact]
    public void ConcurrentReservation()
    {
        // Set up an event with exactly 1 seat
        _venueManager.AddEvent(new Event("RACE-001", "Race Event", "Race Venue", 10.00), 1);

        int threadCount = 50;
        int successCount = 0;

        using var barrier = new Barrier(threadCount);
        using var startSignal = new ManualResetEventSlim(false);

        var threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++)
        {
            threads[i] = new Thread(() =>
            {
                barrier.SignalAndWait();   // Wait for all threads to be ready
                startSignal.Wait();        // Wait for the go signal

                if (_venueManager.ReserveSeats("RACE-001", 1))
                {
                    Interlocked.Increment(ref successCount);
                }
            });
            threads[i].Start();
        }

        // Fire all threads at once
        startSignal.Set();

        // Wait for all threads to complete
        foreach (var thread in threads)
        {
            thread.Join();
        }

        // With proper synchronization, exactly 1 thread should succeed.
        // Due to the race condition bug, multiple threads may succeed.
        Assert.Equal(1, successCount);
    }
}
