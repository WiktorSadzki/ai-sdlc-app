package pl.put.io.rental.domain;

import java.time.LocalDate;

/** Calculates the rental fee on return. Amounts in grosze. */
public class FeeCalculator {

    public long calculate(Equipment equipment, Rental rental, LocalDate returnDate) {
        long rate = equipment.dailyRate();
        int daysUsed = rental.daysUntil(returnDate);
        int daysLate = rental.daysLate(returnDate);
        // The 150% late fee is rounded down once, from the total of all late days.
        long lateFee = daysLate * rate * 150 / 100;
        return (daysUsed - daysLate) * rate + lateFee;
    }
}
