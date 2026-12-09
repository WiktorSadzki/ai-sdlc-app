package pl.put.io.rental.cli;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicReference;
import pl.put.io.rental.app.RentalService;
import pl.put.io.rental.domain.FeeCalculator;
import pl.put.io.rental.infra.CsvLoader;
import pl.put.io.rental.infra.InMemoryCustomerRepository;
import pl.put.io.rental.infra.InMemoryEquipmentRepository;
import pl.put.io.rental.infra.InMemoryRentalRepository;

/** Entry point: wires the application with starting data and runs the console. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        AtomicReference<LocalDate> today = new AtomicReference<>(LocalDate.now());
        var customers = new InMemoryCustomerRepository(CsvLoader.customers("/customers.csv"));
        var service = new RentalService(
                new InMemoryEquipmentRepository(CsvLoader.equipment("/equipment.csv")),
                customers,
                new InMemoryRentalRepository(),
                new FeeCalculator(),
                today::get);
        // Default console encoding (JDK 19+ matches the terminal), so Polish characters also work on Windows.
        new Console(service, customers, today, System.out).run(new BufferedReader(new InputStreamReader(System.in)));
    }
}
