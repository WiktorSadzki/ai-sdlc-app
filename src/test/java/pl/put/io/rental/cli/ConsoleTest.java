package pl.put.io.rental.cli;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import pl.put.io.rental.app.RentalService;
import pl.put.io.rental.domain.FeeCalculator;
import pl.put.io.rental.infra.CsvLoader;
import pl.put.io.rental.infra.InMemoryCustomerRepository;
import pl.put.io.rental.infra.InMemoryEquipmentRepository;
import pl.put.io.rental.infra.InMemoryRentalRepository;

class ConsoleTest {

    private String run(String commands) {
        var today = new AtomicReference<>(LocalDate.of(2026, 1, 10));
        var customers = new InMemoryCustomerRepository(CsvLoader.customers("/customers.csv"));
        var service = new RentalService(
                new InMemoryEquipmentRepository(CsvLoader.equipment("/equipment.csv")),
                customers, new InMemoryRentalRepository(), new FeeCalculator(), today::get);
        var bytes = new ByteArrayOutputStream();
        var out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        new Console(service, customers, today, out).run(new BufferedReader(new StringReader(commands)));
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    void rentAndReturnShowFee() {
        String output = run("rent C1 N1 3\nnext 3\nreturn R1\n");
        assertTrue(output.contains("Wypożyczono: R1, zwrot do 2026-01-13"), output);
        assertTrue(output.contains("Opłata: 180,00 zł"), output);
    }

    @Test
    void reportsBusinessErrorsWithoutStopping() {
        String output = run("rent C1 N1 3\nrent C2 N1 1\nlist\n");
        assertTrue(output.contains("Błąd: Sprzęt N1 jest już wypożyczony"), output);
        assertTrue(output.contains("N2"), output);
    }

    @Test
    void unknownCommandSuggestsHelp() {
        assertTrue(run("foo\n").contains("Nieznane polecenie: foo"));
    }
}
