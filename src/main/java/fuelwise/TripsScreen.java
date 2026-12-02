package fuelwise;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** "Trips" screen: trip cards with expandable details, mirroring TripLogger.tsx. */
public class TripsScreen extends JPanel {
    private final FuelWiseFrame frame;
    private final FuelWiseManager manager;
    private final JPanel list = UiTheme.vstack();
    private final JLabel subtitle = UiTheme.muted("");
    private String expandedId;

    public TripsScreen(FuelWiseFrame frame, FuelWiseManager manager) {
        this.frame = frame;
        this.manager = manager;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);

        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setBackground(UiTheme.BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.PANEL),
                new EmptyBorder(14, 20, 14, 20)));
        JPanel text = UiTheme.vstack();
        text.add(UiTheme.heading("Trip Logger"));
        UiTheme.gap(text, 3);
        text.add(subtitle);
        header.add(text, BorderLayout.WEST);

        JButton logTrip = UiTheme.primary("Log Trip", "plus");
        logTrip.addActionListener(event -> openTripForm());
        JPanel right = UiTheme.hstack(0);
        right.add(logTrip);
        header.add(right, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        list.setBorder(new EmptyBorder(14, 20, 22, 20));
        add(UiTheme.scroll(list), BorderLayout.CENTER);
        refresh();
    }

    private void openTripForm() {
        TripFormDialog dialog = new TripFormDialog(frame, manager);
        UiTheme.showDialog(dialog);
        refresh();
    }

    public void refresh() {
        ArrayList<TripLog> trips = manager.getTripsNewestFirst();
        subtitle.setText(trips.size() + " trip" + (trips.size() == 1 ? "" : "s") + " recorded");
        UiTheme.clear(list);

        if (trips.isEmpty()) {
            UiTheme.RoundedPanel empty = UiTheme.card();
            empty.setBorder(new EmptyBorder(34, 20, 34, 20));
            JLabel icon = new JLabel(UiTheme.newIcon("route", 32, UiTheme.PANEL));
            icon.setAlignmentX(CENTER_ALIGNMENT);
            empty.add(icon);
            UiTheme.gap(empty, 8);
            JLabel title = UiTheme.label("No trips logged yet", 12, UiTheme.MUTED, false);
            title.setAlignmentX(CENTER_ALIGNMENT);
            empty.add(title);
            UiTheme.gap(empty, 3);
            JLabel hint = UiTheme.label("Click \"Log Trip\" to record your first journey",
                    11, UiTheme.MUTED, false);
            hint.setAlignmentX(CENTER_ALIGNMENT);
            empty.add(hint);
            list.add(UiTheme.fullWidth(empty));
        } else {
            for (int i = 0; i < trips.size(); i++) {
                list.add(UiTheme.fullWidth(tripCard(trips.get(i))));
                if (i < trips.size() - 1) {
                    UiTheme.gap(list, 10);
                }
            }
        }
        list.revalidate();
        list.repaint();
    }

    private JPanel tripCard(TripLog trip) {
        boolean expanded = trip.getId().equals(expandedId);
        UiTheme.RoundedPanel card = new UiTheme.RoundedPanel(UiTheme.CARD, UiTheme.PANEL, 12);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(13, 14, 13, 14));

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);

        JPanel identity = UiTheme.hstack(11);
        identity.add(UiTheme.iconSquare("car", UiTheme.PRIMARY, UiTheme.PANEL, 40));
        JPanel text = UiTheme.vstack();
        text.add(UiTheme.label(trip.getStartLocation() + " \u2192 " + trip.getEndLocation(),
                12, UiTheme.TEXT, true));
        UiTheme.gap(text, 2);
        text.add(UiTheme.muted(trip.getDate() + "  •  " + trip.getVehicleName()
                + " (" + VehicleProfile.labelFor(trip.getVehicleType()) + ")"));
        identity.add(text);
        header.add(identity, BorderLayout.CENTER);

        JPanel right = UiTheme.hstack(10);
        right.add(UiTheme.label(UiTheme.peso(trip.getTotalCost()), 13, UiTheme.TEXT, true));
        JLabel chevron = new JLabel(UiTheme.newIcon(expanded ? "chevronUp" : "chevronDown",
                14, UiTheme.MUTED));
        right.add(chevron);
        header.add(right, BorderLayout.EAST);

        MouseAdapter toggle = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                expandedId = expanded ? null : trip.getId();
                refresh();
            }
        };
        header.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        header.addMouseListener(toggle);
        identity.addMouseListener(toggle);
        text.addMouseListener(toggle);
        card.add(header);

        if (expanded) {
            UiTheme.gap(card, 10);
            JPanel detail = UiTheme.vstack();
            detail.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 2, 0, 0, UiTheme.PANEL),
                    new EmptyBorder(0, 14, 0, 2)));

            JPanel metrics = new JPanel(new GridLayout(2, 3, 8, 8));
            metrics.setOpaque(false);
            metrics.add(metric("Distance", UiTheme.decimal(trip.getDistanceTraveled(), 1) + " km",
                    UiTheme.TEXT));
            metrics.add(metric("Efficiency", UiTheme.decimal(trip.getFuelEfficiency(), 2) + " km/L",
                    UiTheme.TEXT));
            metrics.add(metric("Cost/km", UiTheme.peso(trip.getCostPerKm()), UiTheme.TEXT));
            metrics.add(metric("CO2", UiTheme.decimal(trip.getCo2Kg(), 2) + " kg", UiTheme.TEXT));
            metrics.add(metric("Trees to offset", UiTheme.decimal(trip.getTreesNeeded(), 2),
                    UiTheme.GREEN));
            JPanel filler = new JPanel();
            filler.setOpaque(false);
            metrics.add(filler);
            detail.add(metrics);
            UiTheme.gap(detail, 9);

            detail.add(metaLine("fuel", FuelTypes.label(trip.getFuelTypeKey()) + "  •  "
                    + UiTheme.decimal(trip.getLitersRefueled(), 2) + "L"));
            detail.add(metaLine("map", trip.getStationUsed()));
            detail.add(metaLine("gauge", "Odo: " + UiTheme.decimal(trip.getOdometerStart(), 1)
                    + " \u2192 " + UiTheme.decimal(trip.getOdometerEnd(), 1) + " km"));
            UiTheme.gap(detail, 8);

            JButton delete = UiTheme.link("Delete trip", "trash", UiTheme.RED);
            delete.addActionListener(event -> deleteTrip(trip));
            JPanel deleteRow = UiTheme.hstack(0);
            deleteRow.add(delete);
            detail.add(deleteRow);

            card.add(detail);
        }
        return card;
    }

    private JPanel metric(String label, String value, Color color) {
        UiTheme.RoundedPanel box = new UiTheme.RoundedPanel(UiTheme.alpha(UiTheme.PANEL, 110), null, 8);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(new EmptyBorder(7, 8, 7, 8));
        JLabel labelText = UiTheme.label(label, 9, UiTheme.MUTED, false);
        labelText.setAlignmentX(CENTER_ALIGNMENT);
        JLabel valueText = UiTheme.label(value, 11, color, true);
        valueText.setAlignmentX(CENTER_ALIGNMENT);
        box.add(labelText);
        UiTheme.gap(box, 2);
        box.add(valueText);
        return box;
    }

    private JPanel metaLine(String icon, String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 1));
        row.setOpaque(false);
        row.add(new JLabel(UiTheme.newIcon(icon, 10, UiTheme.MUTED)));
        row.add(UiTheme.label(text, 10, UiTheme.MUTED, false));
        return row;
    }

    private void deleteTrip(TripLog trip) {
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete the trip from " + trip.getStartLocation() + " to " + trip.getEndLocation() + "?",
                "Delete trip", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            manager.deleteTrip(trip.getId());
            if (trip.getId().equals(expandedId)) {
                expandedId = null;
            }
            frame.refreshAll();
        }
    }
}
