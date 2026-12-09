package pl.put.io.rental.infra;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import pl.put.io.rental.app.CustomerRepository;
import pl.put.io.rental.domain.Customer;

public class InMemoryCustomerRepository implements CustomerRepository {

    private final Map<String, Customer> customers = new LinkedHashMap<>();

    public InMemoryCustomerRepository(List<Customer> initial) {
        initial.forEach(c -> customers.put(c.id(), c));
    }

    @Override
    public List<Customer> findAll() {
        return new ArrayList<>(customers.values());
    }

    @Override
    public Optional<Customer> findById(String id) {
        return Optional.ofNullable(customers.get(id));
    }
}
