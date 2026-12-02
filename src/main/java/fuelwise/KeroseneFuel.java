package fuelwise;

/** Kerosene: 2.52 kg CO2 per liter. */
public class KeroseneFuel extends Fuel {
    public static final double EMISSION_FACTOR_KG_PER_LITER = 2.52;

    public KeroseneFuel(double pricePerLiter, String lastUpdated) {
        super("Kerosene", FuelTypes.KEROSENE, pricePerLiter, lastUpdated);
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
