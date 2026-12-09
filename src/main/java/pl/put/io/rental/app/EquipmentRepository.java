package pl.put.io.rental.app;

import java.util.List;
import java.util.Optional;
import pl.put.io.rental.domain.Equipment;

public interface EquipmentRepository {

    List<Equipment> findAll();

    Optional<Equipment> findById(String id);
}
