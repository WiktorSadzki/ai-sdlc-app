package pl.put.io.rental.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class RentalTest {

    private static final LocalDate START = LocalDate.of(2026, 1, 10);

    @Test
    void dueDateIsStartPlusPlannedDays() {
        assertEquals(LocalDate.of(2026, 1, 13), new Rental("R1", "C1", "N1", START, 3).dueDate());
    }

    @Test
    void rejectsZeroDays() {
        assertThrows(RentalException.class, () -> new Rental("R1", "C1", "N1", START, 0));
    }

    @Test
    void cannotBeReturnedTwice() {
        Rental rental = new Rental("R1", "C1", "N1", START, 3);
        rental.markReturned(START.plusDays(1), 6000);
        assertTrue(rental.isReturned());
        assertThrows(RentalException.class, () -> rental.markReturned(START.plusDays(2), 6000));
    }

    @Test
    void rejectsReturnBeforeStart() {
        Rental rental = new Rental("R1", "C1", "N1", START, 3);
        assertThrows(RentalException.class, () -> rental.daysUntil(START.minusDays(1)));
    }
    @Test
    void daysLateIsZeroOnTimeAndPositiveAfterDueDate() {
        Rental rental = new Rental("R1", "C1", "N1", START, 3);
        assertEquals(0, rental.daysLate(START.plusDays(1)));
        assertEquals(0, rental.daysLate(START.plusDays(3)));
        assertEquals(2, rental.daysLate(START.plusDays(5)));
    }
}
