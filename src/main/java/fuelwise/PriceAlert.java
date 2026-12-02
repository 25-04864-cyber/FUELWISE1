package fuelwise;

/** A price-drop alert for one station (or "any") and one fuel type. */
public class PriceAlert {
    public static final String ANY_STATION = "any";

    private final String id;
    private final String stationId;
    private final String fuelTypeKey;
    private final double targetPrice;
    private boolean active;
    private final String createdAt;

    public PriceAlert(String id, String stationId, String fuelTypeKey, double targetPrice,
                      boolean active, String createdAt) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert id is required.");
        }
        if (stationId == null || stationId.trim().isEmpty()) {
            throw new IllegalArgumentException("Station is required for an alert.");
        }
        if (!FuelTypes.isValid(fuelTypeKey)) {
            throw new IllegalArgumentException("Unknown fuel type for the alert.");
        }
        if (Double.isNaN(targetPrice) || Double.isInfinite(targetPrice) || targetPrice <= 0) {
            throw new IllegalArgumentException("Enter a target price above PHP 0.");
        }
        this.id = id;
        this.stationId = stationId.trim();
        this.fuelTypeKey = fuelTypeKey;
        this.targetPrice = targetPrice;
        this.active = active;
        this.createdAt = createdAt;
    }

    public boolean matchesStation(String candidateStationId) {
        return ANY_STATION.equals(stationId) || stationId.equals(candidateStationId);
    }

    public boolean matchesPrice(double price) {
        return price > 0 && price <= targetPrice;
    }

    public void toggle() {
        active = !active;
    }

    public String getId() {
        return id;
    }

    public String getStationId() {
        return stationId;
    }

    public String getFuelTypeKey() {
        return fuelTypeKey;
    }

    public double getTargetPrice() {
        return targetPrice;
    }

    public boolean isActive() {
        return active;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
