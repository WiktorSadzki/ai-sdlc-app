package pl.put.io.rental.domain;

import java.time.LocalDate;

/** Calculates the rental fee on return. Amounts in grosze. */
public class FeeCalculator {

    private static final int LOYAL_CUSTOMER_MIN_COMPLETED_RENTALS = 3;
    private static final int LOYAL_CUSTOMER_DISCOUNT_PERCENT = 10;

    public long calculate(Equipment equipment, Rental rental, LocalDate returnDate) {
        return calculate(equipment, rental, returnDate, 0);
    }

    /**
     * @param completedRentals number of the customer's already returned rentals
     */
    public long calculate(Equipment equipment, Rental rental, LocalDate returnDate, int completedRentals) {
        int days = rental.daysUntil(returnDate);
        long baseFee = equipment.dailyRate() * days;
        if (completedRentals < LOYAL_CUSTOMER_MIN_COMPLETED_RENTALS) {
            return baseFee;
        }
        // The discount applies to the base fee only, rounded down once in grosze.
        // A late-return charge, when added, is calculated separately and stays undiscounted.
        return baseFee * (100 - LOYAL_CUSTOMER_DISCOUNT_PERCENT) / 100;
    }
}
