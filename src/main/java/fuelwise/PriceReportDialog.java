package fuelwise;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Report / Update Price dialog, mirroring PriceReportModal.tsx. */
public class PriceReportDialog extends JDialog {
    private final FuelWiseFrame frame;
    private final FuelWiseManager manager;
    private final GasStation station;

    private final JPanel root = new JPanel(new BorderLayout());
    private final JComboBox<String> fuelBox = UiTheme.combo(new String[]{
            "Diesel", "Gasoline Regular", "Gasoline Premium", "Kerosene"});
    private final JTextField priceField = UiTheme.input("0.00");
    private final JTextField noteField = UiTheme.input("e.g. Seen on the pump display today");
    private final JCheckBox personnel = new JCheckBox("I work at this station");
    private final JLabel currentPrice = UiTheme.muted("");
    private final JLabel preview = UiTheme.muted("");
    private final JLabel error = UiTheme.label("", 10, UiTheme.RED, false);

    public PriceReportDialog(FuelWiseFrame frame, FuelWiseManager manager, GasStation station) {
        super(frame, "Report / Update Price", true);
        this.frame = frame;
        this.manager = manager;
        this.station = station;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(470, 610);
        setResizable(false);
        setLocationRelativeTo(frame);
        getContentPane().setBackground(UiTheme.BG);
        root.setBackground(UiTheme.BG);
        setContentPane(root);

        personnel.setOpaque(false);
        personnel.setForeground(UiTheme.MUTED);
        personnel.setFont(UiTheme.font(11, false));
        personnel.setFocusPainted(false);
        personnel.setVisible(!manager.isAdmin());

        renderForm();
    }

    private void renderForm() {
        root.removeAll();
        JPanel body = UiTheme.vstack();
        body.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel titleRow = UiTheme.hstack(6);
        titleRow.add(new JLabel(UiTheme.newIcon("flag", 15, UiTheme.PRIMARY)));
        titleRow.add(UiTheme.subheading("Report / Update Price"));
        body.add(titleRow);
        UiTheme.gap(body, 3);
        body.add(UiTheme.muted(station.getName()));
        UiTheme.gap(body, 14);

        body.add(UiTheme.label("Fuel type", 11, UiTheme.MUTED, false));
        UiTheme.gap(body, 4);
        body.add(fuelBox);
        UiTheme.gap(body, 4);
        body.add(currentPrice);
        UiTheme.gap(body, 12);

        body.add(UiTheme.label("New price (P per liter)", 11, UiTheme.MUTED, false));
        UiTheme.gap(body, 4);
        body.add(priceField);
        UiTheme.gap(body, 4);
        body.add(preview);
        UiTheme.gap(body, 12);

        body.add(UiTheme.label("Note (optional)", 11, UiTheme.MUTED, false));
        UiTheme.gap(body, 4);
        body.add(noteField);
        UiTheme.gap(body, 12);

        body.add(personnel);
        UiTheme.gap(body, 8);
        body.add(UiTheme.wrap("Submitting as " + manager.getUserName() + " (" + manager.getRoleLabel()
                + "). Prices more than " + UiTheme.decimal(FuelWiseManager.OUTLIER_THRESHOLD_PCT, 0)
                + "% away from the current price go to an admin for review. "
                + "Every submission is logged.", 400, 10, UiTheme.MUTED, false));
        UiTheme.gap(body, 8);
        body.add(error);
        UiTheme.gap(body, 10);

        JButton submit = UiTheme.primary("Submit price");
        submit.addActionListener(event -> submit());
        body.add(UiTheme.fullWidth(submit));
        root.add(body, BorderLayout.NORTH);

        fuelBox.addActionListener(event -> updateCurrentPrice());
        priceField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) {
                updatePreview();
            }

            public void removeUpdate(DocumentEvent event) {
                updatePreview();
            }

            public void changedUpdate(DocumentEvent event) {
                updatePreview();
            }
        });

        updateCurrentPrice();
        root.revalidate();
        root.repaint();
    }

    private String selectedFuelKey() {
        int index = Math.max(0, fuelBox.getSelectedIndex());
        return FuelTypes.ALL[index];
    }

    private void updateCurrentPrice() {
        Fuel fuel = station.findFuel(selectedFuelKey());
        currentPrice.setText(fuel == null ? "Current listed price: none yet"
                : "Current listed price: " + UiTheme.peso(fuel.getPricePerLiter()) + "/L");
        updatePreview();
    }

    private Double parsedPrice() {
        String text = priceField.getText();
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private void updatePreview() {
        Double price = parsedPrice();
        Fuel current = station.findFuel(selectedFuelKey());
        error.setText("");
        if (price == null || price <= 0) {
            preview.setText(" ");
            return;
        }
        if (price < FuelWiseManager.MIN_PLAUSIBLE_PRICE || price > FuelWiseManager.MAX_PLAUSIBLE_PRICE) {
            setPreview(String.format("P%.2f is outside the plausible range (P%.0f-P%.0f per liter).",
                    price, FuelWiseManager.MIN_PLAUSIBLE_PRICE, FuelWiseManager.MAX_PLAUSIBLE_PRICE),
                    UiTheme.RED);
        } else if (current == null) {
            setPreview("No earlier price on file; accepted within the plausible range.", UiTheme.GREEN);
        } else {
            double deviation = ((price - current.getPricePerLiter()) / current.getPricePerLiter()) * 100;
            if (Math.abs(deviation) > FuelWiseManager.OUTLIER_THRESHOLD_PCT) {
                setPreview(String.format("Extreme outlier: %+.1f%% vs current P%.2f (limit +/-%.0f%%).",
                        deviation, current.getPricePerLiter(),
                        FuelWiseManager.OUTLIER_THRESHOLD_PCT), UiTheme.YELLOW);
            } else {
                setPreview(String.format("Within +/-%.0f%% of the current P%.2f.",
                        FuelWiseManager.OUTLIER_THRESHOLD_PCT, current.getPricePerLiter()),
                        UiTheme.GREEN);
            }
        }
    }

    private void setPreview(String text, Color color) {
        preview.setText("<html><div style='width:400px'>" + text + "</div></html>");
        preview.setForeground(color);
        preview.setFont(UiTheme.font(10, false));
    }

    private void submit() {
        Double price = parsedPrice();
        if (price == null) {
            error.setText("Enter a valid price in pesos.");
            return;
        }
        try {
            PriceReport report = manager.submitPriceReport(station.getId(), selectedFuelKey(), price,
                    personnel.isSelected(), noteField.getText());
            frame.refreshAll();
            renderResult(report);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            error.setText(exception.getMessage());
        }
    }

    private void renderResult(PriceReport report) {
        root.removeAll();
        JPanel body = UiTheme.vstack();
        body.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel titleRow = UiTheme.hstack(6);
        titleRow.add(new JLabel(UiTheme.newIcon("flag", 15, UiTheme.PRIMARY)));
        titleRow.add(UiTheme.subheading("Report / Update Price"));
        body.add(titleRow);
        UiTheme.gap(body, 3);
        body.add(UiTheme.muted(station.getName()));
        UiTheme.gap(body, 16);

        String status = report.getStatus();
        boolean verified = PriceReport.VERIFIED.equals(status);
        boolean flagged = PriceReport.FLAGGED.equals(status);
        Color accent = verified ? UiTheme.GREEN : flagged ? UiTheme.YELLOW : UiTheme.RED;
        String message;
        if (verified) {
            message = "Price verified and updated. Thank you!";
        } else if (flagged) {
            message = "Price flagged for admin review: " + report.getReasonsText();
        } else {
            message = "Price rejected: " + report.getReasonsText();
        }

        UiTheme.RoundedPanel banner = new UiTheme.RoundedPanel(
                UiTheme.alpha(accent, 26), UiTheme.alpha(accent, 100), 12);
        banner.setLayout(new BorderLayout(10, 0));
        banner.setBorder(new EmptyBorder(12, 12, 12, 12));
        banner.add(new JLabel(UiTheme.newIcon(verified ? "check" : flagged ? "info" : "close",
                18, accent)), BorderLayout.WEST);
        banner.add(UiTheme.wrap(message, 340, 12, accent, false), BorderLayout.CENTER);
        body.add(UiTheme.fullWidth(banner));
        UiTheme.gap(body, 12);
        body.add(UiTheme.muted("Status: " + status + "  •  " + FuelTypes.label(report.getFuelTypeKey())
                + "  •  " + UiTheme.peso(report.getSubmittedPrice()) + "/L"));

        JButton done = UiTheme.primary("Done");
        done.addActionListener(event -> dispose());
        body.add(javax.swing.Box.createVerticalStrut(18));
        body.add(UiTheme.fullWidth(done));

        root.add(body, BorderLayout.NORTH);
        root.revalidate();
        root.repaint();
    }
}
