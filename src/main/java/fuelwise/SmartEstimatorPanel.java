package fuelwise;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** "Smart Estimator" tab: is the cheaper, farther station worth the extra drive? */
public class SmartEstimatorPanel extends JPanel {
    private final FuelWiseManager manager;

    private final JComboBox<String> fuelBox = UiTheme.combo(new String[]{
            "Diesel", "Gasoline Regular", "Gasoline Premium", "Kerosene"});
    private final JTextField litersField = UiTheme.input("20");
    private final JTextField efficiencyField = UiTheme.input("12");
    private final JComboBox<String> nearPicker = UiTheme.combo(new String[]{"Autofill from a station..."});
    private final JComboBox<String> farPicker = UiTheme.combo(new String[]{"Autofill from a station..."});
    private final JTextField nearPrice = UiTheme.input("0.00");
    private final JTextField nearDistance = UiTheme.input("0.0");
    private final JTextField farPrice = UiTheme.input("0.00");
    private final JTextField farDistance = UiTheme.input("0.0");
    private final JPanel results = UiTheme.vstack();
    private final JLabel hint = UiTheme.muted("");

    private ArrayList<GasStation> orderedStations = new ArrayList<>();
    private boolean updating;

    public SmartEstimatorPanel(FuelWiseFrame frame, FuelWiseManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);

        litersField.setText("20");
        efficiencyField.setText("12");

        JPanel content = UiTheme.vstack();
        content.setBorder(new EmptyBorder(16, 20, 24, 20));

        JPanel titleRow = UiTheme.hstack(6);
        titleRow.add(new JLabel(UiTheme.newIcon("calculator", 15, UiTheme.PRIMARY)));
        titleRow.add(UiTheme.subheading("Smart Refuel Cost Estimator"));
        content.add(titleRow);
        UiTheme.gap(content, 4);
        content.add(UiTheme.wrap("Is the cheaper, farther station worth the extra driving? "
                + "Pick stations to autofill, or type your own numbers.", 760, 11, UiTheme.MUTED, false));
        UiTheme.gap(content, 14);

        UiTheme.RoundedPanel form = UiTheme.card();
        form.setLayout(new javax.swing.BoxLayout(form, javax.swing.BoxLayout.Y_AXIS));

        JPanel firstRow = new JPanel(new GridLayout(1, 3, 10, 0));
        firstRow.setOpaque(false);
        firstRow.add(fieldBlock("Fuel type (autofill)", fuelBox));
        firstRow.add(fieldBlock("Liters to refuel", litersField));
        firstRow.add(fieldBlock("Efficiency (km/L)", efficiencyField));
        form.add(firstRow);
        UiTheme.gap(form, 12);

        JPanel stationsRow = new JPanel(new GridLayout(1, 2, 12, 0));
        stationsRow.setOpaque(false);
        stationsRow.add(stationColumn("Nearest / current station", nearPicker,
                nearPrice, nearDistance));
        stationsRow.add(stationColumn("Cheaper, farther station", farPicker,
                farPrice, farDistance));
        form.add(stationsRow);
        UiTheme.gap(form, 12);

        JPanel actionRow = UiTheme.hstack(10);
        javax.swing.JButton estimate = UiTheme.primary("Estimate savings", "calculator");
        estimate.addActionListener(event -> compute());
        actionRow.add(estimate);
        actionRow.add(hint);
        form.add(actionRow);
        content.add(form);
        UiTheme.gap(content, 14);
        results.setAlignmentX(CENTER_ALIGNMENT);
        content.add(UiTheme.fullWidth(results));

        add(UiTheme.scroll(content), BorderLayout.CENTER);

        nearPicker.addActionListener(event -> autofill(nearPicker, true));
        farPicker.addActionListener(event -> autofill(farPicker, false));
        fuelBox.addActionListener(event -> {
            if (!updating) {
                compute();
            }
        });

        DocumentListener listener = new DocumentListener() {
            public void insertUpdate(DocumentEvent event) {
                compute();
            }

            public void removeUpdate(DocumentEvent event) {
                compute();
            }

            public void changedUpdate(DocumentEvent event) {
                compute();
            }
        };
        litersField.getDocument().addDocumentListener(listener);
        efficiencyField.getDocument().addDocumentListener(listener);
        nearPrice.getDocument().addDocumentListener(listener);
        nearDistance.getDocument().addDocumentListener(listener);
        farPrice.getDocument().addDocumentListener(listener);
        farDistance.getDocument().addDocumentListener(listener);
    }

    private JPanel fieldBlock(String label, java.awt.Component field) {
        JPanel block = UiTheme.vstack();
        block.add(UiTheme.label(label, 10, UiTheme.MUTED, false));
        UiTheme.gap(block, 4);
        block.add(field);
        return block;
    }

    private JPanel stationColumn(String title, JComboBox<String> picker,
                                 JTextField price, JTextField distance) {
        JPanel column = UiTheme.vstack();
        column.add(UiTheme.label(title, 11, UiTheme.TEXT, true));
        UiTheme.gap(column, 6);
        column.add(picker);
        UiTheme.gap(column, 6);
        JPanel row = new JPanel(new GridLayout(1, 2, 8, 0));
        row.setOpaque(false);
        row.add(fieldBlock("Price (P/L)", price));
        row.add(fieldBlock("Distance (km)", distance));
        column.add(row);
        return column;
    }

    private void autofill(JComboBox<String> picker, boolean near) {
        if (updating) {
            return;
        }
        int index = picker.getSelectedIndex();
        if (index <= 0 || index > orderedStations.size()) {
            return;
        }
        GasStation station = orderedStations.get(index - 1);
        String fuelKey = FuelTypes.ALL[Math.max(0, fuelBox.getSelectedIndex())];
        Fuel fuel = station.findFuel(fuelKey);
        if (fuel == null) {
            hint.setText(station.getName() + " does not sell that fuel.");
            hint.setForeground(UiTheme.YELLOW);
            return;
        }
        hint.setText("");
        String priceText = String.format("%.2f", fuel.getPricePerLiter());
        String distanceText = String.format("%.1f",
                station.distanceTo(UiTheme.USER_LAT, UiTheme.USER_LNG));
        if (near) {
            nearPrice.setText(priceText);
            nearDistance.setText(distanceText);
        } else {
            farPrice.setText(priceText);
            farDistance.setText(distanceText);
        }
        compute();
    }

    private static double number(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException exception) {
            return Double.NaN;
        }
    }

    private void compute() {
        RefuelEstimator.Result result = new RefuelEstimator(
                number(litersField.getText()),
                number(efficiencyField.getText()),
                number(nearPrice.getText()),
                number(nearDistance.getText()),
                number(farPrice.getText()),
                number(farDistance.getText())).calculate();
        render(result);
    }

    private void render(RefuelEstimator.Result result) {
        UiTheme.clear(results);
        if (!result.isValid()) {
            UiTheme.RoundedPanel empty = UiTheme.card();
            JLabel placeholder = UiTheme.label(
                    "Enter liters, efficiency and both prices to see the verdict.",
                    11, UiTheme.MUTED, false);
            placeholder.setAlignmentX(CENTER_ALIGNMENT);
            empty.add(placeholder);
            results.add(UiTheme.fullWidth(empty));
            results.revalidate();
            results.repaint();
            return;
        }

        JPanel stats = new JPanel(new GridLayout(1, 3, 10, 0));
        stats.setOpaque(false);
        stats.add(statCard("Gross fuel savings",
                (result.getGrossSavings() < 0 ? "-" : "") + UiTheme.peso(Math.abs(result.getGrossSavings())),
                "at the pump before driving", result.getGrossSavings() >= 0 ? UiTheme.GREEN : UiTheme.RED));
        stats.add(statCard("Extra travel cost", UiTheme.peso(result.getExtraTravelCost()),
                UiTheme.decimal(result.getExtraDistanceKm(), 1) + " km  •  "
                        + UiTheme.decimal(result.getExtraFuelLiters(), 2) + " L", UiTheme.TEXT));
        stats.add(statCard("Net savings",
                (result.getNetSavings() < 0 ? "-" : "") + UiTheme.peso(Math.abs(result.getNetSavings())),
                "after paying for the drive", result.getNetSavings() > 0 ? UiTheme.GREEN : UiTheme.RED));
        results.add(UiTheme.fullWidth(stats));
        UiTheme.gap(results, 12);

        boolean worth = result.isWorthIt();
        Color accent = worth ? UiTheme.GREEN : UiTheme.RED;
        UiTheme.RoundedPanel verdict = new UiTheme.RoundedPanel(
                UiTheme.alpha(accent, 26), UiTheme.alpha(accent, 110), 12);
        verdict.setLayout(new BorderLayout(12, 0));
        verdict.setBorder(new EmptyBorder(14, 14, 14, 14));
        JLabel icon = new JLabel(UiTheme.newIcon(worth ? "check" : "close", 22, accent));
        verdict.add(icon, BorderLayout.WEST);

        JPanel text = UiTheme.vstack();
        text.add(UiTheme.label(worth ? "Worth the Trip" : "Not Worth the Trip", 15, accent, true));
        String detail;
        if (worth) {
            detail = "You keep " + UiTheme.peso(result.getNetSavings())
                    + " after paying for the extra driving.";
        } else if (result.getBreakEvenLiters() != null) {
            detail = "You would need to buy about "
                    + UiTheme.decimal(result.getBreakEvenLiters(), 1) + " L to break even.";
        } else {
            detail = "The farther station is not cheaper, so the extra driving cannot pay off.";
        }
        text.add(UiTheme.wrap(detail, 640, 11, UiTheme.MUTED, false));
        verdict.add(text, BorderLayout.CENTER);
        results.add(UiTheme.fullWidth(verdict));
        UiTheme.gap(results, 8);
        results.add(UiTheme.wrap("Extra travel is the round trip to the farther station minus the "
                + "round trip to the nearest one, priced at the nearest station's rate.",
                760, 10, UiTheme.MUTED, false));

        results.revalidate();
        results.repaint();
    }

    private JPanel statCard(String label, String value, String note, Color valueColor) {
        UiTheme.RoundedPanel card = UiTheme.card();
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.PANEL), new EmptyBorder(11, 11, 11, 11)));
        JLabel labelText = UiTheme.label(label, 10, UiTheme.MUTED, false);
        labelText.setAlignmentX(LEFT_ALIGNMENT);
        card.add(labelText);
        UiTheme.gap(card, 4);
        JLabel valueText = UiTheme.label(value, 15, valueColor, true);
        valueText.setAlignmentX(LEFT_ALIGNMENT);
        card.add(valueText);
        JLabel noteText = UiTheme.label(note, 9, UiTheme.MUTED, false);
        noteText.setAlignmentX(LEFT_ALIGNMENT);
        card.add(noteText);
        return card;
    }

    /** Rebuilds the station pickers and recalculates when the app data changes. */
    public void refresh() {
        updating = true;
        orderedStations = manager.rankStationsByDistance(UiTheme.USER_LAT, UiTheme.USER_LNG);
        DefaultComboBoxModel<String> nearModel = new DefaultComboBoxModel<>();
        DefaultComboBoxModel<String> farModel = new DefaultComboBoxModel<>();
        nearModel.addElement("Autofill from a station...");
        farModel.addElement("Autofill from a station...");
        for (GasStation station : orderedStations) {
            double distance = station.distanceTo(UiTheme.USER_LAT, UiTheme.USER_LNG);
            String item = station.getName() + " (" + FuelMath.formatDistance(distance) + ")";
            nearModel.addElement(item);
            farModel.addElement(item);
        }
        nearPicker.setModel(nearModel);
        farPicker.setModel(farModel);
        nearPicker.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        farPicker.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        updating = false;
        compute();
    }
}
