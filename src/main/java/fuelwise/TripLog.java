package fuelwise;

/**
 * One refuel trip. Inputs are validated in the constructor and every derived
 * value uses the exact formulas from fuelCalculator.ts and EmissionCalculator.ts.
 */
public class TripLog {
    private final String id;
    private final String date;
    private final String vehicleName;
    private final String vehicleType;
    private final String startLocation;
    private final String endLocation;
    private final String stationUsed;
    private final String fuelTypeKey;
    private final String fuelName;
    private final double odometerStart;
    private final double odometerEnd;
    private final double litersRefueled;
    private final double totalCost;
    private final double emissionFactor;

    private final double distanceTraveled;
    private final double fuelEfficiency;
    private final double costPerKm;
    private final double co2Kg;
    private final double treesNeeded;

    public TripLog(String id, String date, String vehicleName, String vehicleType,
                   String startLocation, String endLocation,
                   double odometerStart, double odometerEnd, double litersRefueled,
                   Fuel fuel, String stationUsed, double totalCost) {
        if (isBlank(id)) {
            throw new IllegalArgumentException("Trip id is required.");
        }
        if (isBlank(date)) {
            throw new IllegalArgumentException("Trip date is required.");
        }
        if (isBlank(vehicleName)) {
            throw new IllegalArgumentException("Vehicle name is required.");
        }
        if (isBlank(startLocation) || isBlank(endLocation)) {
            throw new IllegalArgumentException("Start and destination are required.");
        }
        if (fuel == null) {
            throw new IllegalArgumentException("Fuel type is required.");
        }
        if (Double.isNaN(odometerStart) || Double.isNaN(odometerEnd) || odometerStart < 0 || odometerEnd < 0) {
            throw new IllegalArgumentException("Odometer readings cannot be negative.");
        }
        if (odometerEnd < odometerStart) {
            throw new IllegalArgumentException("Odometer end must be equal to or higher than odometer start.");
        }
        if (Double.isNaN(litersRefueled) || Double.isInfinite(litersRefueled) || litersRefueled <= 0) {
            throw new IllegalArgumentException("Liters refueled must be above 0.");
        }
        if (Double.isNaN(totalCost) || Double.isInfinite(totalCost) || totalCost <= 0) {
            throw new IllegalArgumentException("Total cost must be above 0.");
        }

        this.id = id;
        this.date = date.trim();
        this.vehicleName = vehicleName.trim();
        this.vehicleType = vehicleType == null ? "" : vehicleType.trim();
        this.startLocation = startLocation.trim();
        this.endLocation = endLocation.trim();
        this.stationUsed = isBlank(stationUsed) ? "Unknown Station" : stationUsed.trim();
        this.fuelTypeKey = fuel.getTypeKey();
        this.fuelName = fuel.getFuelName();
        this.odometerStart = odometerStart;
        this.odometerEnd = odometerEnd;
        this.litersRefueled = litersRefueled;
        this.totalCost = totalCost;
        this.emissionFactor = fuel.calculateEmissionFactor();

        // Distance = Odometer End - Odometer Start (one decimal place).
        this.distanceTraveled = FuelMath.round1(odometerEnd - odometerStart);
        // Fuel efficiency = Distance Traveled / Liters Consumed (two decimals).
        this.fuelEfficiency = distanceTraveled > 0 ? FuelMath.round2(distanceTraveled / litersRefueled) : 0;
        // Cost per km = Total Cost / Distance Traveled (two decimals).
        this.costPerKm = distanceTraveled > 0 ? FuelMath.round2(totalCost / distanceTraveled) : 0;
        // CO2 = liters burned * the fuel's emission factor.
        this.co2Kg = litersRefueled * emissionFactor;
        // Trees needed = CO2 / 21.77 kg absorbed per mature tree per year.
        this.treesNeeded = co2Kg / Fuel.KG_CO2_PER_TREE_PER_YEAR;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public String getId() {
        return id;
    }

    public String getDate() {
        return date;
    }

    public String getVehicleName() {
        return vehicleName;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public String getStartLocation() {
        return startLocation;
    }

    public String getEndLocation() {
        return endLocation;
    }

    public String getStationUsed() {
        return stationUsed;
    }

    public String getFuelTypeKey() {
        return fuelTypeKey;
    }

    public String getFuelName() {
        return fuelName;
    }

    public double getOdometerStart() {
        return odometerStart;
    }

    public double getOdometerEnd() {
        return odometerEnd;
    }

    public double getLitersRefueled() {
        return litersRefueled;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public double getEmissionFactor() {
        return emissionFactor;
    }

    public double getDistanceTraveled() {
        return distanceTraveled;
    }

    public double getFuelEfficiency() {
        return fuelEfficiency;
    }

    public double getCostPerKm() {
        return costPerKm;
    }

    public double getCo2Kg() {
        return co2Kg;
    }

    public double getTreesNeeded() {
        return treesNeeded;
    }

    public String getEfficiencyRating() {
        return FuelMath.efficiencyRating(fuelEfficiency);
    }
}
