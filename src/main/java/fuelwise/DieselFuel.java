package fuelwise;

/** Diesel: 2.68 kg CO2 per liter. */
public class DieselFuel extends Fuel {
    public static final double EMISSION_FACTOR_KG_PER_LITER = 2.68;

    public DieselFuel(double pricePerLiter, String lastUpdated) {
        super("Diesel", FuelTypes.DIESEL, pricePerLiter, lastUpdated);
    }

    @Override
    public double calculateEmissionFactor() {
        return EMISSION_FACTOR_KG_PER_LITER;
    }

    @Override
    public String getSummary() {
        return String.format("%s | %.2f kg CO2 per liter | PHP %.2f/L | updated %s",
                getFuelName(), calculateEmissionFactor(), getPricePerLiter(), getLastUpdated());
    }
}
