package pl.put.io.rental.domain;

/** Violation of a business rule (e.g. the equipment is already rented). User-facing message in Polish. */
public class RentalException extends RuntimeException {

    public RentalException(String message) {
        super(message);
    }
}
