package pl.put.io.rental.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicReference;
import pl.put.io.rental.app.CustomerRepository;
import pl.put.io.rental.app.RentalService;
import pl.put.io.rental.domain.Rental;
import pl.put.io.rental.domain.RentalException;

/**
 * Rental console. Reads commands line by line, so it works both interactively
 * and with commands piped to standard input.
 */
public class Console {

    static final String HELP = """
            Polecenia:
              list                         dostępny sprzęt
              customers                    klienci
              rentals                      aktywne wypożyczenia
              rent <klient> <sprzęt> <dni> wypożycz, np. rent C1 N1 3
              return <wypożyczenie>        zwrot, np. return R1
              today                        bieżąca data
              next [dni]                   przesuń datę o podaną liczbę dni (domyślnie 1)
              help                         ta pomoc
              quit                         koniec""";

    private final RentalService service;
    private final CustomerRepository customers;
    private final AtomicReference<LocalDate> today;
    private final PrintStream out;

    public Console(RentalService service, CustomerRepository customers, AtomicReference<LocalDate> today,
                   PrintStream out) {
        this.service = service;
        this.customers = customers;
        this.today = today;
        this.out = out;
    }

    public void run(BufferedReader in) {
        out.println("Wypożyczalnia sprzętu sportowego. Wpisz 'help', aby zobaczyć polecenia.");
        try {
            String line;
            while ((line = in.readLine()) != null) {
                if (!execute(line.trim())) {
                    return;
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Executes one command; returns false when the console should stop. */
    boolean execute(String line) {
        if (line.isEmpty()) {
            return true;
        }
        String[] args = line.split("\\s+");
        try {
            switch (args[0]) {
                case "list" -> service.availableEquipment().forEach(e ->
                        out.printf("%-3s %-28s %-10s %s/dzień%n", e.id(), e.name(), e.type(), Money.format(e.dailyRate())));
                case "customers" -> customers.findAll().forEach(c -> out.printf("%-3s %s%n", c.id(), c.name()));
                case "rentals" -> service.activeRentals().forEach(this::printRental);
                case "rent" -> {
                    requireArgs(args, 4);
                    Rental r = service.rent(args[1], args[2], parseInt(args[3]));
                    out.printf("Wypożyczono: %s, zwrot do %s%n", r.id(), r.dueDate());
                }
                case "return" -> {
                    requireArgs(args, 2);
                    out.println("Opłata: " + Money.format(service.returnEquipment(args[1])));
                }
                case "today" -> out.println("Dziś: " + today.get());
                case "next" -> {
                    int days = args.length > 1 ? parseInt(args[1]) : 1;
                    out.println("Dziś: " + today.updateAndGet(d -> d.plusDays(days)));
                }
                case "help" -> out.println(HELP);
                case "quit" -> {
                    return false;
                }
                default -> out.println("Nieznane polecenie: " + args[0] + ". Wpisz 'help'.");
            }
        } catch (RentalException e) {
            out.println("Błąd: " + e.getMessage());
        }
        return true;
    }

    private void printRental(Rental r) {
        out.printf("%-3s klient %-3s sprzęt %-3s od %s do %s%n",
                r.id(), r.customerId(), r.equipmentId(), r.startDate(), r.dueDate());
    }

    private static void requireArgs(String[] args, int count) {
        if (args.length != count) {
            throw new RentalException("Zła liczba argumentów. Wpisz 'help'.");
        }
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new RentalException("To nie jest liczba: " + value);
        }
    }
}
