package fuelwise;

import javax.swing.JPanel;

/** Verification state helpers mirroring useFuelStore's priceMeta in the React app. */
public final class StationMeta {
    private StationMeta() {
    }

    public static boolean isVerified(FuelWiseManager manager, String stationId) {
        for (PriceReport report : manager.getReports()) {
            if (!report.getStationId().equals(stationId)) {
                continue;
            }
            if (PriceReport.VERIFIED.equals(report.getStatus())
                    || PriceReport.APPROVED.equals(report.getStatus())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isPending(FuelWiseManager manager, String stationId) {
        for (PriceReport report : manager.getReports()) {
            if (report.getStationId().equals(stationId)
                    && PriceReport.FLAGGED.equals(report.getStatus())) {
                return true;
            }
        }
        return false;
    }

    /** "Verified / Pending review / Unverified • Updated x ago" pill. */
    public static JPanel badge(FuelWiseManager manager, GasStation station) {
        boolean pending = isPending(manager, station.getId());
        boolean verified = isVerified(manager, station.getId());
        String label;
        java.awt.Color foreground;
        java.awt.Color background;
        if (pending) {
            label = "Pending review";
            foreground = UiTheme.BLUE;
            background = UiTheme.alpha(UiTheme.BLUE, 26);
        } else if (verified) {
            label = "Verified";
            foreground = UiTheme.GREEN;
            background = UiTheme.alpha(UiTheme.GREEN, 26);
        } else {
            label = "Unverified";
            foreground = UiTheme.YELLOW;
            background = UiTheme.alpha(UiTheme.YELLOW, 26);
        }
        String when = FuelMath.relativeTime(station.getLastUpdated());

        JPanel wrapper = UiTheme.hstack(0);
        UiTheme.Badge pill = UiTheme.badge(label + " • Updated " + when, foreground, background);
        wrapper.add(pill);
        return wrapper;
    }
}
