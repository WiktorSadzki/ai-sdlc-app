package pl.put.io.rental.domain;

import java.time.LocalDate;

/** Calculates the rental fee on return. Amounts in grosze. */
public class FeeCalculator {

    public long calculate(Equipment equipment, Rental rental, LocalDate returnDate) {
        int days = rental.daysUntil(returnDate);
        return equipment.dailyRate() * days;
    }
}
