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
        long rate = equipment.dailyRate();
        int daysUsed = rental.daysUntil(returnDate);
        int daysLate = rental.daysLate(returnDate);
        long baseFee = (daysUsed - daysLate) * rate;
        if (completedRentals >= LOYAL_CUSTOMER_MIN_COMPLETED_RENTALS) {
            // The discount applies to the base fee only, rounded down once in grosze.
            baseFee = baseFee * (100 - LOYAL_CUSTOMER_DISCOUNT_PERCENT) / 100;
        }
        // The 150% late fee is rounded down once, from the total of all late days.
        long lateFee = daysLate * rate * 150 / 100;
        return baseFee + lateFee;
    }
}
