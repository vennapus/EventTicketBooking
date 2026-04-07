namespace EventTicketing.Service;

/// <summary>
/// Manages promotional codes and group discount logic.
/// </summary>
public class PromoService
{
    private readonly Dictionary<string, int> _promoCodes = new()
    {
        { "EARLY10", 10 },
        { "VIP20", 20 },
        { "HALFPRICE", 50 }
    };

    /// <summary>
    /// Returns the discount percentage for the given promo code, or 0 if invalid/null.
    /// </summary>
    public double GetPromoDiscountPercent(string? code)
    {
        if (code == null) return 0.0;

        foreach (var entry in _promoCodes)
        {
            // BUG: ReferenceEquals compares object references, not string content.
            // Dynamically constructed strings (e.g., string.Concat("EARLY", "10"))
            // will have a different reference than the dictionary key.
            if (ReferenceEquals(entry.Key, code))
            {
                return entry.Value;
            }
        }

        return 0.0;
    }

    /// <summary>
    /// Returns the group discount percentage. Groups of 5 or more get 8% off.
    /// </summary>
    public double GetGroupDiscountPercent(int quantity)
    {
        // BUG: Uses > instead of >= so groups of exactly 5 don't get the discount.
        // The doc comment says "5 or more" but the code requires more than 5.
        if (quantity > 5)
        {
            return 8.0;
        }
        return 0.0;
    }
}
