package pl.put.io.rental.app;

import java.util.List;
import java.util.Optional;
import pl.put.io.rental.domain.Customer;

public interface CustomerRepository {

    List<Customer> findAll();

    Optional<Customer> findById(String id);
}
