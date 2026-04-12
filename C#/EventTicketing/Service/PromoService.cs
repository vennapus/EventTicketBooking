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
        if (quantity > 5)
        {
            return 8.0;
        }
        return 0.0;
    }
}
