package fuelwise;

/**
 * Abstraction: every fuel shares a name, a price per liter in PHP and a
 * last-updated timestamp, but each fuel type knows its own emission factor.
 */
public abstract class Fuel {
    /** Average CO2 absorbed by one mature tree in a year (from EmissionCalculator). */
    public static final double KG_CO2_PER_TREE_PER_YEAR = 21.77;

    private final String fuelName;
    private final String typeKey;
    private double pricePerLiter;
    private String lastUpdated;

    protected Fuel(String fuelName, String typeKey, double pricePerLiter, String lastUpdated) {
        if (fuelName == null || fuelName.trim().isEmpty()) {
            throw new IllegalArgumentException("Fuel name cannot be empty.");
        }
        if (!FuelTypes.isValid(typeKey)) {
            throw new IllegalArgumentException("Unknown fuel type: " + typeKey);
        }
        if (Double.isNaN(pricePerLiter) || Double.isInfinite(pricePerLiter) || pricePerLiter <= 0) {
            throw new IllegalArgumentException("Price per liter must be a positive number.");
        }
        if (lastUpdated == null || lastUpdated.trim().isEmpty()) {
            throw new IllegalArgumentException("Last updated timestamp is required.");
        }
        this.fuelName = fuelName.trim();
        this.typeKey = typeKey;
        this.pricePerLiter = FuelMath.round2(pricePerLiter);
        this.lastUpdated = lastUpdated.trim();
    }

    /** Each subclass supplies its own kg of CO2 released per liter burned. */
    public abstract double calculateEmissionFactor();

    /** Short one-line description used by the console UI. */
    public abstract String getSummary();

    public double calculateCo2Kg(double liters) {
        if (Double.isNaN(liters) || liters <= 0) {
            return 0;
        }
        return liters * calculateEmissionFactor();
    }

    public double calculateTreesToOffset(double liters) {
        return calculateCo2Kg(liters) / KG_CO2_PER_TREE_PER_YEAR;
    }

    /** Updates the price and stamps it with the supplied (fresh) timestamp. */
    public void updatePrice(double newPrice, String timestamp) {
        if (Double.isNaN(newPrice) || Double.isInfinite(newPrice) || newPrice <= 0) {
            throw new IllegalArgumentException("Price per liter must be a positive number.");
        }
        if (timestamp == null || timestamp.trim().isEmpty()) {
            throw new IllegalArgumentException("Last updated timestamp is required.");
        }
        this.pricePerLiter = FuelMath.round2(newPrice);
        this.lastUpdated = timestamp.trim();
    }

    public String getFuelName() {
        return fuelName;
    }

    public String getTypeKey() {
        return typeKey;
    }

    public double getPricePerLiter() {
        return pricePerLiter;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    public String getFormattedPrice() {
        return FuelMath.formatPrice(pricePerLiter);
    }
}
