package pl.put.io.rental.domain;

/**
 * A single item of equipment available for rent.
 *
 * @param dailyRate price per day in grosze
 */
public record Equipment(String id, String name, EquipmentType type, long dailyRate) {

    public Equipment {
        if (dailyRate <= 0) {
            throw new IllegalArgumentException("Stawka dzienna musi być dodatnia: " + dailyRate);
        }
    }
}
