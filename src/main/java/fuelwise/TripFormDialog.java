package fuelwise;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** New trip entry form, mirroring TripLogger.tsx's form and preview. */
public class TripFormDialog extends JDialog {
    private final FuelWiseFrame frame;
    private final FuelWiseManager manager;

    private final JComboBox<String> vehicleBox = UiTheme.combo(new String[]{});
    private final JTextField dateField = UiTheme.input("yyyy-MM-dd");
    private final JTextField fromField = UiTheme.input("Start location");
    private final JTextField toField = UiTheme.input("Destination");
    private final JTextField odometerStart = UiTheme.input("0");
    private final JTextField odometerEnd = UiTheme.input("0");
    private final JComboBox<String> fuelBox = UiTheme.combo(new String[]{
            "Diesel", "Gasoline Regular", "Gasoline Premium", "Kerosene"});
    private final JTextField litersField = UiTheme.input("0");
    private final JComboBox<String> stationBox = UiTheme.combo(new String[]{"Select station..."});
    private final JTextField costField = UiTheme.input("0.00");

    private final JLabel distanceValue = UiTheme.label("0.0 km", 11, UiTheme.TEXT, true);
    private final JLabel efficiencyValue = UiTheme.label("0.00 km/L", 11, UiTheme.TEXT, true);
    private final JLabel costKmValue = UiTheme.label("P0.00", 11, UiTheme.TEXT, true);
    private final JLabel co2Value = UiTheme.label("0.00 kg", 11, UiTheme.TEXT, true);
    private final JLabel treesValue = UiTheme.label("0.00", 11, UiTheme.GREEN, true);
    private final JLabel rating = UiTheme.label("", 10, UiTheme.MUTED, true);
    private final JLabel error = UiTheme.label("", 10, UiTheme.RED, false);

    private final ArrayList<VehicleProfile> vehicles = new ArrayList<>();
    private final ArrayList<GasStation> stations = new ArrayList<>();
    private String preferredVehicleId;

    public TripFormDialog(FuelWiseFrame frame, FuelWiseManager manager) {
        super(frame, "New Trip Entry", true);
        this.frame = frame;
        this.manager = manager;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(560, 820);
        setMinimumSize(new java.awt.Dimension(480, 560));
        setLocationRelativeTo(frame);
        getContentPane().setBackground(UiTheme.BG);
        setLayout(new BorderLayout());

        dateField.setText(FuelMath.todayStamp());
        refreshVehicles(null);
        refreshStations();

        JPanel content = UiTheme.vstack();
        content.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel titleRow = UiTheme.hstack(6);
        titleRow.add(new JLabel(UiTheme.newIcon("route", 15, UiTheme.PRIMARY)));
        titleRow.add(UiTheme.subheading("New Trip Entry"));
        content.add(titleRow);
        UiTheme.gap(content, 12);

        JPanel vehicleRow = new JPanel(new BorderLayout(8, 0));
        vehicleRow.setOpaque(false);
        vehicleRow.add(fieldBlock("Vehicle", vehicleBox), BorderLayout.CENTER);
        JButton addVehicle = UiTheme.dark("Add", "car");
        addVehicle.addActionListener(event -> showVehicleDialog());
        JPanel addWrapper = UiTheme.vstack();
        addWrapper.add(UiTheme.label(" ", 10, UiTheme.MUTED, false));
        UiTheme.gap(addWrapper, 4);
        addWrapper.add(addVehicle);
        vehicleRow.add(addWrapper, BorderLayout.EAST);
        content.add(vehicleRow);
        UiTheme.gap(content, 10);

        content.add(fieldBlock("Date", dateField));
        UiTheme.gap(content, 10);

        JPanel places = new JPanel(new GridLayout(1, 2, 10, 0));
        places.setOpaque(false);
        places.add(fieldBlock("From", fromField));
        places.add(fieldBlock("To", toField));
        content.add(places);
        UiTheme.gap(content, 10);

        JPanel odometer = new JPanel(new GridLayout(1, 2, 10, 0));
        odometer.setOpaque(false);
        odometer.add(fieldBlock("Odometer Start (km)", odometerStart));
        odometer.add(fieldBlock("Odometer End (km)", odometerEnd));
        content.add(odometer);
        UiTheme.gap(content, 10);

        JPanel fuelRow = new JPanel(new GridLayout(1, 2, 10, 0));
        fuelRow.setOpaque(false);
        fuelRow.add(fieldBlock("Fuel Type", fuelBox));
        fuelRow.add(fieldBlock("Liters Refueled", litersField));
        content.add(fuelRow);
        UiTheme.gap(content, 10);

        JPanel stationRow = new JPanel(new GridLayout(1, 2, 10, 0));
        stationRow.setOpaque(false);
        stationRow.add(fieldBlock("Station Used", stationBox));
        stationRow.add(fieldBlock("Total Cost (P)", costField));
        content.add(stationRow);
        UiTheme.gap(content, 12);

        content.add(UiTheme.fullWidth(buildPreview()));
        UiTheme.gap(content, 8);
        content.add(error);
        UiTheme.gap(content, 8);

        JButton save = UiTheme.primary("Save Trip", "check");
        save.addActionListener(event -> saveTrip());
        content.add(UiTheme.fullWidth(save));

        add(UiTheme.scroll(content), BorderLayout.CENTER);

        DocumentListener listener = new DocumentListener() {
            public void insertUpdate(DocumentEvent event) {
                updatePreview();
            }

            public void removeUpdate(DocumentEvent event) {
                updatePreview();
            }

            public void changedUpdate(DocumentEvent event) {
                updatePreview();
            }
        };
        odometerStart.getDocument().addDocumentListener(listener);
        odometerEnd.getDocument().addDocumentListener(listener);
        litersField.getDocument().addDocumentListener(listener);
        costField.getDocument().addDocumentListener(listener);
        fuelBox.addActionListener(event -> updatePreview());

        updatePreview();
    }

    private JPanel fieldBlock(String label, java.awt.Component field) {
        JPanel block = UiTheme.vstack();
        block.add(UiTheme.label(label, 10, UiTheme.MUTED, false));
        UiTheme.gap(block, 4);
        block.add(field);
        return block;
    }

    private JPanel buildPreview() {
        UiTheme.RoundedPanel card = UiTheme.card();
        JPanel title = UiTheme.hstack(5);
        title.add(new JLabel(UiTheme.newIcon("calculator", 10, UiTheme.MUTED)));
        title.add(UiTheme.label("AUTO-CALCULATED RESULTS", 9, UiTheme.MUTED, true));
        card.add(title);
        UiTheme.gap(card, 8);

        JPanel firstRow = new JPanel(new GridLayout(1, 3, 8, 0));
        firstRow.setOpaque(false);
        firstRow.add(previewCell("Distance", distanceValue));
        firstRow.add(previewCell("Efficiency", efficiencyValue));
        firstRow.add(previewCell("Cost/km", costKmValue));
        card.add(firstRow);
        UiTheme.gap(card, 8);

        JPanel secondRow = new JPanel(new GridLayout(1, 2, 8, 0));
        secondRow.setOpaque(false);
        secondRow.add(previewCell("CO2 Emissions", co2Value));
        secondRow.add(previewCell("Trees Needed to Offset", treesValue));
        card.add(secondRow);
        UiTheme.gap(card, 8);

        JLabel note = UiTheme.label("Uses the fuel's emission factor and",
                9, UiTheme.MUTED, false);
        note.setAlignmentX(LEFT_ALIGNMENT);
        card.add(note);
        JLabel noteTrees = UiTheme.label(Fuel.KG_CO2_PER_TREE_PER_YEAR
                + " kg CO2 absorbed per tree per year.", 9, UiTheme.MUTED, false);
        noteTrees.setAlignmentX(LEFT_ALIGNMENT);
        card.add(noteTrees);
        UiTheme.gap(card, 4);
        rating.setAlignmentX(LEFT_ALIGNMENT);
        card.add(rating);
        return card;
    }

    private JPanel previewCell(String label, JLabel value) {
        JPanel cell = UiTheme.vstack();
        JLabel name = UiTheme.label(label, 10, UiTheme.MUTED, false);
        name.setAlignmentX(CENTER_ALIGNMENT);
        value.setAlignmentX(CENTER_ALIGNMENT);
        cell.add(name);
        UiTheme.gap(cell, 2);
        cell.add(value);
        return cell;
    }

    private void refreshVehicles(String selectId) {
        String target = selectId != null ? selectId : preferredVehicleId;
        vehicles.clear();
        vehicles.addAll(manager.getVehicles());
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement("Select vehicle...");
        int selectedIndex = 0;
        for (int i = 0; i < vehicles.size(); i++) {
            VehicleProfile vehicle = vehicles.get(i);
            model.addElement(vehicle.getName() + " (" + vehicle.getTypeLabel() + ")");
            if (target != null && vehicle.getId().equals(target)) {
                selectedIndex = i + 1;
            }
        }
        vehicleBox.setModel(model);
        if (selectedIndex > 0) {
            vehicleBox.setSelectedIndex(selectedIndex);
        } else if (vehicles.size() == 1) {
            vehicleBox.setSelectedIndex(1);
        }
    }

    private void refreshStations() {
        int selected = stationBox.getSelectedIndex();
        stations.clear();
        stations.addAll(manager.getStations());
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement("Select station...");
        for (GasStation station : stations) {
            model.addElement(station.getName());
        }
        stationBox.setModel(model);
        if (selected > 0 && selected < model.getSize()) {
            stationBox.setSelectedIndex(selected);
        }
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

    private void updatePreview() {
        double start = number(odometerStart.getText());
        double end = number(odometerEnd.getText());
        double liters = number(litersField.getText());
        double cost = number(costField.getText());
        boolean finiteStart = !Double.isNaN(start);
        boolean finiteEnd = !Double.isNaN(end);
        boolean finiteLiters = !Double.isNaN(liters);
        boolean finiteCost = !Double.isNaN(cost);

        double distance = finiteStart && finiteEnd && end > start ? FuelMath.round1(end - start) : 0;
        double efficiency = distance > 0 && finiteLiters && liters > 0
                ? FuelMath.round2(distance / liters) : 0;
        double costPerKm = distance > 0 && finiteCost && cost > 0
                ? FuelMath.round2(cost / distance) : 0;

        String fuelKey = FuelTypes.ALL[Math.max(0, fuelBox.getSelectedIndex())];
        Fuel reference = manager.referenceFuel(fuelKey);
        double co2 = finiteLiters && liters > 0 ? liters * reference.calculateEmissionFactor() : 0;
        double trees = co2 / Fuel.KG_CO2_PER_TREE_PER_YEAR;

        distanceValue.setText(UiTheme.decimal(distance, 1) + " km");
        efficiencyValue.setText(UiTheme.decimal(efficiency, 2) + " km/L");
        costKmValue.setText(UiTheme.peso(costPerKm));
        co2Value.setText(UiTheme.decimal(co2, 2) + " kg");
        treesValue.setText(UiTheme.decimal(trees, 2));

        if (efficiency > 0) {
            String label = FuelMath.efficiencyRating(efficiency);
            Color color;
            if ("Excellent".equals(label)) {
                color = new Color(0x10B981);
            } else if ("Good".equals(label)) {
                color = UiTheme.BLUE;
            } else if ("Average".equals(label)) {
                color = UiTheme.YELLOW;
            } else if ("Below Average".equals(label)) {
                color = UiTheme.ORANGE;
            } else {
                color = UiTheme.RED;
            }
            efficiencyValue.setForeground(color);
            rating.setText(label);
            rating.setForeground(color);
        } else {
            efficiencyValue.setForeground(UiTheme.TEXT);
            rating.setText("");
        }
    }

    private void showVehicleDialog() {
        JDialog dialog = new JDialog(this, "Add New Vehicle", true);
        dialog.setSize(360, 330);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(UiTheme.BG);
        dialog.setLayout(new BorderLayout());

        JTextField name = UiTheme.input("Vehicle name");
        JComboBox<String> type = UiTheme.combo(VehicleProfile.LABELS);
        JTextField plate = UiTheme.input("Plate number (optional)");
        JLabel errorLabel = UiTheme.label("", 10, UiTheme.RED, false);

        JPanel body = UiTheme.vstack();
        body.setBorder(new EmptyBorder(16, 16, 16, 16));
        body.add(UiTheme.subheading("Add New Vehicle"));
        UiTheme.gap(body, 10);
        body.add(fieldBlock("Vehicle name", name));
        UiTheme.gap(body, 8);
        body.add(fieldBlock("Vehicle type", type));
        UiTheme.gap(body, 8);
        body.add(fieldBlock("Plate number (optional)", plate));
        UiTheme.gap(body, 8);
        body.add(errorLabel);
        UiTheme.gap(body, 8);
        JButton save = UiTheme.primary("Add Vehicle");
        save.addActionListener(event -> {
            try {
                if (name.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException("Enter a vehicle name.");
                }
                String typeKey = VehicleProfile.TYPES[Math.max(0, type.getSelectedIndex())];
                VehicleProfile vehicle = manager.addVehicle(name.getText(), typeKey, plate.getText());
                preferredVehicleId = vehicle.getId();
                refreshVehicles(vehicle.getId());
                frame.refreshAll();
                dialog.dispose();
            } catch (IllegalArgumentException exception) {
                errorLabel.setText(exception.getMessage());
            }
        });
        body.add(UiTheme.fullWidth(save));
        // Centre the whole form in the dialog instead of gluing it to the top.
        JPanel centred = new JPanel(new java.awt.GridBagLayout());
        centred.setBackground(UiTheme.BG);
        java.awt.GridBagConstraints slot = new java.awt.GridBagConstraints();
        slot.gridx = 0;
        slot.gridy = 0;
        slot.weightx = 1;
        slot.fill = java.awt.GridBagConstraints.HORIZONTAL;
        centred.add(body, slot);
        dialog.add(centred, BorderLayout.CENTER);
        UiTheme.showDialog(dialog);
    }

    private void saveTrip() {
        error.setText("");
        try {
            String date = dateField.getText().trim();
            if (date.isEmpty()) {
                throw new IllegalArgumentException("Enter the trip date (yyyy-MM-dd).");
            }
            try {
                LocalDate.parse(date);
            } catch (DateTimeParseException exception) {
                throw new IllegalArgumentException("Use the date format yyyy-MM-dd.");
            }
            int vehicleIndex = vehicleBox.getSelectedIndex();
            if (vehicleIndex <= 0 || vehicleIndex > vehicles.size()) {
                throw new IllegalArgumentException("Choose a vehicle for this trip.");
            }
            VehicleProfile vehicle = vehicles.get(vehicleIndex - 1);
            String from = fromField.getText().trim();
            String to = toField.getText().trim();
            if (from.isEmpty() || to.isEmpty()) {
                throw new IllegalArgumentException("Fill in the start and destination.");
            }

            double start = number(odometerStart.getText());
            double end = number(odometerEnd.getText());
            double liters = number(litersField.getText());
            double cost = number(costField.getText());
            if (Double.isNaN(start) || Double.isNaN(end) || Double.isNaN(liters)
                    || Double.isNaN(cost)) {
                throw new IllegalArgumentException("Enter numbers only for odometer, liters and cost.");
            }
            if (start < 0 || end < 0) {
                throw new IllegalArgumentException("Odometer readings cannot be negative.");
            }
            if (end < start) {
                throw new IllegalArgumentException(
                        "Odometer end must be equal to or higher than odometer start.");
            }
            if (liters <= 0 || cost <= 0) {
                throw new IllegalArgumentException("Liters refueled and total cost must be above 0.");
            }

            String fuelKey = FuelTypes.ALL[Math.max(0, fuelBox.getSelectedIndex())];
            int stationIndex = stationBox.getSelectedIndex();
            String stationName = stationIndex > 0 && stationIndex <= stations.size()
                    ? stations.get(stationIndex - 1).getName() : "Unknown Station";

            manager.logTrip(date, vehicle.getName(), vehicle.getVehicleType(), from, to,
                    start, end, liters, fuelKey, stationName, cost);
            frame.refreshAll();
            dispose();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            error.setText(exception.getMessage());
        }
    }
}
