package fuelwise;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Shared formulas: Haversine distance, rounding, travel time and formatting. */
public final class FuelMath {
    public static final double EARTH_RADIUS_KM = 6371.0;

    private static final DateTimeFormatter STAMP_SECONDS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter STAMP_ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final DateTimeFormatter STAMP_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private FuelMath() {
    }

    public static double round(double value, int decimals) {
        double factor = Math.pow(10, decimals);
        return Math.round(value * factor) / factor;
    }

    public static double round1(double value) {
        return round(value, 1);
    }

    public static double round2(double value) {
        return round(value, 2);
    }

    /**
     * Haversine distance in kilometers:
     * a = sin2(dLat/2) + cos(lat1) * cos(lat2) * sin2(dLng/2)
     * c = 2 * atan2(sqrt(a), sqrt(1 - a))
     * d = R * c
     */
    public static double haversine(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return round2(EARTH_RADIUS_KM * c);
    }

    public static String formatPrice(double price) {
        return String.format("PHP %.2f", price);
    }

    public static String formatDistance(double distanceKm) {
        if (distanceKm < 1) {
            return String.format("%.0f m", distanceKm * 1000);
        }
        return String.format("%.1f km", distanceKm);
    }

    /** City driving averages: motorcycle 40 km/h, car 30 km/h, walk 5 km/h. */
    public static int travelMinutes(double distanceKm, String mode) {
        double speed;
        if ("motorcycle".equalsIgnoreCase(mode)) {
            speed = 40;
        } else if ("walk".equalsIgnoreCase(mode)) {
            speed = 5;
        } else {
            speed = 30;
        }
        return (int) Math.ceil((distanceKm / speed) * 60);
    }

    public static String travelLabel(double distanceKm, String mode) {
        int minutes = travelMinutes(distanceKm, mode);
        if (minutes < 60) {
            return minutes + " min";
        }
        int hours = minutes / 60;
        int remainder = minutes % 60;
        if (remainder == 0) {
            return hours + (hours == 1 ? " hr" : " hrs");
        }
        return hours + " hr " + remainder + " min";
    }

    public static String efficiencyRating(double kmPerLiter) {
        if (kmPerLiter >= 20) {
            return "Excellent";
        }
        if (kmPerLiter >= 15) {
            return "Good";
        }
        if (kmPerLiter >= 10) {
            return "Average";
        }
        if (kmPerLiter >= 5) {
            return "Below Average";
        }
        return "Poor";
    }

    public static String nowStamp() {
        return LocalDateTime.now().format(STAMP_SECONDS);
    }

    public static String todayStamp() {
        return LocalDate.now().format(STAMP_DATE);
    }

    /** Mirrors formatRelativeTime from timeAgo.ts. */
    public static String relativeTime(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "unknown";
        }
        LocalDateTime moment = parseTimestamp(value.trim());
        if (moment == null) {
            return value;
        }
        long minutes = Duration.between(moment, LocalDateTime.now()).toMinutes();
        if (minutes < 0) {
            minutes = 0;
        }
        if (minutes < 1) {
            return "just now";
        }
        if (minutes < 60) {
            return minutes + " min" + (minutes == 1 ? "" : "s") + " ago";
        }
        long hours = minutes / 60;
        if (hours < 24) {
            return hours + " hr" + (hours == 1 ? "" : "s") + " ago";
        }
        long days = hours / 24;
        if (days < 30) {
            return days + " day" + (days == 1 ? "" : "s") + " ago";
        }
        return moment.toLocalDate().toString();
    }

    private static LocalDateTime parseTimestamp(String value) {
        for (DateTimeFormatter formatter : new DateTimeFormatter[]{STAMP_SECONDS, STAMP_ISO}) {
            try {
                return LocalDateTime.parse(value, formatter);
            } catch (Exception ignored) {
                // Try the next pattern.
            }
        }
        try {
            return LocalDate.parse(value, STAMP_DATE).atStartOfDay();
        } catch (Exception ignored) {
            return null;
        }
    }
}
