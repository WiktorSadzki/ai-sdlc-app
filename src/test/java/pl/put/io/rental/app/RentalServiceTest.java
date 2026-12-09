package pl.put.io.rental.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.put.io.rental.domain.Customer;
import pl.put.io.rental.domain.Equipment;
import pl.put.io.rental.domain.EquipmentType;
import pl.put.io.rental.domain.FeeCalculator;
import pl.put.io.rental.domain.Rental;
import pl.put.io.rental.domain.RentalException;
import pl.put.io.rental.infra.InMemoryCustomerRepository;
import pl.put.io.rental.infra.InMemoryEquipmentRepository;
import pl.put.io.rental.infra.InMemoryRentalRepository;

class RentalServiceTest {

    private final AtomicReference<LocalDate> today = new AtomicReference<>(LocalDate.of(2026, 1, 10));
    private RentalService service;

    @BeforeEach
    void setUp() {
        service = new RentalService(
                new InMemoryEquipmentRepository(List.of(
                        new Equipment("N1", "Narty", EquipmentType.SKIS, 6000),
                        new Equipment("R1", "Rower", EquipmentType.BIKE, 4500),
                        new Equipment("K1", "Kajak", EquipmentType.KAYAK, 8000))),
                new InMemoryCustomerRepository(List.of(new Customer("C1", "Anna"), new Customer("C2", "Piotr"))),
                new InMemoryRentalRepository(),
                new FeeCalculator(),
                today::get);
    }

    @Test
    void rentedEquipmentIsNoLongerAvailable() {
        service.rent("C1", "N1", 3);
        assertFalse(service.availableEquipment().stream().anyMatch(e -> e.id().equals("N1")));
    }

    @Test
    void cannotRentEquipmentThatIsAlreadyRented() {
        service.rent("C1", "N1", 3);
        assertThrows(RentalException.class, () -> service.rent("C2", "N1", 1));
    }

    @Test
    void rejectsUnknownCustomerAndEquipment() {
        assertThrows(RentalException.class, () -> service.rent("C9", "N1", 1));
        assertThrows(RentalException.class, () -> service.rent("C1", "X9", 1));
    }

    @Test
    void returnChargesFeeAndMakesEquipmentAvailableAgain() {
        Rental rental = service.rent("C1", "N1", 3);
        today.set(today.get().plusDays(3));
        assertEquals(18000, service.returnEquipment(rental.id()));
        assertTrue(service.availableEquipment().stream().anyMatch(e -> e.id().equals("N1")));
        assertTrue(service.activeRentals().isEmpty());
    }

    @Test
    void cannotReturnTwice() {
        Rental rental = service.rent("C1", "N1", 1);
        service.returnEquipment(rental.id());
        assertThrows(RentalException.class, () -> service.returnEquipment(rental.id()));
    }

    @Test
    void rejectsThirdConcurrentRentalWhenCustomerAlreadyHasTwo() {
        service.rent("C1", "N1", 3);
        service.rent("C1", "R1", 3);
        RentalException ex = assertThrows(RentalException.class, () -> service.rent("C1", "K1", 1));
        assertEquals("Klient C1 ma już maksymalną liczbę (2) aktywnych wypożyczeń", ex.getMessage());
    }

    @Test
    void allowsTwoConcurrentRentalsForCustomerWithoutActiveRentals() {
        service.rent("C1", "N1", 3);
        service.rent("C1", "R1", 2);
        assertEquals(2, service.activeRentals().size());
        assertTrue(service.activeRentals().stream().allMatch(r -> r.customerId().equals("C1")));
    }

    @Test
    void canRentThirdItemAfterReturningOneOfTwoActiveRentals() {
        Rental first = service.rent("C1", "N1", 3);
        service.rent("C1", "R1", 2);
        service.returnEquipment(first.id());
        Rental third = service.rent("C1", "K1", 1);
        assertEquals("K1", third.equipmentId());
    }

    @Test
    void returnedRentalsAreNotCountedAgainstTheLimit() {
        Rental first = service.rent("C1", "N1", 1);
        service.returnEquipment(first.id());
        Rental second = service.rent("C1", "R1", 1);
        service.returnEquipment(second.id());
        Rental third = service.rent("C1", "K1", 1);
        assertEquals("K1", third.equipmentId());
    }

    @Test
    void rejectedRentalDoesNotChangeAnyState() {
        service.rent("C1", "N1", 3);
        service.rent("C1", "R1", 2);
        assertThrows(RentalException.class, () -> service.rent("C1", "K1", 1));
        assertEquals(2, service.activeRentals().size());
        assertTrue(service.availableEquipment().stream().anyMatch(e -> e.id().equals("K1")));
    }
}
