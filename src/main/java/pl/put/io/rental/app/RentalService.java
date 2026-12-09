package pl.put.io.rental.app;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Supplier;
import pl.put.io.rental.domain.Equipment;
import pl.put.io.rental.domain.FeeCalculator;
import pl.put.io.rental.domain.Rental;
import pl.put.io.rental.domain.RentalException;

/** Rental use cases: renting, returning and viewing the current state. */
public class RentalService {

    private final EquipmentRepository equipment;
    private final CustomerRepository customers;
    private final RentalRepository rentals;
    private final FeeCalculator feeCalculator;
    private final Supplier<LocalDate> today;

    public RentalService(EquipmentRepository equipment, CustomerRepository customers, RentalRepository rentals,
                         FeeCalculator feeCalculator, Supplier<LocalDate> today) {
        this.equipment = equipment;
        this.customers = customers;
        this.rentals = rentals;
        this.feeCalculator = feeCalculator;
        this.today = today;
    }

    public Rental rent(String customerId, String equipmentId, int days) {
        customers.findById(customerId)
                .orElseThrow(() -> new RentalException("Nieznany klient: " + customerId));
        Equipment item = equipment.findById(equipmentId)
                .orElseThrow(() -> new RentalException("Nieznany sprzęt: " + equipmentId));
        if (!isAvailable(item.id())) {
            throw new RentalException("Sprzęt " + equipmentId + " jest już wypożyczony");
        }
        Rental rental = new Rental(rentals.nextId(), customerId, equipmentId, today.get(), days);
        rentals.save(rental);
        return rental;
    }

    /** Accepts a return and returns the charged fee in grosze. */
    public long returnEquipment(String rentalId) {
        Rental rental = rentals.findById(rentalId)
                .orElseThrow(() -> new RentalException("Nieznane wypożyczenie: " + rentalId));
        if (rental.isReturned()) {
            throw new RentalException("Wypożyczenie " + rentalId + " zostało już zwrócone");
        }
        Equipment item = equipment.findById(rental.equipmentId()).orElseThrow();
        LocalDate date = today.get();
        long fee = feeCalculator.calculate(item, rental, date, rentals.countReturned(rental.customerId()));
        rental.markReturned(date, fee);
        rentals.save(rental);
        return fee;
    }

    public List<Equipment> availableEquipment() {
        return equipment.findAll().stream().filter(e -> isAvailable(e.id())).toList();
    }

    public List<Rental> activeRentals() {
        return rentals.findAll().stream().filter(r -> !r.isReturned()).toList();
    }

    private boolean isAvailable(String equipmentId) {
        return activeRentals().stream().noneMatch(r -> r.equipmentId().equals(equipmentId));
    }
}
