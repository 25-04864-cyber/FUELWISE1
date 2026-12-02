package fuelwise;

/** A saved vehicle profile with its typical fuel efficiency. */
public class VehicleProfile {
    public static final String[] TYPES = {"jeepney", "tricycle", "motorcycle", "car", "van", "bus", "truck"};
    public static final String[] LABELS = {"Jeepney", "Tricycle", "Motorcycle", "Car", "Van", "Bus", "Truck"};
    public static final double[] TYPICAL_KM_PER_LITER = {8, 25, 40, 12, 9, 3.5, 4};

    private final String id;
    private final String name;
    private final String vehicleType;
    private final String plateNumber;
    private final double baselineEfficiency;

    public VehicleProfile(String id, String name, String vehicleType, String plateNumber,
                          double baselineEfficiency) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle id is required.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle name is required.");
        }
        if (!isValidType(vehicleType)) {
            throw new IllegalArgumentException("Unknown vehicle type: " + vehicleType);
        }
        this.id = id;
        this.name = name.trim();
        this.vehicleType = vehicleType.toLowerCase();
        this.plateNumber = plateNumber == null ? "" : plateNumber.trim();
        this.baselineEfficiency = baselineEfficiency <= 0 ? typicalEfficiency(vehicleType) : baselineEfficiency;
    }

    public static boolean isValidType(String type) {
        if (type == null) {
            return false;
        }
        for (String value : TYPES) {
            if (value.equalsIgnoreCase(type)) {
                return true;
            }
        }
        return false;
    }

    public static String labelFor(String type) {
        for (int i = 0; i < TYPES.length; i++) {
            if (TYPES[i].equalsIgnoreCase(type)) {
                return LABELS[i];
            }
        }
        return type == null ? "Unknown" : type;
    }

    public static double typicalEfficiency(String type) {
        for (int i = 0; i < TYPES.length; i++) {
            if (TYPES[i].equalsIgnoreCase(type)) {
                return TYPICAL_KM_PER_LITER[i];
            }
        }
        return 0;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public String getTypeLabel() {
        return labelFor(vehicleType);
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public double getBaselineEfficiency() {
        return baselineEfficiency;
    }
}
