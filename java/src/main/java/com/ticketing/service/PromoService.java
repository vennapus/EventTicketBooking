package com.ticketing.service;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages promotional codes and group discounts for ticket bookings.
 */
public class PromoService {

    private final Map<String, Integer> promoCodes = new HashMap<>();

    public PromoService() {
        promoCodes.put("EARLY10", 10);
        promoCodes.put("VIP20", 20);
        promoCodes.put("HALFPRICE", 50);
    }

    /**
     * Returns the discount percentage for a given promo code.
     * Returns 0 if the code is not valid.
     *
     * @param code the promo code to look up
     * @return the discount percentage (e.g. 10 for 10% off), or 0 if invalid
     */
    public double getPromoDiscountPercent(String code) {
        if (code == null) {
            return 0;
        }
        // BUG: Uses == (reference comparison) instead of .equals() for string matching.
        // This will fail when the caller passes a new String("EARLY10") because ==
        // compares object references, not string content.
        for (Map.Entry<String, Integer> entry : promoCodes.entrySet()) {
            if (entry.getKey() == code) {
                return entry.getValue();
            }
        }
        return 0;
    }

    /**
     * Returns the group discount percentage.
     * Groups of 5 or more get an 8% discount.
     *
     * @param quantity the number of tickets in the booking
     * @return the discount percentage (8.0 for groups of 5+), or 0 if not eligible
     */
    public double getGroupDiscountPercent(int quantity) {
        // BUG: Uses > instead of >= so a group of exactly 5 does not get the discount,
        // even though the docstring says "5 or more".
        if (quantity > 5) {
            return 8.0;
        }
        return 0;
    }
}
