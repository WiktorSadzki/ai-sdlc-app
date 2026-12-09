package pl.put.io.rental.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class FeeCalculatorTest {

    private static final LocalDate START = LocalDate.of(2026, 1, 10);
    private final FeeCalculator calculator = new FeeCalculator();
    private final Equipment skis = new Equipment("N1", "Narty", EquipmentType.SKIS, 6000);

    private long fee(int plannedDays, LocalDate returnDate) {
        Rental rental = new Rental("R1", "C1", "N1", START, plannedDays);
        return calculator.calculate(skis, rental, returnDate);
    }

    @Test
    void chargesDailyRateForEachDay() {
        assertEquals(18000, fee(3, START.plusDays(3)));
    }

    @Test
    void returnOnTheSameDayCountsAsOneDay() {
        assertEquals(6000, fee(3, START));
    }

    @Test
    void earlyReturnChargesOnlyDaysUsed() {
        assertEquals(12000, fee(3, START.plusDays(2)));
    }
}
