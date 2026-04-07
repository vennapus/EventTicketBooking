"""
Manages promotional codes and group pricing rules.

Rules:
  - Promo codes: EARLY10 (10% off), VIP20 (20% off), HALFPRICE (50% off)
  - Group discount: 8% off when booking 5 or more tickets for the same event
  - Promo and group discounts stack (both can apply)
"""


class PromoService:

    def __init__(self) -> None:
        self._promo_codes = {
            "EARLY10": 10,
            "VIP20": 20,
            "HALFPRICE": 50,
        }

    def get_promo_discount_percent(self, code) -> int:
        """Return the discount percentage for a given promo code.
        Returns 0 if the code is None or not recognized."""
        if code is None:
            return 0
        # BUG: uses `is` (identity check) instead of `==` (equality check).
        # For dynamically-constructed strings this will fail.
        for key, value in self._promo_codes.items():
            if key is code:
                return value
        return 0

    def get_group_discount_percent(self, quantity: int) -> float:
        """Return the group discount percentage based on quantity.
        8% discount for bookings of 5 or more tickets for the same event."""
        # BUG: off-by-one — docstring says "5 or more" but code requires > 5
        if quantity > 5:
            return 8.0
        return 0.0
