package fuelwise;

import java.util.ArrayList;

/** A gas station with its location, details and its own list of Fuel objects. */
public class GasStation {
    private final String id;
    private String name;
    private String brand;
    private final String brandColor;
    private String address;
    private double latitude;
    private double longitude;
    private String operatingHours;
    private String contact;
    private ArrayList<String> amenities;
    private final ArrayList<Fuel> fuels;
    private String lastUpdated;

    public GasStation(String id, String name, String brand, String brandColor, String address,
                      double latitude, double longitude, String operatingHours, String contact,
                      String lastUpdated) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Station id is required.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Station name is required.");
        }
        if (brand == null || brand.trim().isEmpty()) {
            throw new IllegalArgumentException("Station brand is required.");
        }
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Station address is required.");
        }
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90.");
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.brand = brand.trim();
        this.brandColor = brandColor == null ? "#6B7280" : brandColor;
        this.address = address.trim();
        this.latitude = latitude;
        this.longitude = longitude;
        this.operatingHours = operatingHours == null || operatingHours.trim().isEmpty() ? "24 hours" : operatingHours.trim();
        this.contact = contact == null || contact.trim().isEmpty() ? null : contact.trim();
        this.amenities = new ArrayList<>();
        this.fuels = new ArrayList<>();
        this.lastUpdated = lastUpdated == null ? FuelMath.todayStamp() : lastUpdated;
    }

    public void addFuel(Fuel fuel) {
        if (fuel == null) {
            throw new IllegalArgumentException("Fuel cannot be null.");
        }
        if (hasFuel(fuel.getTypeKey())) {
            throw new IllegalArgumentException(name + " already lists " + fuel.getFuelName() + ".");
        }
        fuels.add(fuel);
    }

    public Fuel findFuel(String typeKey) {
        for (Fuel fuel : fuels) {
            if (fuel.getTypeKey().equals(typeKey)) {
                return fuel;
            }
        }
        return null;
    }

    public boolean hasFuel(String typeKey) {
        return findFuel(typeKey) != null;
    }

    /** Price for one fuel type, or 0 when the station does not sell it. */
    public double priceOf(String typeKey) {
        Fuel fuel = findFuel(typeKey);
        return fuel == null ? 0 : fuel.getPricePerLiter();
    }

    public Fuel getCheapestFuel() {
        Fuel cheapest = null;
        for (Fuel fuel : fuels) {
            if (cheapest == null || fuel.getPricePerLiter() < cheapest.getPricePerLiter()) {
                cheapest = fuel;
            }
        }
        return cheapest;
    }

    public Fuel getMostExpensiveFuel() {
        Fuel priciest = null;
        for (Fuel fuel : fuels) {
            if (priciest == null || fuel.getPricePerLiter() > priciest.getPricePerLiter()) {
                priciest = fuel;
            }
        }
        return priciest;
    }

    public double getLowestPrice() {
        Fuel cheapest = getCheapestFuel();
        return cheapest == null ? 0 : cheapest.getPricePerLiter();
    }

    public double getHighestPrice() {
        Fuel priciest = getMostExpensiveFuel();
        return priciest == null ? 0 : priciest.getPricePerLiter();
    }

    public double distanceTo(double lat, double lng) {
        return FuelMath.haversine(latitude, longitude, lat, lng);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Station name is required.");
        }
        this.name = name.trim();
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        if (brand == null || brand.trim().isEmpty()) {
            throw new IllegalArgumentException("Station brand is required.");
        }
        this.brand = brand.trim();
    }

    public String getBrandColor() {
        return brandColor;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Station address is required.");
        }
        this.address = address.trim();
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90.");
        }
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180.");
        }
        this.longitude = longitude;
    }

    public String getOperatingHours() {
        return operatingHours;
    }

    public void setOperatingHours(String operatingHours) {
        this.operatingHours = operatingHours == null || operatingHours.trim().isEmpty() ? "24 hours" : operatingHours.trim();
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact == null || contact.trim().isEmpty() ? null : contact.trim();
    }

    public ArrayList<String> getAmenities() {
        return new ArrayList<>(amenities);
    }

    public void setAmenities(ArrayList<String> amenities) {
        this.amenities = amenities == null ? new ArrayList<>() : new ArrayList<>(amenities);
    }

    public ArrayList<Fuel> getFuels() {
        return new ArrayList<>(fuels);
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(String lastUpdated) {
        if (lastUpdated != null && !lastUpdated.trim().isEmpty()) {
            this.lastUpdated = lastUpdated.trim();
        }
    }
}
