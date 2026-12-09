package pl.put.io.rental.infra;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import pl.put.io.rental.app.EquipmentRepository;
import pl.put.io.rental.domain.Equipment;

public class InMemoryEquipmentRepository implements EquipmentRepository {

    private final Map<String, Equipment> items = new LinkedHashMap<>();

    public InMemoryEquipmentRepository(List<Equipment> initial) {
        initial.forEach(e -> items.put(e.id(), e));
    }

    @Override
    public List<Equipment> findAll() {
        return new ArrayList<>(items.values());
    }

    @Override
    public Optional<Equipment> findById(String id) {
        return Optional.ofNullable(items.get(id));
    }
}
