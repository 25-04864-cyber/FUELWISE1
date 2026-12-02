package fuelwise;

import java.util.ArrayList;
import java.util.LinkedHashMap;

/**
 * Central domain manager. Holds every station, trip, vehicle, alert, price
 * report and audit entry in ArrayLists and exposes the app's features.
 */
public class FuelWiseManager {
    public static final String APP_NAME = "FuelWise";
    public static final String CITY_NAME = "Batangas City";
    public static final double SEARCH_RADIUS_KM = 3.0;
    public static final int TANK_SIZE_LITERS = 40;

    public static final double OUTLIER_THRESHOLD_PCT = 15.0;
    public static final double MIN_PLAUSIBLE_PRICE = 20.0;
    public static final double MAX_PLAUSIBLE_PRICE = 200.0;

    private static final int MAX_AUDIT_ENTRIES = 500;
    private static final int MAX_REPORTS = 300;

    private final ArrayList<GasStation> stations = new ArrayList<>();
    private final ArrayList<TripLog> trips = new ArrayList<>();
    private final ArrayList<VehicleProfile> vehicles = new ArrayList<>();
    private final ArrayList<PriceAlert> alerts = new ArrayList<>();
    private final ArrayList<PriceReport> reports = new ArrayList<>();
    private final ArrayList<AuditEntry> auditLog = new ArrayList<>();

    private boolean admin;
    private String userName = "Guest User";

    public FuelWiseManager() {
        seedStations();
        vehicles.add(new VehicleProfile("default-vehicle", "My Vehicle", "car", "", 12));
    }

    // ------------------------------------------------------------------
    // Sample data from src/data/stationData.ts (exact names and prices)
    // ------------------------------------------------------------------

    private void seedStations() {
        addSample("shell-alangilan", "Shell Alangilan", "Shell", "#FBCE07",
                "Alangilan Road, Batangas City, Batangas", 13.7840, 121.0730,
                "24 hours", "(043) 723-1111", "2025-04-28",
                58.50, 62.75, 67.20, 55.00, "ATM|Restroom|Convenience Store|Car Wash");
        addSample("petron-pallocan", "Petron Pallocan", "Petron", "#E31837",
                "Pallocan, Batangas City, Batangas", 13.754145173686073, 121.07011438970179,
                "24 hours", "(043) 723-1111", "2025-04-28",
                58.50, 62.75, 67.20, 55.00, "ATM|Restroom|Convenience Store|Car Wash");
        addSample("petron-kumintang", "Petron Kumintang", "Petron", "#E31837",
                "Kumintang Ibaba, Batangas City, Batangas", 13.7560, 121.0580,
                "24 hours", "(043) 723-2222", "2025-04-29",
                58.35, 62.60, 67.05, 54.85, "ATM|Restroom|Convenience Store|Tire Service");
        addSample("caltex-diversion", "Caltex Diversion Road", "Caltex", "#0055A5",
                "Diversion Road, Balagtas, Batangas City", 13.7650, 121.0680,
                "5:00 AM - 11:00 PM", "(043) 723-3333", "2025-04-28",
                58.45, 62.70, 67.15, 54.95, "Restroom|Convenience Store|Air & Water");
        addSample("phoenix-pallocan", "Phoenix Pallocan", "Phoenix", "#F36F21",
                "Pallocan West, Batangas City, Batangas", 13.7480, 121.0520,
                "24 hours", "(043) 723-4444", "2025-04-29",
                58.15, 62.40, 66.85, 54.65, "Restroom|Convenience Store");
        addSample("seaoil-bolan", "SEAOIL Bolan", "SEAOIL", "#00A651",
                "Bolan, Batangas City, Batangas", 13.7720, 121.0820,
                "24 hours", "(043) 723-5555", "2025-04-27",
                58.05, 62.30, 66.75, 54.55, "Restroom|Convenience Store|Car Wash");
        addSample("shell-gulod", "Shell Gulod Labac", "Shell", "#FBCE07",
                "Gulod Labac, Batangas City, Batangas", 13.7620, 121.0480,
                "24 hours", "(043) 723-6666", "2025-04-29",
                58.55, 62.80, 67.25, 55.05, "ATM|Restroom|Convenience Store|Tire Service");
        addSample("petron-nasugbu-highway", "Petron Nasugbu Highway", "Petron", "#E31837",
                "Nasugbu Highway, Balagtas, Batangas City", 13.7700, 121.0750,
                "24 hours", "(043) 723-7777", "2025-04-28",
                58.40, 62.65, 67.10, 54.90, "ATM|Restroom|Convenience Store|Car Wash|Air & Water");
        addSample("caltex-kalayaan", "Caltex Kalayaan", "Caltex", "#0055A5",
                "Kalayaan, Batangas City, Batangas", 13.7520, 121.0420,
                "5:00 AM - 11:00 PM", "(043) 723-8888", "2025-04-29",
                58.48, 62.73, 67.18, 54.98, "Restroom|Convenience Store");
        addSample("independent-sorosoro", "Sorosoro Fuel Station", "Independent", "#6B7280",
                "Sorosoro Karsada, Batangas City, Batangas", 13.7430, 121.0350,
                "6:00 AM - 9:00 PM", null, "2025-04-26",
                57.85, 62.10, 66.55, 0, "Restroom");
        addSample("total-san-isidro", "Total San Isidro", "Total", "#DA291C",
                "San Isidro, Batangas City, Batangas", 13.7580, 121.0650,
                "24 hours", "(043) 723-9999", "2025-04-29",
                58.42, 62.67, 67.12, 54.92, "ATM|Restroom|Convenience Store|Air & Water");
        addSample("phoenix-libjo", "Phoenix Libjo", "Phoenix", "#F36F21",
                "Libjo, Batangas City, Batangas", 13.7780, 121.0880,
                "24 hours", "(043) 723-0000", "2025-04-28",
                58.20, 62.45, 66.90, 54.70, "Restroom|Convenience Store|Car Wash");
        addSample("seaoil-mabini", "SEAOIL Alangilan", "SEAOIL", "#00A651",
                "Mabini Avenue, Batangas City, Batangas", 13.7500, 121.0550,
                "24 hours", "(043) 723-1212", "2025-04-29",
                58.10, 62.35, 66.80, 54.60, "Restroom|Convenience Store");
        addSample("shell-poblacion", "Shell Poblacion", "Shell", "#FBCE07",
                "Poblacion, Batangas City, Batangas", 13.7565, 121.0584,
                "24 hours", "(043) 723-2323", "2025-04-29",
                58.60, 62.85, 67.30, 55.10, "ATM|Restroom|Convenience Store|Tire Service|Car Wash");
    }

    private void addSample(String id, String name, String brand, String brandColor, String address,
                           double lat, double lng, String hours, String contact, String updated,
                           double diesel, double regular, double premium, double kerosene,
                           String amenitiesCsv) {
        GasStation station = new GasStation(id, name, brand, brandColor, address, lat, lng,
                hours, contact, updated);
        if (diesel > 0) {
            station.addFuel(new DieselFuel(diesel, updated));
        }
        if (regular > 0) {
            station.addFuel(new GasolineFuel("Regular", regular, updated));
        }
        if (premium > 0) {
            station.addFuel(new GasolineFuel("Premium", premium, updated));
        }
        if (kerosene > 0) {
            station.addFuel(new KeroseneFuel(kerosene, updated));
        }
        station.setAmenities(splitAmenities(amenitiesCsv));
        stations.add(station);
    }

    private static ArrayList<String> splitAmenities(String csv) {
        ArrayList<String> result = new ArrayList<>();
        if (csv == null) {
            return result;
        }
        for (String part : csv.split("[,|]")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }

    // ------------------------------------------------------------------
    // Accessors and lookups
    // ------------------------------------------------------------------

    public ArrayList<GasStation> getStations() {
        return new ArrayList<>(stations);
    }

    public ArrayList<TripLog> getTrips() {
        return new ArrayList<>(trips);
    }

    public ArrayList<TripLog> getTripsNewestFirst() {
        ArrayList<TripLog> copy = new ArrayList<>(trips);
        copy.sort((a, b) -> b.getDate().compareTo(a.getDate()));
        return copy;
    }

    public ArrayList<VehicleProfile> getVehicles() {
        return new ArrayList<>(vehicles);
    }

    public ArrayList<PriceAlert> getAlerts() {
        return new ArrayList<>(alerts);
    }

    public ArrayList<PriceReport> getReports() {
        return new ArrayList<>(reports);
    }

    public ArrayList<PriceReport> getFlaggedReports() {
        ArrayList<PriceReport> flagged = new ArrayList<>();
        for (PriceReport report : reports) {
            if (PriceReport.FLAGGED.equals(report.getStatus())) {
                flagged.add(report);
            }
        }
        return flagged;
    }

    public ArrayList<AuditEntry> getAuditLog() {
        return new ArrayList<>(auditLog);
    }

    public GasStation findStationById(String id) {
        for (GasStation station : stations) {
            if (station.getId().equals(id)) {
                return station;
            }
        }
        return null;
    }

    public GasStation findStationByName(String name) {
        if (name == null) {
            return null;
        }
        for (GasStation station : stations) {
            if (station.getName().equalsIgnoreCase(name.trim())) {
                return station;
            }
        }
        return null;
    }

    public VehicleProfile findVehicleById(String id) {
        for (VehicleProfile vehicle : vehicles) {
            if (vehicle.getId().equals(id)) {
                return vehicle;
            }
        }
        return null;
    }

    private PriceReport findReport(String reportId) {
        for (PriceReport report : reports) {
            if (report.getId().equals(reportId)) {
                return report;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // Roles and permissions (from User.ts)
    // ------------------------------------------------------------------

    public boolean isAdmin() {
        return admin;
    }

    public String getUserName() {
        return userName;
    }

    public String getRoleLabel() {
        return admin ? "Admin" : "Regular User";
    }

    /** Applies the role carried by the signed-in account, without an audit entry. */
    public void applyRole(boolean adminRole) {
        admin = adminRole;
        userName = adminRole ? "Admin (Batangas City)" : "Guest User";
    }

    public void switchRole(boolean toAdmin) {
        if (toAdmin == admin) {
            return;
        }
        String from = getRoleLabel();
        admin = toAdmin;
        userName = toAdmin ? "Admin (Batangas City)" : "Guest User";
        logEvent("role_switched", "Switched role from " + from + " to " + getRoleLabel());
    }

    public boolean can(String permission) {
        if (admin) {
            return true;
        }
        return !("review_reports".equals(permission)
                || "manage_stations".equals(permission)
                || "view_audit_log".equals(permission));
    }

    // ------------------------------------------------------------------
    // Filtering and ranking
    // ------------------------------------------------------------------

    public ArrayList<GasStation> filterStations(String query, String fuelTypeKey,
                                                double radiusKm, double userLat, double userLng) {
        ArrayList<GasStation> result = new ArrayList<>();
        String needle = query == null ? "" : query.trim().toLowerCase();
        for (GasStation station : stations) {
            if (radiusKm > 0 && radiusKm < 999
                    && station.distanceTo(userLat, userLng) > radiusKm) {
                continue;
            }
            if (fuelTypeKey != null && !station.hasFuel(fuelTypeKey)) {
                continue;
            }
            if (!needle.isEmpty()) {
                String haystack = (station.getName() + " " + station.getBrand() + " "
                        + station.getAddress()).toLowerCase();
                if (!haystack.contains(needle)) {
                    continue;
                }
            }
            result.add(station);
        }
        return result;
    }

    public void sortByPrice(ArrayList<GasStation> list, String fuelTypeKey) {
        if (fuelTypeKey == null) {
            return;
        }
        list.sort((a, b) -> Double.compare(priceOrInfinity(a, fuelTypeKey), priceOrInfinity(b, fuelTypeKey)));
    }

    public void sortByDistance(ArrayList<GasStation> list, double userLat, double userLng) {
        list.sort((a, b) -> Double.compare(a.distanceTo(userLat, userLng), b.distanceTo(userLat, userLng)));
    }

    public void sortByBrand(ArrayList<GasStation> list) {
        list.sort((a, b) -> a.getBrand().compareToIgnoreCase(b.getBrand()));
    }

    public ArrayList<GasStation> rankStationsByPrice(String fuelTypeKey) {
        ArrayList<GasStation> copy = filterStations("", fuelTypeKey, 0, 0, 0);
        sortByPrice(copy, fuelTypeKey);
        return copy;
    }

    public ArrayList<GasStation> rankStationsByDistance(double userLat, double userLng) {
        ArrayList<GasStation> copy = filterStations("", null, 0, userLat, userLng);
        sortByDistance(copy, userLat, userLng);
        return copy;
    }

    public ArrayList<GasStation> rankStationsByBrand() {
        ArrayList<GasStation> copy = filterStations("", null, 0, 0, 0);
        sortByBrand(copy);
        return copy;
    }

    private double priceOrInfinity(GasStation station, String fuelTypeKey) {
        Fuel fuel = station.findFuel(fuelTypeKey);
        return fuel == null ? Double.MAX_VALUE : fuel.getPricePerLiter();
    }

    // ------------------------------------------------------------------
    // Price statistics and fill-cost formulas
    // ------------------------------------------------------------------

    public double getAveragePrice(String fuelTypeKey) {
        double sum = 0;
        int count = 0;
        for (GasStation station : stations) {
            Fuel fuel = station.findFuel(fuelTypeKey);
            if (fuel != null) {
                sum += fuel.getPricePerLiter();
                count++;
            }
        }
        return count == 0 ? 0 : sum / count;
    }

    public double getMostExpensivePrice(String fuelTypeKey) {
        double mostExpensive = 0;
        for (GasStation station : stations) {
            Fuel fuel = station.findFuel(fuelTypeKey);
            if (fuel != null && fuel.getPricePerLiter() > mostExpensive) {
                mostExpensive = fuel.getPricePerLiter();
            }
        }
        return mostExpensive;
    }

    public double getCheapestPrice(String fuelTypeKey) {
        double cheapest = 0;
        for (GasStation station : stations) {
            Fuel fuel = station.findFuel(fuelTypeKey);
            if (fuel != null && (cheapest == 0 || fuel.getPricePerLiter() < cheapest)) {
                cheapest = fuel.getPricePerLiter();
            }
        }
        return cheapest;
    }

    public GasStation getCheapestStation(String fuelTypeKey) {
        GasStation best = null;
        for (GasStation station : stations) {
            Fuel fuel = station.findFuel(fuelTypeKey);
            if (fuel == null) {
                continue;
            }
            if (best == null || fuel.getPricePerLiter() < best.priceOf(fuelTypeKey)) {
                best = station;
            }
        }
        return best;
    }

    /** Fill cost = price per liter * 40L tank. */
    public double calculateFillCost(double pricePerLiter) {
        if (pricePerLiter <= 0) {
            return 0;
        }
        return FuelMath.round2(pricePerLiter * TANK_SIZE_LITERS);
    }

    /** Savings = (most expensive price - selected price) * 40L tank. */
    public double calculateSavings(double selectedPrice, double mostExpensivePrice) {
        if (selectedPrice <= 0 || mostExpensivePrice <= 0) {
            return 0;
        }
        return FuelMath.round2((mostExpensivePrice - selectedPrice) * TANK_SIZE_LITERS);
    }

    // ------------------------------------------------------------------
    // Price updates and crowdsourced reports
    // ------------------------------------------------------------------

    public String freshTimestamp() {
        return FuelMath.nowStamp();
    }

    private Fuel createFuel(String typeKey, double price, String timestamp) {
        if (FuelTypes.DIESEL.equals(typeKey)) {
            return new DieselFuel(price, timestamp);
        }
        if (FuelTypes.GASOLINE_PREMIUM.equals(typeKey)) {
            return new GasolineFuel("Premium", price, timestamp);
        }
        if (FuelTypes.GASOLINE_REGULAR.equals(typeKey)) {
            return new GasolineFuel("Regular", price, timestamp);
        }
        if (FuelTypes.KEROSENE.equals(typeKey)) {
            return new KeroseneFuel(price, timestamp);
        }
        throw new IllegalArgumentException("Unknown fuel type: " + typeKey);
    }

    /** A fuel object used for previews when a station is unknown. */
    public Fuel referenceFuel(String typeKey) {
        double price = getAveragePrice(typeKey);
        if (price <= 0) {
            price = 1.0;
        }
        return createFuel(typeKey, price, FuelMath.todayStamp());
    }

    private void applyPrice(GasStation station, String typeKey, double price) {
        if (station == null) {
            return;
        }
        String timestamp = freshTimestamp();
        Fuel fuel = station.findFuel(typeKey);
        if (fuel == null) {
            station.addFuel(createFuel(typeKey, price, timestamp));
        } else {
            fuel.updatePrice(price, timestamp);
        }
        station.setLastUpdated(timestamp);
    }

    /**
     * Submits a price: rejected outside the plausible range, flagged when it
     * deviates more than 15% from the current price, otherwise verified and
     * applied immediately with a fresh timestamp.
     */
    public PriceReport submitPriceReport(String stationId, String fuelTypeKey, double submittedPrice,
                                         boolean stationPersonnel, String note) {
        if (!can("submit_price")) {
            logEvent("permission_denied", "Attempted to submit a price without permission");
            throw new IllegalStateException("You do not have permission to submit prices.");
        }
        GasStation station = findStationById(stationId);
        if (station == null) {
            throw new IllegalArgumentException("Station not found.");
        }
        if (!FuelTypes.isValid(fuelTypeKey)) {
            throw new IllegalArgumentException("Unknown fuel type.");
        }

        Fuel current = station.findFuel(fuelTypeKey);
        boolean hasPrevious = current != null;
        double previousPrice = hasPrevious ? current.getPricePerLiter() : 0;
        String source = admin ? "admin" : (stationPersonnel ? "station_personnel" : "user");

        PriceReport report = new PriceReport("rpt-" + System.currentTimeMillis(), station.getId(),
                station.getName(), fuelTypeKey, submittedPrice, previousPrice, hasPrevious,
                userName, admin ? "admin" : "user", source, note, freshTimestamp());

        ArrayList<String> reasons = new ArrayList<>();
        String status;
        if (Double.isNaN(submittedPrice) || Double.isInfinite(submittedPrice) || submittedPrice <= 0) {
            status = PriceReport.REJECTED;
            reasons.add("Price must be a positive number.");
        } else if (submittedPrice < MIN_PLAUSIBLE_PRICE || submittedPrice > MAX_PLAUSIBLE_PRICE) {
            status = PriceReport.REJECTED;
            reasons.add(String.format("PHP %.2f is outside the plausible range (PHP %.0f-PHP %.0f per liter).",
                    submittedPrice, MIN_PLAUSIBLE_PRICE, MAX_PLAUSIBLE_PRICE));
        } else if (!hasPrevious) {
            status = PriceReport.VERIFIED;
            reasons.add("No earlier price on file; accepted within the plausible range.");
        } else {
            double deviationPct = ((submittedPrice - previousPrice) / previousPrice) * 100;
            if (Math.abs(deviationPct) > OUTLIER_THRESHOLD_PCT) {
                status = PriceReport.FLAGGED;
                reasons.add(String.format("Extreme outlier: %+.1f%% vs current PHP %.2f (limit +/-%.0f%%).",
                        deviationPct, previousPrice, OUTLIER_THRESHOLD_PCT));
            } else {
                status = PriceReport.VERIFIED;
                reasons.add(String.format("Within +/-%.0f%% of the current PHP %.2f.",
                        OUTLIER_THRESHOLD_PCT, previousPrice));
            }
        }
        report.applyOutcome(status, reasons);

        reports.add(0, report);
        while (reports.size() > MAX_REPORTS) {
            reports.remove(reports.size() - 1);
        }

        String label = station.getName() + " | " + FuelTypes.label(fuelTypeKey) + " | "
                + FuelMath.formatPrice(submittedPrice);
        logEvent("price_submitted", label + " submitted by " + userName + " (" + source + ")");

        if (PriceReport.VERIFIED.equals(status)) {
            applyPrice(station, fuelTypeKey, submittedPrice);
            logEvent("price_auto_verified", label + " passed validation and was applied");
        } else if (PriceReport.FLAGGED.equals(status)) {
            logEvent("price_flagged", label + " flagged: " + report.getReasonsText());
        } else {
            logEvent("price_rejected", label + " rejected: " + report.getReasonsText());
        }
        return report;
    }

    public String reviewReport(String reportId, boolean approve) {
        if (!can("review_reports")) {
            logEvent("permission_denied", "Attempted to review a price report without permission");
            throw new IllegalStateException("Only admins can review reports.");
        }
        PriceReport report = findReport(reportId);
        if (report == null) {
            throw new IllegalArgumentException("Report not found.");
        }
        if (approve) {
            report.approve(userName);
        } else {
            report.reject(userName);
        }

        String label = report.getStationName() + " | " + FuelTypes.label(report.getFuelTypeKey())
                + " | " + FuelMath.formatPrice(report.getSubmittedPrice());
        if (approve) {
            applyPrice(findStationById(report.getStationId()), report.getFuelTypeKey(), report.getSubmittedPrice());
            logEvent("report_approved", label + " approved by " + userName);
        } else {
            logEvent("report_rejected", label + " rejected by " + userName);
        }
        return "Report " + (approve ? "approved" : "rejected") + ".";
    }

    // ------------------------------------------------------------------
    // Price alerts
    // ------------------------------------------------------------------

    public PriceAlert addAlert(String stationId, String fuelTypeKey, double targetPrice) {
        if (!can("manage_alerts")) {
            throw new IllegalStateException("You cannot manage alerts.");
        }
        if (stationId == null || stationId.trim().isEmpty()) {
            throw new IllegalArgumentException("Choose a station or 'any'.");
        }
        if (!PriceAlert.ANY_STATION.equals(stationId) && findStationById(stationId) == null) {
            throw new IllegalArgumentException("Station not found.");
        }
        if (!FuelTypes.isValid(fuelTypeKey)) {
            throw new IllegalArgumentException("Unknown fuel type.");
        }
        if (Double.isNaN(targetPrice) || Double.isInfinite(targetPrice) || targetPrice <= 0) {
            throw new IllegalArgumentException("Enter a target price above PHP 0.");
        }
        PriceAlert alert = new PriceAlert("alert-" + System.currentTimeMillis(), stationId, fuelTypeKey,
                targetPrice, true, freshTimestamp());
        alerts.add(0, alert);
        return alert;
    }

    public boolean removeAlert(String alertId) {
        return alerts.removeIf(alert -> alert.getId().equals(alertId));
    }

    public boolean toggleAlert(String alertId) {
        for (PriceAlert alert : alerts) {
            if (alert.getId().equals(alertId)) {
                alert.toggle();
                return true;
            }
        }
        return false;
    }

    public ArrayList<AlertHit> getTriggeredAlerts() {
        ArrayList<AlertHit> hits = new ArrayList<>();
        for (PriceAlert alert : alerts) {
            if (!alert.isActive()) {
                continue;
            }
            for (GasStation station : stations) {
                if (!alert.matchesStation(station.getId())) {
                    continue;
                }
                Fuel fuel = station.findFuel(alert.getFuelTypeKey());
                if (fuel != null && alert.matchesPrice(fuel.getPricePerLiter())) {
                    hits.add(new AlertHit(alert, station, fuel.getPricePerLiter()));
                }
            }
        }
        return hits;
    }

    public boolean isAlertHit(String stationId, String fuelTypeKey) {
        for (AlertHit hit : getTriggeredAlerts()) {
            if (hit.getStation().getId().equals(stationId)
                    && hit.getAlert().getFuelTypeKey().equals(fuelTypeKey)) {
                return true;
            }
        }
        return false;
    }

    /** One triggered alert together with the station and price that matched. */
    public static class AlertHit {
        private final PriceAlert alert;
        private final GasStation station;
        private final double price;

        public AlertHit(PriceAlert alert, GasStation station, double price) {
            this.alert = alert;
            this.station = station;
            this.price = price;
        }

        public PriceAlert getAlert() {
            return alert;
        }

        public GasStation getStation() {
            return station;
        }

        public double getPrice() {
            return price;
        }
    }

    // ------------------------------------------------------------------
    // Trips and vehicles
    // ------------------------------------------------------------------

    public TripLog logTrip(String date, String vehicleName, String vehicleType,
                           String startLocation, String endLocation,
                           double odometerStart, double odometerEnd, double litersRefueled,
                           String fuelTypeKey, String stationUsed, double totalCost) {
        if (!can("log_trips")) {
            throw new IllegalStateException("You cannot log trips.");
        }
        Fuel tripFuel = resolveTripFuel(stationUsed, fuelTypeKey);
        TripLog trip = new TripLog("trip-" + System.currentTimeMillis(), date, vehicleName, vehicleType,
                startLocation, endLocation, odometerStart, odometerEnd, litersRefueled, tripFuel,
                stationUsed, totalCost);
        trips.add(trip);
        return trip;
    }

    private Fuel resolveTripFuel(String stationUsed, String fuelTypeKey) {
        GasStation station = findStationByName(stationUsed);
        if (station != null && station.hasFuel(fuelTypeKey)) {
            return station.findFuel(fuelTypeKey);
        }
        return referenceFuel(fuelTypeKey);
    }

    public boolean deleteTrip(String tripId) {
        for (int i = 0; i < trips.size(); i++) {
            if (trips.get(i).getId().equals(tripId)) {
                trips.remove(i);
                return true;
            }
        }
        return false;
    }

    public VehicleProfile addVehicle(String name, String vehicleType, String plateNumber) {
        VehicleProfile vehicle = new VehicleProfile("vehicle-" + System.currentTimeMillis(), name,
                vehicleType, plateNumber, VehicleProfile.typicalEfficiency(vehicleType));
        vehicles.add(vehicle);
        return vehicle;
    }

    // ------------------------------------------------------------------
    // Dashboard summary
    // ------------------------------------------------------------------

    public double getTotalDistance() {
        double total = 0;
        for (TripLog trip : trips) {
            total += trip.getDistanceTraveled();
        }
        return FuelMath.round1(total);
    }

    public double getTotalLiters() {
        double total = 0;
        for (TripLog trip : trips) {
            total += trip.getLitersRefueled();
        }
        return FuelMath.round2(total);
    }

    public double getTotalSpending() {
        double total = 0;
        for (TripLog trip : trips) {
            total += trip.getTotalCost();
        }
        return FuelMath.round2(total);
    }

    public double getAverageEfficiency() {
        double total = 0;
        int count = 0;
        for (TripLog trip : trips) {
            if (trip.getFuelEfficiency() > 0) {
                total += trip.getFuelEfficiency();
                count++;
            }
        }
        return count == 0 ? 0 : FuelMath.round2(total / count);
    }

    public String getMostVisitedStation() {
        if (trips.isEmpty()) {
            return "N/A";
        }
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        for (TripLog trip : trips) {
            counts.merge(trip.getStationUsed(), 1, Integer::sum);
        }
        String best = "N/A";
        int bestCount = 0;
        for (String name : counts.keySet()) {
            if (counts.get(name) > bestCount) {
                best = name;
                bestCount = counts.get(name);
            }
        }
        return best;
    }

    public String getMostUsedFuelTypeKey() {
        if (trips.isEmpty()) {
            return "N/A";
        }
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        for (TripLog trip : trips) {
            counts.merge(trip.getFuelTypeKey(), 1, Integer::sum);
        }
        String best = "N/A";
        int bestCount = 0;
        for (String key : counts.keySet()) {
            if (counts.get(key) > bestCount) {
                best = key;
                bestCount = counts.get(key);
            }
        }
        return best;
    }

    public String getMostUsedFuelLabel() {
        String key = getMostUsedFuelTypeKey();
        return "N/A".equals(key) ? "N/A" : FuelTypes.label(key);
    }

    public TripLog getBestTrip() {
        TripLog best = null;
        for (TripLog trip : trips) {
            if (trip.getFuelEfficiency() > 0
                    && (best == null || trip.getFuelEfficiency() > best.getFuelEfficiency())) {
                best = trip;
            }
        }
        return best;
    }

    public TripLog getWorstTrip() {
        TripLog worst = null;
        for (TripLog trip : trips) {
            if (trip.getFuelEfficiency() > 0
                    && (worst == null || trip.getFuelEfficiency() < worst.getFuelEfficiency())) {
                worst = trip;
            }
        }
        return worst;
    }

    public double getTotalCo2Kg() {
        double total = 0;
        for (TripLog trip : trips) {
            total += trip.getCo2Kg();
        }
        return total;
    }

    public double getTreesNeeded() {
        return getTotalCo2Kg() / Fuel.KG_CO2_PER_TREE_PER_YEAR;
    }

    public int getTreesRoundedUp() {
        return (int) Math.ceil(getTreesNeeded());
    }

    /** Savings versus always buying at the most expensive station, per trip. */
    public double getEstimatedSavings() {
        double total = 0;
        for (TripLog trip : trips) {
            GasStation station = findStationByName(trip.getStationUsed());
            if (station == null) {
                continue;
            }
            Fuel fuel = station.findFuel(trip.getFuelTypeKey());
            double mostExpensive = getMostExpensivePrice(trip.getFuelTypeKey());
            if (fuel != null && mostExpensive > 0) {
                total += (mostExpensive - fuel.getPricePerLiter()) * trip.getLitersRefueled();
            }
        }
        return FuelMath.round2(total);
    }

    public LinkedHashMap<String, Integer> getStationVisits(int limit) {
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        for (TripLog trip : trips) {
            counts.merge(trip.getStationUsed(), 1, Integer::sum);
        }
        ArrayList<String> names = new ArrayList<>(counts.keySet());
        names.sort((a, b) -> Integer.compare(counts.get(b), counts.get(a)));
        LinkedHashMap<String, Integer> result = new LinkedHashMap<>();
        for (int i = 0; i < names.size() && i < limit; i++) {
            result.put(names.get(i), counts.get(names.get(i)));
        }
        return result;
    }

    public LinkedHashMap<String, Double> getFuelDistribution() {
        LinkedHashMap<String, Double> litersByType = new LinkedHashMap<>();
        for (TripLog trip : trips) {
            litersByType.merge(trip.getFuelTypeKey(), trip.getLitersRefueled(), Double::sum);
        }
        LinkedHashMap<String, Double> result = new LinkedHashMap<>();
        for (String key : litersByType.keySet()) {
            result.put(FuelTypes.label(key), FuelMath.round2(litersByType.get(key)));
        }
        return result;
    }

    // ------------------------------------------------------------------
    // Admin station management
    // ------------------------------------------------------------------

    public GasStation addStation(String name, String brand, String address, double lat, double lng,
                                 String hours, String contact, String amenitiesCsv, double[] prices) {
        if (!can("manage_stations")) {
            logEvent("permission_denied", "Attempted to add a station without permission");
            throw new IllegalStateException("Only admins can add stations.");
        }
        GasStation station = new GasStation("custom-" + System.currentTimeMillis(), name, brand,
                brandColorFor(brand), address, lat, lng, hours, contact, freshTimestamp());
        int added = 0;
        for (int i = 0; i < FuelTypes.ALL.length; i++) {
            if (prices != null && i < prices.length && prices[i] > 0) {
                station.addFuel(createFuel(FuelTypes.ALL[i], prices[i], station.getLastUpdated()));
                added++;
            }
        }
        if (added == 0) {
            throw new IllegalArgumentException("Enter at least one fuel price for a new station.");
        }
        station.setAmenities(splitAmenities(amenitiesCsv));
        stations.add(station);
        logEvent("station_added", "Added station \"" + station.getName() + "\" ("
                + station.getBrand() + ") at " + station.getAddress());
        return station;
    }

    public void editStation(String stationId, String name, String brand, String address,
                            double lat, double lng, String hours, String contact, String amenitiesCsv) {
        if (!can("manage_stations")) {
            logEvent("permission_denied", "Attempted to edit a station without permission");
            throw new IllegalStateException("Only admins can edit stations.");
        }
        GasStation station = findStationById(stationId);
        if (station == null) {
            throw new IllegalArgumentException("Station not found.");
        }
        station.setName(name);
        station.setBrand(brand);
        station.setAddress(address);
        station.setLatitude(lat);
        station.setLongitude(lng);
        station.setOperatingHours(hours);
        station.setContact(contact);
        station.setAmenities(splitAmenities(amenitiesCsv));
        logEvent("station_edited", "Edited station \"" + station.getName() + "\"");
    }

    public static String brandColorFor(String brand) {
        if ("Shell".equalsIgnoreCase(brand)) {
            return "#FBCE07";
        }
        if ("Petron".equalsIgnoreCase(brand)) {
            return "#E31837";
        }
        if ("Caltex".equalsIgnoreCase(brand)) {
            return "#0055A5";
        }
        if ("Phoenix".equalsIgnoreCase(brand)) {
            return "#F36F21";
        }
        if ("SEAOIL".equalsIgnoreCase(brand)) {
            return "#00A651";
        }
        if ("Total".equalsIgnoreCase(brand)) {
            return "#DA291C";
        }
        return "#6B7280";
    }

    public static String[] brands() {
        return new String[]{"Shell", "Petron", "Caltex", "Phoenix", "SEAOIL", "Total", "Independent"};
    }

    // ------------------------------------------------------------------
    // Audit trail
    // ------------------------------------------------------------------

    public void logEvent(String action, String details) {
        auditLog.add(0, new AuditEntry("aud-" + System.nanoTime(), freshTimestamp(), action,
                userName, getRoleLabel(), details));
        while (auditLog.size() > MAX_AUDIT_ENTRIES) {
            auditLog.remove(auditLog.size() - 1);
        }
    }
}
