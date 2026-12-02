package fuelwise;

/** Gasoline Regular and Gasoline Premium: 2.31 kg CO2 per liter. */
public class GasolineFuel extends Fuel {
    public static final double EMISSION_FACTOR_KG_PER_LITER = 2.31;

    private final String grade;

    public GasolineFuel(String grade, double pricePerLiter, String lastUpdated) {
        super("Gasoline " + normalizedGrade(grade), typeKeyFor(grade), pricePerLiter, lastUpdated);
        this.grade = normalizedGrade(grade);
    }

    private static String normalizedGrade(String grade) {
        if (grade != null && grade.trim().equalsIgnoreCase("Premium")) {
            return "Premium";
        }
        return "Regular";
    }

    private static String typeKeyFor(String grade) {
        return "Premium".equals(normalizedGrade(grade)) ? FuelTypes.GASOLINE_PREMIUM : FuelTypes.GASOLINE_REGULAR;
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

    public String getGrade() {
        return grade;
    }
}
