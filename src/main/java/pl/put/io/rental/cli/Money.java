package pl.put.io.rental.cli;

/** Formats amounts in grosze as "123,45 zł". */
final class Money {

    private Money() {
    }

    static String format(long grosze) {
        return String.format("%d,%02d zł", grosze / 100, Math.abs(grosze % 100));
    }
}
