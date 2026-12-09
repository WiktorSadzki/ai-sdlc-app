package pl.put.io.rental.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/** Rental of one item of equipment by a customer for a declared number of days. */
public class Rental {

    private final String id;
    private final String customerId;
    private final String equipmentId;
    private final LocalDate startDate;
    private final int plannedDays;
    private LocalDate returnDate;
    private long fee;

    public Rental(String id, String customerId, String equipmentId, LocalDate startDate, int plannedDays) {
        if (plannedDays < 1) {
            throw new RentalException("Wypożyczenie musi trwać co najmniej 1 dzień");
        }
        this.id = id;
        this.customerId = customerId;
        this.equipmentId = equipmentId;
        this.startDate = startDate;
        this.plannedDays = plannedDays;
    }

    /** Last day on which a return is not late. */
    public LocalDate dueDate() {
        return startDate.plusDays(plannedDays);
    }

    /** Number of days a return falls after the due date; 0 when returned on time. */
    public int daysLate(LocalDate returnDate) {
        return Math.max(0, daysUntil(returnDate) - plannedDays);
    }

    /**
     * Number of billable days from the start until the given date; a same-day return counts as 1 day.
     */
    public int daysUntil(LocalDate date) {
        long days = ChronoUnit.DAYS.between(startDate, date);
        if (days < 0) {
            throw new RentalException("Data zwrotu wcześniejsza niż data wypożyczenia");
        }
        return (int) Math.max(1, days);
    }

    public void markReturned(LocalDate date, long fee) {
        if (isReturned()) {
            throw new RentalException("Wypożyczenie " + id + " zostało już zwrócone");
        }
        this.returnDate = date;
        this.fee = fee;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public String id() {
        return id;
    }

    public String customerId() {
        return customerId;
    }

    public String equipmentId() {
        return equipmentId;
    }

    public LocalDate startDate() {
        return startDate;
    }

    public int plannedDays() {
        return plannedDays;
    }

    public Optional<LocalDate> returnDate() {
        return Optional.ofNullable(returnDate);
    }

    /** Charged fee in grosze; 0 until the equipment is returned. */
    public long fee() {
        return fee;
    }
}
