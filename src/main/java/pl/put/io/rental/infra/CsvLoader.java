package pl.put.io.rental.infra;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Function;
import pl.put.io.rental.domain.Customer;
import pl.put.io.rental.domain.Equipment;
import pl.put.io.rental.domain.EquipmentType;

/** Loads starting data from CSV resources (';' separator, first line is a header). */
public final class CsvLoader {

    private CsvLoader() {
    }

    /** Columns: id;name;type;daily rate in grosze. */
    public static List<Equipment> equipment(String resource) {
        return read(resource, f -> new Equipment(f[0], f[1], EquipmentType.valueOf(f[2]), Long.parseLong(f[3])));
    }

    /** Columns: id;name. */
    public static List<Customer> customers(String resource) {
        return read(resource, f -> new Customer(f[0], f[1]));
    }

    private static <T> List<T> read(String resource, Function<String[], T> mapper) {
        InputStream in = CsvLoader.class.getResourceAsStream(resource);
        if (in == null) {
            throw new IllegalArgumentException("Brak zasobu " + resource);
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            return reader.lines()
                    .skip(1)
                    .filter(line -> !line.isBlank())
                    .map(line -> mapper.apply(line.trim().split(";")))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
