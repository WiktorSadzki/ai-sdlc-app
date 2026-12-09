package pl.put.io.rental.infra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import pl.put.io.rental.domain.EquipmentType;

class CsvLoaderTest {

    @Test
    void loadsStartingData() {
        var equipment = CsvLoader.equipment("/equipment.csv");
        assertEquals(6, equipment.size());
        assertEquals(EquipmentType.SKIS, equipment.get(0).type());
        assertEquals(3, CsvLoader.customers("/customers.csv").size());
    }

    @Test
    void missingResourceIsReported() {
        assertThrows(IllegalArgumentException.class, () -> CsvLoader.equipment("/brak.csv"));
    }
}
