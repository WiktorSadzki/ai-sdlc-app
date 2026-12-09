package pl.put.io.rental.infra;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import pl.put.io.rental.app.RentalRepository;
import pl.put.io.rental.domain.Rental;

public class InMemoryRentalRepository implements RentalRepository {

    private final Map<String, Rental> rentals = new LinkedHashMap<>();
    private int counter;

    @Override
    public void save(Rental rental) {
        rentals.put(rental.id(), rental);
    }

    @Override
    public Optional<Rental> findById(String id) {
        return Optional.ofNullable(rentals.get(id));
    }

    @Override
    public List<Rental> findAll() {
        return new ArrayList<>(rentals.values());
    }

    @Override
    public int countReturned(String customerId) {
        return (int) rentals.values().stream()
                .filter(r -> r.customerId().equals(customerId) && r.isReturned())
                .count();
    }

    @Override
    public String nextId() {
        return "R" + (++counter);
    }
}
