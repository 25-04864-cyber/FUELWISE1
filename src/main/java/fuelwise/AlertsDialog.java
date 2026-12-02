package fuelwise;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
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

/** Price alerts dialog, mirroring AlertsPanel.tsx. */
public class AlertsDialog extends JDialog {
    private final FuelWiseFrame frame;
    private final FuelWiseManager manager;

    private final JPanel body = UiTheme.vstack();
    private final JComboBox<String> stationBox = UiTheme.combo(new String[]{"Any Batangas City station"});
    private final JComboBox<String> fuelBox = UiTheme.combo(new String[]{
            "Diesel", "Gasoline Regular", "Gasoline Premium", "Kerosene"});
    private final JTextField target = UiTheme.input("Target P/L");
    private final JLabel message = UiTheme.label("", 10, UiTheme.GREEN, false);
    private final ArrayList<String> stationIds = new ArrayList<>();

    public AlertsDialog(FuelWiseFrame frame, FuelWiseManager manager) {
        super(frame, "Price Alerts", true);
        this.frame = frame;
        this.manager = manager;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Side drawer over a blurred snapshot of the dashboard, like AlertsPanel.tsx.
        UiTheme.RoundedPanel card = new UiTheme.RoundedPanel(
                UiTheme.CARD, UiTheme.alpha(Color.WHITE, 26), 22);
        card.setLayout(new BorderLayout());
        card.add(buildHeader(), BorderLayout.NORTH);
        body.setBorder(new EmptyBorder(14, 16, 20, 16));
        card.add(UiTheme.scroll(body), BorderLayout.CENTER);
        UiTheme.setupOverlay(this, frame, card, 430, 0, true);

        JButton create = UiTheme.primary("Create alert");
        create.addActionListener(event -> createAlert());
        this.createButton = create;
        render();
    }

    private JButton createButton;

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.PANEL),
                new EmptyBorder(14, 16, 14, 16)));

        JPanel text = UiTheme.vstack();
        JPanel title = UiTheme.hstack(7);
        title.add(new JLabel(UiTheme.newIcon("bell", 16, UiTheme.PRIMARY)));
        title.add(UiTheme.label("Price Alerts", 15, UiTheme.TEXT, true));
        text.add(title);
        UiTheme.gap(text, 3);
        text.add(UiTheme.muted("Get notified when a price drops to your target."));
        header.add(text, BorderLayout.CENTER);

        UiTheme.IconButton close = UiTheme.iconButton("close");
        close.addActionListener(event -> dispose());
        header.add(close, BorderLayout.EAST);
        return header;
    }

    private void render() {
        UiTheme.clear(body);
        refreshStations();

        // Triggered alerts
        ArrayList<FuelWiseManager.AlertHit> hits = manager.getTriggeredAlerts();
        if (!hits.isEmpty()) {
            JPanel titleRow = UiTheme.hstack(6);
            titleRow.add(new JLabel(UiTheme.newIcon("bell", 13, UiTheme.GREEN)));
            titleRow.add(UiTheme.label("Triggered now (" + hits.size() + ")", 12, UiTheme.GREEN, true));
            body.add(titleRow);
            UiTheme.gap(body, 6);
            for (FuelWiseManager.AlertHit hit : hits) {
                UiTheme.RoundedPanel card = new UiTheme.RoundedPanel(
                        UiTheme.alpha(UiTheme.GREEN, 22), UiTheme.alpha(UiTheme.GREEN, 100), 12);
                card.setLayout(new javax.swing.BoxLayout(card, javax.swing.BoxLayout.Y_AXIS));
                card.setBorder(new EmptyBorder(10, 11, 10, 11));
                card.add(UiTheme.label(hit.getStation().getName(), 12, UiTheme.TEXT, true));
                UiTheme.gap(card, 2);
                card.add(UiTheme.wrap(FuelTypes.label(hit.getAlert().getFuelTypeKey()) + " is "
                        + UiTheme.peso(hit.getPrice()) + "/L, at or below your "
                        + UiTheme.peso(hit.getAlert().getTargetPrice()) + " target",
                        340, 10, UiTheme.GREEN, false));
                body.add(UiTheme.fullWidth(card));
                UiTheme.gap(body, 6);
            }
            UiTheme.gap(body, 8);
        }

        // New alert
        UiTheme.RoundedPanel form = UiTheme.card();
        form.add(UiTheme.subheading("New alert"));
        UiTheme.gap(form, 8);
        form.add(stationBox);
        UiTheme.gap(form, 8);
        JPanel row = new JPanel(new GridLayout(1, 2, 8, 0));
        row.setOpaque(false);
        row.add(fuelBox);
        row.add(target);
        form.add(row);
        UiTheme.gap(form, 6);
        form.add(message);
        UiTheme.gap(form, 8);
        form.add(UiTheme.fullWidth(createButton));
        body.add(UiTheme.fullWidth(form));
        UiTheme.gap(body, 14);

        // Saved alerts
        body.add(UiTheme.subheading("Your alerts (" + manager.getAlerts().size() + ")"));
        UiTheme.gap(body, 6);
        ArrayList<PriceAlert> alerts = manager.getAlerts();
        if (alerts.isEmpty()) {
            body.add(UiTheme.wrap("No alerts yet. Set a target price above to get started.",
                    360, 11, UiTheme.MUTED, false));
        }
        for (PriceAlert alert : alerts) {
            body.add(UiTheme.fullWidth(alertCard(alert)));
            UiTheme.gap(body, 6);
        }

        body.revalidate();
        body.repaint();
    }

    private void refreshStations() {
        int selected = stationBox.getSelectedIndex();
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement("Any Batangas City station");
        stationIds.clear();
        stationIds.add(PriceAlert.ANY_STATION);
        for (GasStation station : manager.getStations()) {
            model.addElement(station.getName());
            stationIds.add(station.getId());
        }
        stationBox.setModel(model);
        if (selected >= 0 && selected < model.getSize()) {
            stationBox.setSelectedIndex(selected);
        }
    }

    private JPanel alertCard(PriceAlert alert) {
        boolean triggered = false;
        for (FuelWiseManager.AlertHit hit : manager.getTriggeredAlerts()) {
            if (hit.getAlert().getId().equals(alert.getId())) {
                triggered = true;
                break;
            }
        }
        UiTheme.RoundedPanel card = new UiTheme.RoundedPanel(
                UiTheme.CARD,
                triggered ? UiTheme.alpha(UiTheme.GREEN, 100) : UiTheme.PANEL, 12);
        card.setLayout(new BorderLayout(8, 0));
        card.setBorder(new EmptyBorder(10, 11, 10, 11));

        JPanel text = UiTheme.vstack();
        text.add(UiTheme.label(stationName(alert.getStationId()), 12, UiTheme.TEXT, true));
        UiTheme.gap(text, 2);
        String activeLabel = alert.isActive() ? "" : "  (paused)";
        text.add(UiTheme.wrap(FuelTypes.label(alert.getFuelTypeKey()) + " at or below "
                + UiTheme.peso(alert.getTargetPrice()) + activeLabel, 230, 10, UiTheme.MUTED, false));
        card.add(text, BorderLayout.CENTER);

        JPanel actions = UiTheme.hstack(8);
        JButton toggle = UiTheme.link(alert.isActive() ? "Pause" : "Resume", null, UiTheme.MUTED);
        toggle.addActionListener(event -> {
            manager.toggleAlert(alert.getId());
            frame.refreshAll();
            render();
        });
        JButton delete = UiTheme.link("", "trash", UiTheme.RED);
        delete.setToolTipText("Delete alert");
        delete.addActionListener(event -> {
            manager.removeAlert(alert.getId());
            frame.refreshAll();
            render();
        });
        actions.add(toggle);
        actions.add(delete);
        card.add(actions, BorderLayout.EAST);

        if (!alert.isActive()) {
            card.setFill(UiTheme.alpha(UiTheme.CARD, 160));
        }
        return card;
    }

    private String stationName(String id) {
        if (PriceAlert.ANY_STATION.equals(id)) {
            return "Any station";
        }
        GasStation station = manager.findStationById(id);
        return station == null ? "Unknown station" : station.getName();
    }

    private void createAlert() {
        int index = stationBox.getSelectedIndex();
        String stationId = index >= 0 && index < stationIds.size()
                ? stationIds.get(index) : PriceAlert.ANY_STATION;
        String fuelKey = FuelTypes.ALL[Math.max(0, fuelBox.getSelectedIndex())];
        double price;
        try {
            price = Double.parseDouble(target.getText().trim());
        } catch (NumberFormatException exception) {
            message.setForeground(UiTheme.RED);
            message.setText("Enter a target price above P0.");
            return;
        }
        try {
            manager.addAlert(stationId, fuelKey, price);
            target.setText("");
            frame.refreshAll();
            render();
            message.setForeground(UiTheme.GREEN);
            message.setText("Alert created. It is checked against live prices.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            message.setForeground(UiTheme.RED);
            message.setText(exception.getMessage());
        }
    }
}
