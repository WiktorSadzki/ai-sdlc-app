package pl.put.io.rental.app;

import java.util.List;
import java.util.Optional;
import pl.put.io.rental.domain.Rental;

public interface RentalRepository {

    void save(Rental rental);

    Optional<Rental> findById(String id);

    List<Rental> findAll();

    /** Number of this customer's returned (completed) rentals. */
    int countReturned(String customerId);

    /** Next free rental id (R1, R2, ...). */
    String nextId();
}
