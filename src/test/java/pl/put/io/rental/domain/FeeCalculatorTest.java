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

    private long fee(int plannedDays, LocalDate returnDate, int completedRentals) {
        Rental rental = new Rental("R1", "C1", "N1", START, plannedDays);
        return calculator.calculate(skis, rental, returnDate, completedRentals);
    }

    @Test
    void loyalCustomerGetsTenPercentOffBaseFee() {
        assertEquals(16200, fee(3, START.plusDays(3), 3));
    }

    @Test
    void twoCompletedRentalsChargeFullPrice() {
        assertEquals(18000, fee(3, START.plusDays(3), 2));
    }

    @Test
    void discountIsRoundedDownInGrosze() {
        Equipment snowboard = new Equipment("S1", "Snowboard", EquipmentType.SNOWBOARD, 1001);
        Rental rental = new Rental("R1", "C1", "S1", START, 1);
        assertEquals(900, calculator.calculate(snowboard, rental, START.plusDays(1), 3));
    }

    @Test
    void lateReturnChargesFiftyPercentExtraForLateDays() {
        Equipment roller = new Equipment("W1", "Rolka", EquipmentType.KAYAK, 1000);
        Rental rental = new Rental("R1", "C1", "W1", START, 2);
        assertEquals(5000, calculator.calculate(roller, rental, START.plusDays(4)));
    }
    @Test
    void lateFeeOfOddRateIsRoundedDownToWholeGrosze() {
        Equipment odd = new Equipment("W1", "Rolka", EquipmentType.KAYAK, 1001);
        Rental rental = new Rental("R1", "C1", "W1", START, 1);
        assertEquals(1001 + 1501, calculator.calculate(odd, rental, START.plusDays(2)));
    }

    @Test
    void lateFeeRoundingAppliesToTheSumOfLateDays() {
        Equipment odd = new Equipment("W1", "Rolka", EquipmentType.KAYAK, 1001);
        Rental rental = new Rental("R1", "C1", "W1", START, 1);
        assertEquals(1001 + 4504, calculator.calculate(odd, rental, START.plusDays(4)));
    }

    @Test
    void returnExactlyOnDueDateIsNotLate() {
        Equipment roller = new Equipment("W1", "Rolka", EquipmentType.KAYAK, 1000);
        Rental rental = new Rental("R1", "C1", "W1", START, 2);
        assertEquals(2000, calculator.calculate(roller, rental, START.plusDays(2)));
    }
}
