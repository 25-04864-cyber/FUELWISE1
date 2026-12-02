package fuelwise;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.net.URI;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

/** Station detail modal, mirroring StationDetailModal.tsx. */
public class StationDetailDialog extends JDialog {
    private final FuelWiseFrame frame;
    private final FuelWiseManager manager;
    private final GasStation station;
    private final String transportMode;
    private final JPanel body = UiTheme.vstack();

    public StationDetailDialog(FuelWiseFrame frame, FuelWiseManager manager, GasStation station) {
        super(frame, station.getName(), true);
        this.frame = frame;
        this.manager = manager;
        this.station = station;
        this.transportMode = frame.getTransportMode();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Centred modal card over a blurred dashboard, like StationDetailModal.tsx
        // (no decorated title strip above the card).
        UiTheme.RoundedPanel card = new UiTheme.RoundedPanel(
                UiTheme.CARD, UiTheme.alpha(Color.WHITE, 26), 22);
        card.setLayout(new BorderLayout());
        card.add(buildCloseRow(), BorderLayout.NORTH);

        body.setBorder(new EmptyBorder(4, 18, 20, 18));
        JScrollPane scroll = UiTheme.scroll(body);
        card.add(scroll, BorderLayout.CENTER);
        card.add(buildFooter(), BorderLayout.SOUTH);
        UiTheme.setupOverlay(this, frame, card, 560, 820, false);
        render();
    }

    private JPanel buildCloseRow() {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(10, 10, 0, 10));
        UiTheme.IconButton close = UiTheme.iconButton("close");
        close.setToolTipText("Close");
        close.addActionListener(event -> dispose());
        row.add(close, BorderLayout.EAST);
        return row;
    }

    private void render() {
        UiTheme.clear(body);
        Color brand = UiTheme.hex(station.getBrandColor());
        double distance = station.distanceTo(UiTheme.USER_LAT, UiTheme.USER_LNG);

        // Header: the name sits flush with the brand badge beneath it.
        JPanel header = UiTheme.hstack(12);
        header.add(UiTheme.brandBadge(station, 48));
        JPanel names = UiTheme.vstack();
        JLabel title = UiTheme.label(station.getName(), 18, UiTheme.TEXT, true);
        title.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        names.add(title);
        UiTheme.gap(names, 4);
        JPanel meta = UiTheme.hstack(8);
        meta.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        meta.add(UiTheme.badge(station.getBrand(), brand, UiTheme.alpha(brand, 30)));
        meta.add(UiTheme.label(FuelMath.formatDistance(distance) + " away", 11, UiTheme.MUTED, false));
        names.add(meta);
        names.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        header.add(names);
        body.add(UiTheme.fullWidth(header));
        UiTheme.gap(body, 14);

        // Distance / travel time
        JPanel metrics = new JPanel(new GridLayout(1, 2, 10, 0));
        metrics.setOpaque(false);
        metrics.add(metricCard("map", "Distance", FuelMath.formatDistance(distance)));
        metrics.add(metricCard("navigation", "Travel Time",
                FuelMath.travelLabel(distance, transportMode)));
        body.add(UiTheme.fullWidth(metrics));
        UiTheme.gap(body, 10);

        // Address / hours / contact
        body.add(UiTheme.fullWidth(infoCard("map", "Address", station.getAddress(), null)));
        UiTheme.gap(body, 8);
        java.awt.Component hoursExtra = "24 hours".equalsIgnoreCase(station.getOperatingHours())
                ? UiTheme.badge("Always Open", UiTheme.GREEN, UiTheme.alpha(UiTheme.GREEN, 30)) : null;
        body.add(UiTheme.fullWidth(infoCard("clock", "Operating Hours",
                station.getOperatingHours(), hoursExtra)));
        if (station.getContact() != null && !station.getContact().isEmpty()) {
            UiTheme.gap(body, 8);
            body.add(UiTheme.fullWidth(infoCard("info", "Contact", station.getContact(), null)));
        }
        UiTheme.gap(body, 14);

        // Fuel prices
        JPanel fuelHeading = new JPanel(new BorderLayout(8, 0));
        fuelHeading.setOpaque(false);
        JPanel fuelTitle = UiTheme.hstack(6);
        fuelTitle.add(new JLabel(UiTheme.newIcon("fuel", 15, UiTheme.PRIMARY)));
        fuelTitle.add(UiTheme.subheading("Fuel Prices"));
        fuelHeading.add(fuelTitle, BorderLayout.WEST);
        fuelHeading.add(StationMeta.badge(manager, station), BorderLayout.EAST);
        body.add(UiTheme.fullWidth(fuelHeading));
        UiTheme.gap(body, 8);

        for (Fuel fuel : station.getFuels()) {
            body.add(UiTheme.fullWidth(fuelCard(fuel)));
            UiTheme.gap(body, 8);
        }

        // Amenities
        UiTheme.gap(body, 6);
        body.add(UiTheme.subheading("Amenities"));
        UiTheme.gap(body, 6);
        JPanel amenities = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        amenities.setOpaque(false);
        for (String amenity : station.getAmenities()) {
            amenities.add(UiTheme.badge(amenity, UiTheme.MUTED, UiTheme.alpha(UiTheme.PANEL, 150)));
        }
        if (station.getAmenities().isEmpty()) {
            amenities.add(UiTheme.muted("No amenities listed"));
        }
        body.add(UiTheme.fullWidth(amenities));

        UiTheme.gap(body, 10);
        JPanel updated = UiTheme.hstack(4);
        updated.add(new JLabel(UiTheme.newIcon("calendar", 10, UiTheme.MUTED)));
        updated.add(UiTheme.muted("Last updated: " + FuelMath.relativeTime(station.getLastUpdated())));
        body.add(UiTheme.fullWidth(updated));

        body.revalidate();
        body.repaint();
    }

    private JPanel metricCard(String icon, String label, String value) {
        UiTheme.RoundedPanel card = UiTheme.card();
        JPanel top = UiTheme.hstack(5);
        top.add(new JLabel(UiTheme.newIcon(icon, 12, UiTheme.MUTED)));
        top.add(UiTheme.label(label.toUpperCase(), 9, UiTheme.MUTED, false));
        card.add(top);
        UiTheme.gap(card, 4);
        card.add(UiTheme.label(value, 12, UiTheme.TEXT, true));
        return card;
    }

    private JPanel infoCard(String icon, String label, String value, java.awt.Component extra) {
        UiTheme.RoundedPanel card = UiTheme.card();
        JPanel top = UiTheme.hstack(5);
        top.add(new JLabel(UiTheme.newIcon(icon, 12, UiTheme.MUTED)));
        top.add(UiTheme.label(label.toUpperCase(), 9, UiTheme.MUTED, false));
        card.add(top);
        UiTheme.gap(card, 4);
        JPanel row = UiTheme.hstack(8);
        row.add(UiTheme.wrap(value, 380, 12, UiTheme.TEXT, false));
        if (extra != null) {
            row.add(extra);
        }
        card.add(row);
        return card;
    }

    private JPanel fuelCard(Fuel fuel) {
        double cheapest = cheapestPrice(fuel.getTypeKey());
        boolean isCheapest = Math.abs(fuel.getPricePerLiter() - cheapest) < 0.001;
        boolean alerted = manager.isAlertHit(station.getId(), fuel.getTypeKey());
        double fillCost = manager.calculateFillCost(fuel.getPricePerLiter());

        Color border = alerted ? UiTheme.alpha(UiTheme.YELLOW, 140)
                : isCheapest ? UiTheme.alpha(UiTheme.GREEN, 90) : UiTheme.PANEL;
        Color fill = alerted ? UiTheme.alpha(UiTheme.YELLOW, 16)
                : isCheapest ? UiTheme.alpha(UiTheme.GREEN, 14) : UiTheme.CARD;

        UiTheme.RoundedPanel card = new UiTheme.RoundedPanel(fill, border, 12);
        card.setLayout(new javax.swing.BoxLayout(card, javax.swing.BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(11, 11, 11, 11));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        JPanel tags = UiTheme.hstack(5);
        tags.add(UiTheme.label(FuelTypes.label(fuel.getTypeKey()), 11, UiTheme.MUTED, false));
        if (isCheapest) {
            tags.add(UiTheme.badge("Cheapest", UiTheme.GREEN, UiTheme.alpha(UiTheme.GREEN, 34)));
        }
        if (alerted) {
            tags.add(UiTheme.badge("Alert hit", UiTheme.YELLOW, UiTheme.alpha(UiTheme.YELLOW, 34)));
        }
        top.add(tags, BorderLayout.WEST);
        top.add(UiTheme.label(UiTheme.peso(fuel.getPricePerLiter()), 17,
                isCheapest ? UiTheme.GREEN : UiTheme.TEXT, true), BorderLayout.EAST);
        card.add(top);
        UiTheme.gap(card, 6);

        JPanel bottom = new JPanel(new BorderLayout(8, 0));
        bottom.setOpaque(false);
        JPanel fillInfo = UiTheme.hstack(4);
        fillInfo.add(new JLabel(UiTheme.newIcon("droplet", 10, UiTheme.MUTED)));
        fillInfo.add(UiTheme.muted(FuelWiseManager.TANK_SIZE_LITERS + "L tank fill:"));
        fillInfo.add(UiTheme.label(UiTheme.peso(fillCost), 11, UiTheme.TEXT, true));
        bottom.add(fillInfo, BorderLayout.WEST);
        if (!isCheapest) {
            bottom.add(UiTheme.label("+" + UiTheme.peso(fuel.getPricePerLiter() - cheapest)
                    + " vs cheapest", 10, UiTheme.RED, false), BorderLayout.EAST);
        }
        card.add(bottom);
        return card;
    }

    private double cheapestPrice(String fuelTypeKey) {
        double cheapest = Double.MAX_VALUE;
        for (GasStation other : manager.getStations()) {
            Fuel fuel = other.findFuel(fuelTypeKey);
            if (fuel != null) {
                cheapest = Math.min(cheapest, fuel.getPricePerLiter());
            }
        }
        return cheapest == Double.MAX_VALUE ? station.priceOf(fuelTypeKey) : cheapest;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new GridLayout(1, 2, 8, 0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.PANEL),
                new EmptyBorder(12, 16, 14, 16)));

        JButton report = UiTheme.dark("Report / Update Price", "flag");
        report.addActionListener(event -> {
            frame.openPriceReport(station);
            render();
        });
        JButton directions = UiTheme.primary("Get Directions", "navigation");
        directions.addActionListener(event -> openDirections());
        footer.add(report);
        footer.add(directions);
        return footer;
    }

    private void openDirections() {
        String url = "https://www.google.com/maps/dir/?api=1&destination="
                + station.getLatitude() + "," + station.getLongitude();
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, url, "Directions",
                        javax.swing.JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception exception) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Could not open your browser.\n" + url, "Directions",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
        }
    }
}
