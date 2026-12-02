package fuelwise;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/** "Admin & Audit Logs" screen, mirroring AdminPanel.tsx. */
public class AdminScreen extends JPanel {
    private final FuelWiseFrame frame;
    private final FuelWiseManager manager;

    private final CardLayout rootLayout = new CardLayout();
    private final JPanel root = new JPanel(rootLayout);
    private final CardLayout tabLayout = new CardLayout();
    private final JPanel tabBody = new JPanel(tabLayout);

    private final JLabel subtitle = UiTheme.muted("");
    private final UiTheme.PillButton reportsTab = tabButton("Flagged reports", "flag");
    private final UiTheme.PillButton stationsTab = tabButton("Stations", "building");
    private final UiTheme.PillButton auditTab = tabButton("Audit log", "scroll");

    private final JPanel flaggedList = UiTheme.vstack();
    private final JPanel historyList = UiTheme.vstack();
    private final JLabel flaggedTitle = UiTheme.subheading("Waiting for review (0)");
    private final JLabel historyTitle = UiTheme.subheading("Recent submissions");
    private final JPanel stationList = UiTheme.vstack();
    private final JLabel stationTitle = UiTheme.subheading("All stations (0)");
    private final JLabel reportsMessage = UiTheme.label("", 10, UiTheme.GREEN, false);
    private final JLabel formMessage = UiTheme.label("", 10, UiTheme.GREEN, false);
    private final JLabel formTitle = UiTheme.subheading("Add a Batangas City station");

    private final JTextField nameField = UiTheme.input("Name");
    private final JComboBox<String> brandBox = UiTheme.combo(FuelWiseManager.brands());
    private final JTextField addressField = UiTheme.input("Address");
    private final JTextField latField = UiTheme.input("13.7565");
    private final JTextField lngField = UiTheme.input("121.0583");
    private final JTextField hoursField = UiTheme.input("24 hours");
    private final JTextField contactField = UiTheme.input("Contact (optional)");
    private final JTextField amenitiesField = UiTheme.input("ATM, Restroom, Convenience Store");
    private final JTextField[] priceFields = new JTextField[FuelTypes.ALL.length];
    private final JPanel pricesPanel = UiTheme.vstack();
    private final JButton saveButton = UiTheme.primary("Add station");
    private final JButton cancelButton = UiTheme.dark("Cancel");

    private final AuditTableModel auditModel = new AuditTableModel();
    private final JTable auditTable = new JTable(auditModel);
    private final JTextField auditFilter = UiTheme.input("Filter by action, person or details...");

    private String editingId;
    private String currentTab = "reports";

    public AdminScreen(FuelWiseFrame frame, FuelWiseManager manager) {
        this.frame = frame;
        this.manager = manager;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);

        add(buildTop(), BorderLayout.NORTH);
        root.setOpaque(false);
        root.add(buildLockedPanel(), "locked");
        root.add(buildAdminContent(), "admin");
        add(root, BorderLayout.CENTER);
        refresh();
    }

    private static UiTheme.PillButton tabButton(String label, String icon) {
        UiTheme.PillButton button = new UiTheme.PillButton(label, UiTheme.PANEL, UiTheme.MUTED,
                11, true, new java.awt.Insets(6, 10, 6, 10));
        button.setIcon(UiTheme.newIcon(icon, 12, UiTheme.MUTED));
        button.setIconTextGap(5);
        return button;
    }

    private JPanel buildTop() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UiTheme.BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.BG);
        header.setBorder(new EmptyBorder(14, 20, 10, 20));
        JPanel text = UiTheme.vstack();
        text.add(UiTheme.heading("Admin & Audit Logs"));
        UiTheme.gap(text, 3);
        text.add(subtitle);
        header.add(text, BorderLayout.WEST);
        top.add(header, BorderLayout.NORTH);

        JPanel tabs = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 0));
        tabs.setBackground(UiTheme.BG);
        tabs.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.PANEL),
                new EmptyBorder(0, 20, 10, 20)));
        reportsTab.addActionListener(event -> showTab("reports"));
        stationsTab.addActionListener(event -> showTab("stations"));
        auditTab.addActionListener(event -> showTab("audit"));
        tabs.add(reportsTab);
        tabs.add(stationsTab);
        tabs.add(auditTab);
        top.add(tabs, BorderLayout.SOUTH);
        return top;
    }

    private void showTab(String tab) {
        currentTab = tab;
        tabLayout.show(tabBody, tab);
        reportsTab.setActive("reports".equals(tab));
        stationsTab.setActive("stations".equals(tab));
        auditTab.setActive("audit".equals(tab));
        reportsTab.setIcon(UiTheme.newIcon("flag", 12,
                "reports".equals(tab) ? UiTheme.TEXT : UiTheme.MUTED));
        stationsTab.setIcon(UiTheme.newIcon("building", 12,
                "stations".equals(tab) ? UiTheme.TEXT : UiTheme.MUTED));
        auditTab.setIcon(UiTheme.newIcon("scroll", 12,
                "audit".equals(tab) ? UiTheme.TEXT : UiTheme.MUTED));
        if ("audit".equals(tab)) {
            refreshAudit();
        }
    }

    private JPanel buildLockedPanel() {
        JPanel locked = new JPanel(new java.awt.GridBagLayout());
        locked.setBackground(UiTheme.BG);
        locked.add(UiTheme.label("Sign in with an admin account to open this page.", 12,
                UiTheme.MUTED, false));
        return locked;
    }

    private JPanel buildAdminContent() {
        tabBody.setOpaque(false);

        JPanel reports = UiTheme.vstack();
        reports.setBorder(new EmptyBorder(14, 20, 24, 20));
        reports.add(UiTheme.fullWidth(reportsMessage));
        UiTheme.gap(reports, 6);
        reports.add(UiTheme.fullWidth(flaggedTitle));
        UiTheme.gap(reports, 6);
        reports.add(UiTheme.fullWidth(flaggedList));
        UiTheme.gap(reports, 16);
        reports.add(UiTheme.fullWidth(historyTitle));
        UiTheme.gap(reports, 6);
        reports.add(UiTheme.fullWidth(historyList));
        JPanel reportsPanel = new JPanel(new BorderLayout());
        reportsPanel.setOpaque(false);
        reportsPanel.add(UiTheme.scroll(reports), BorderLayout.CENTER);

        JPanel stations = UiTheme.vstack();
        stations.setBorder(new EmptyBorder(14, 20, 24, 20));
        stations.add(UiTheme.fullWidth(buildStationForm()));
        UiTheme.gap(stations, 16);
        stations.add(UiTheme.fullWidth(stationTitle));
        UiTheme.gap(stations, 6);
        stations.add(UiTheme.fullWidth(stationList));
        JPanel stationsPanel = new JPanel(new BorderLayout());
        stationsPanel.setOpaque(false);
        stationsPanel.add(UiTheme.scroll(stations), BorderLayout.CENTER);

        tabBody.add(reportsPanel, "reports");
        tabBody.add(stationsPanel, "stations");
        tabBody.add(buildAuditPanel(), "audit");
        showTab("reports");
        return tabBody;
    }

    private JPanel buildStationForm() {
        UiTheme.RoundedPanel card = UiTheme.card();
        JPanel titleRow = UiTheme.hstack(6);
        titleRow.add(new JLabel(UiTheme.newIcon("plus", 14, UiTheme.PRIMARY)));
        titleRow.add(formTitle);
        card.add(titleRow);
        UiTheme.gap(card, 9);

        JPanel nameBrand = new JPanel(new GridLayout(1, 2, 8, 0));
        nameBrand.setOpaque(false);
        nameBrand.add(fieldBlock("Name", nameField));
        nameBrand.add(fieldBlock("Brand", brandBox));
        card.add(nameBrand);
        UiTheme.gap(card, 8);

        card.add(fieldBlock("Address", addressField));
        UiTheme.gap(card, 8);

        JPanel coordinates = new JPanel(new GridLayout(1, 2, 8, 0));
        coordinates.setOpaque(false);
        coordinates.add(fieldBlock("Latitude", latField));
        coordinates.add(fieldBlock("Longitude", lngField));
        card.add(coordinates);
        UiTheme.gap(card, 8);

        JPanel hours = new JPanel(new GridLayout(1, 2, 8, 0));
        hours.setOpaque(false);
        hours.add(fieldBlock("Operating hours", hoursField));
        hours.add(fieldBlock("Contact (optional)", contactField));
        card.add(hours);
        UiTheme.gap(card, 8);

        card.add(fieldBlock("Amenities (comma separated)", amenitiesField));
        UiTheme.gap(card, 8);

        pricesPanel.setOpaque(false);
        JLabel pricesCaption = new JLabel("Starting prices (P/L, leave blank to skip a fuel)");
        pricesCaption.setFont(UiTheme.font(10, false));
        pricesCaption.setForeground(UiTheme.MUTED);
        pricesCaption.setAlignmentX(CENTER_ALIGNMENT);
        pricesPanel.add(pricesCaption);
        UiTheme.gap(pricesPanel, 5);
        JPanel priceGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        priceGrid.setOpaque(false);
        for (int i = 0; i < FuelTypes.ALL.length; i++) {
            priceFields[i] = UiTheme.input(FuelTypes.label(FuelTypes.ALL[i]));
            priceGrid.add(priceFields[i]);
        }
        pricesPanel.add(priceGrid);
        card.add(pricesPanel);
        UiTheme.gap(card, 8);

        card.add(formMessage);
        UiTheme.gap(card, 8);

        JPanel actions = UiTheme.hstack(8);
        saveButton.addActionListener(event -> saveStation());
        cancelButton.addActionListener(event -> resetForm());
        cancelButton.setVisible(false);
        actions.add(saveButton);
        actions.add(cancelButton);
        card.add(actions);
        return card;
    }

    private JPanel fieldBlock(String label, Component field) {
        JPanel block = UiTheme.vstack();
        // Captions sit in the middle of their column so every label in the form
        // lines up on the same vertical axis as the field it describes.
        JLabel caption = new JLabel(label);
        caption.setFont(UiTheme.font(10, false));
        caption.setForeground(UiTheme.MUTED);
        caption.setAlignmentX(CENTER_ALIGNMENT);
        caption.setHorizontalAlignment(JLabel.CENTER);
        block.add(caption);
        UiTheme.gap(block, 4);
        block.add(field);
        return block;
    }

    private JPanel buildAuditPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UiTheme.BG);

        JPanel filterWrap = new JPanel(new BorderLayout());
        filterWrap.setBackground(UiTheme.BG);
        filterWrap.setBorder(new EmptyBorder(12, 20, 10, 20));
        filterWrap.add(auditFilter, BorderLayout.CENTER);
        panel.add(filterWrap, BorderLayout.NORTH);

        styleAuditTable();
        UiTheme.RoundedPanel card = new UiTheme.RoundedPanel(UiTheme.CARD, UiTheme.PANEL, 12);
        card.setLayout(new BorderLayout());
        card.add(auditTable.getTableHeader(), BorderLayout.NORTH);
        card.add(UiTheme.scroll(auditTable), BorderLayout.CENTER);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UiTheme.BG);
        wrapper.setBorder(new EmptyBorder(0, 20, 16, 20));
        wrapper.add(card, BorderLayout.CENTER);
        panel.add(wrapper, BorderLayout.CENTER);

        auditFilter.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) {
                refreshAudit();
            }

            public void removeUpdate(DocumentEvent event) {
                refreshAudit();
            }

            public void changedUpdate(DocumentEvent event) {
                refreshAudit();
            }
        });
        return panel;
    }

    private void styleAuditTable() {
        auditTable.setBackground(UiTheme.CARD);
        auditTable.setForeground(UiTheme.TEXT);
        auditTable.setFont(UiTheme.font(11, false));
        auditTable.setRowHeight(44);
        auditTable.setShowGrid(false);
        auditTable.setIntercellSpacing(new Dimension(0, 0));
        auditTable.setFillsViewportHeight(true);
        auditTable.setSelectionBackground(UiTheme.PANEL);
        auditTable.setSelectionForeground(UiTheme.TEXT);
        auditTable.setFocusable(false);
        auditTable.getTableHeader().setReorderingAllowed(false);
        auditTable.getTableHeader().setPreferredSize(new Dimension(0, 34));
        auditTable.getTableHeader().setBackground(UiTheme.CARD);
        auditTable.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.PANEL));

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        source, value, selected, focus, row, column);
                label.setBackground(UiTheme.CARD);
                label.setForeground(UiTheme.MUTED);
                label.setFont(UiTheme.font(10, true));
                label.setBorder(new EmptyBorder(0, 12, 0, 12));
                return label;
            }
        };
        for (int i = 0; i < auditTable.getColumnCount(); i++) {
            auditTable.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
            auditTable.getColumnModel().getColumn(i).setCellRenderer(new AuditCellRenderer(i));
        }
        auditTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        auditTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        auditTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        auditTable.getColumnModel().getColumn(3).setPreferredWidth(430);
    }

    public void refresh() {
        subtitle.setText("Signed in as " + manager.getUserName()
                + ". Every action here is recorded.");
        if (!manager.can("view_audit_log")) {
            rootLayout.show(root, "locked");
            return;
        }
        rootLayout.show(root, "admin");

        int flaggedCount = manager.getFlaggedReports().size();
        reportsTab.setText("Flagged reports" + (flaggedCount > 0 ? " (" + flaggedCount + ")" : ""));
        stationsTab.setText("Stations (" + manager.getStations().size() + ")");
        auditTab.setText("Audit log (" + manager.getAuditLog().size() + ")");
        showTab(currentTab);

        buildReports();
        buildStations();
        refreshAudit();
    }

    private void buildReports() {
        UiTheme.clear(flaggedList);
        UiTheme.clear(historyList);
        ArrayList<PriceReport> flagged = manager.getFlaggedReports();
        flaggedTitle.setText("Waiting for review (" + flagged.size() + ")");
        if (flagged.isEmpty()) {
            flaggedList.add(UiTheme.wrap("No flagged price reports right now.",
                    700, 11, UiTheme.MUTED, false));
        }
        for (PriceReport report : flagged) {
            flaggedList.add(UiTheme.fullWidth(flaggedCard(report)));
            UiTheme.gap(flaggedList, 8);
        }

        ArrayList<PriceReport> history = new ArrayList<>();
        for (PriceReport report : manager.getReports()) {
            if (!PriceReport.FLAGGED.equals(report.getStatus()) && history.size() < 25) {
                history.add(report);
            }
        }
        historyTitle.setText("Recent submissions (" + history.size() + ")");
        if (history.isEmpty()) {
            historyList.add(UiTheme.wrap("No submissions yet.", 700, 11, UiTheme.MUTED, false));
        }
        for (PriceReport report : history) {
            historyList.add(UiTheme.fullWidth(historyCard(report)));
            UiTheme.gap(historyList, 6);
        }
    }

    private JPanel flaggedCard(PriceReport report) {
        UiTheme.RoundedPanel card = new UiTheme.RoundedPanel(UiTheme.CARD,
                UiTheme.alpha(UiTheme.YELLOW, 90), 12);
        card.setLayout(new BorderLayout(10, 0));
        card.setBorder(new EmptyBorder(11, 12, 11, 12));

        JPanel text = UiTheme.vstack();
        text.add(UiTheme.label(report.getStationName(), 12, UiTheme.TEXT, true));
        String previous = report.hasPreviousPrice()
                ? UiTheme.peso(report.getPreviousPrice()) : "none";
        text.add(UiTheme.label(FuelTypes.label(report.getFuelTypeKey()) + ": " + previous
                + " \u2192 " + UiTheme.peso(report.getSubmittedPrice()) + " ("
                + (report.getDeviationPct() > 0 ? "+" : "")
                + UiTheme.decimal(report.getDeviationPct(), 1) + "%)",
                10, UiTheme.MUTED, false));
        UiTheme.gap(text, 3);
        text.add(UiTheme.wrap(report.getReasonsText(), 560, 10, UiTheme.YELLOW, false));
        UiTheme.gap(text, 3);
        String byline = "By " + report.getSubmittedBy() + " ("
                + report.getSource().replace('_', ' ') + ")  •  "
                + FuelMath.relativeTime(report.getCreatedAt());
        if (!report.getNote().isEmpty()) {
            byline += "  •  \"" + report.getNote() + "\"";
        }
        text.add(UiTheme.wrap(byline, 560, 9, UiTheme.MUTED, false));
        card.add(text, BorderLayout.CENTER);

        JPanel actions = UiTheme.hstack(6);
        UiTheme.PillButton approve = new UiTheme.PillButton("Approve", UiTheme.alpha(UiTheme.GREEN, 40),
                UiTheme.GREEN, 10, true, new java.awt.Insets(5, 9, 5, 9));
        approve.addActionListener(event -> review(report, true));
        UiTheme.PillButton reject = new UiTheme.PillButton("Reject", UiTheme.alpha(UiTheme.RED, 40),
                UiTheme.RED, 10, true, new java.awt.Insets(5, 9, 5, 9));
        reject.addActionListener(event -> review(report, false));
        actions.add(approve);
        actions.add(reject);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private JPanel historyCard(PriceReport report) {
        UiTheme.RoundedPanel card = new UiTheme.RoundedPanel(UiTheme.CARD, UiTheme.PANEL, 10);
        card.setLayout(new BorderLayout(10, 0));
        card.setBorder(new EmptyBorder(9, 11, 9, 11));

        JPanel text = UiTheme.vstack();
        text.add(UiTheme.label(report.getStationName() + "  •  "
                + FuelTypes.label(report.getFuelTypeKey()) + "  •  "
                + UiTheme.peso(report.getSubmittedPrice()), 11, UiTheme.TEXT, false));
        String byline = report.getSubmittedBy() + "  •  "
                + FuelMath.relativeTime(report.getCreatedAt());
        if (report.getReviewedBy() != null && !report.getReviewedBy().isEmpty()) {
            byline += "  •  reviewed by " + report.getReviewedBy();
        }
        text.add(UiTheme.label(byline, 9, UiTheme.MUTED, false));
        card.add(text, BorderLayout.CENTER);

        Color statusColor;
        if (PriceReport.VERIFIED.equals(report.getStatus())
                || PriceReport.APPROVED.equals(report.getStatus())) {
            statusColor = UiTheme.GREEN;
        } else if (PriceReport.FLAGGED.equals(report.getStatus())) {
            statusColor = UiTheme.YELLOW;
        } else {
            statusColor = UiTheme.RED;
        }
        card.add(UiTheme.badge(report.getStatus(), statusColor,
                UiTheme.alpha(statusColor, 34)), BorderLayout.EAST);
        return card;
    }

    private void review(PriceReport report, boolean approve) {
        try {
            String result = manager.reviewReport(report.getId(), approve);
            frame.refreshAll();
            reportsMessage.setForeground(UiTheme.GREEN);
            reportsMessage.setText(result + " " + report.getStationName() + " price "
                    + UiTheme.peso(report.getSubmittedPrice()) + "/L.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            reportsMessage.setForeground(UiTheme.RED);
            reportsMessage.setText(exception.getMessage());
        }
    }

    private void buildStations() {
        UiTheme.clear(stationList);
        stationTitle.setText("All stations (" + manager.getStations().size() + ")");
        for (GasStation station : manager.getStations()) {
            UiTheme.RoundedPanel card = new UiTheme.RoundedPanel(UiTheme.CARD, UiTheme.PANEL, 10);
            card.setLayout(new BorderLayout(10, 0));
            card.setBorder(new EmptyBorder(9, 11, 9, 11));

            JPanel identity = UiTheme.hstack(9);
            identity.add(UiTheme.brandBadge(station, 32));
            JPanel text = UiTheme.vstack();
            JLabel stationName = UiTheme.label(station.getName(), 11, UiTheme.TEXT, true);
            // The name lines up with the brand word on the address line below it.
            stationName.setAlignmentX(LEFT_ALIGNMENT);
            text.add(stationName);
            JPanel addressLine = UiTheme.hstack(4);
            addressLine.setAlignmentX(LEFT_ALIGNMENT);
            addressLine.add(UiTheme.muted(station.getBrand() + "  •  " + station.getAddress()));
            text.add(addressLine);
            identity.add(text);
            card.add(identity, BorderLayout.CENTER);

            JButton edit = UiTheme.link("Edit", "edit", UiTheme.MUTED);
            edit.addActionListener(event -> startEdit(station));
            JPanel editWrap = UiTheme.hstack(0);
            editWrap.add(edit);
            card.add(editWrap, BorderLayout.EAST);
            stationList.add(UiTheme.fullWidth(card));
            UiTheme.gap(stationList, 6);
        }
    }

    private void startEdit(GasStation station) {
        editingId = station.getId();
        formMessage.setText("");
        nameField.setText(station.getName());
        selectBrand(station.getBrand());
        addressField.setText(station.getAddress());
        latField.setText(String.valueOf(station.getLatitude()));
        lngField.setText(String.valueOf(station.getLongitude()));
        hoursField.setText(station.getOperatingHours());
        contactField.setText(station.getContact() == null ? "" : station.getContact());
        amenitiesField.setText(String.join(", ", station.getAmenities()));
        for (JTextField field : priceFields) {
            field.setText("");
        }
        pricesPanel.setVisible(false);
        formTitle.setText("Edit station");
        saveButton.setText("Save changes");
        cancelButton.setVisible(true);
        pricesPanel.revalidate();
        revalidate();
    }

    private void selectBrand(String brand) {
        DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) brandBox.getModel();
        boolean found = false;
        for (int i = 0; i < model.getSize(); i++) {
            if (model.getElementAt(i).equalsIgnoreCase(brand)) {
                found = true;
                break;
            }
        }
        if (!found) {
            brandBox.addItem(brand);
        }
        brandBox.setSelectedItem(brand);
    }

    private void saveStation() {
        formMessage.setText("");
        try {
            String name = nameField.getText().trim();
            String address = addressField.getText().trim();
            if (name.isEmpty() || address.isEmpty()) {
                throw new IllegalArgumentException("Name and address are required.");
            }
            double lat = coordinate(latField.getText(), -90, 90, "Latitude");
            double lng = coordinate(lngField.getText(), -180, 180, "Longitude");
            String brand = brandBox.getSelectedItem() == null
                    ? "Independent" : brandBox.getSelectedItem().toString();
            String hours = hoursField.getText().trim().isEmpty()
                    ? "24 hours" : hoursField.getText().trim();
            String contact = contactField.getText().trim();
            String amenities = amenitiesField.getText().trim();

            if (editingId != null) {
                manager.editStation(editingId, name, brand, address, lat, lng, hours, contact, amenities);
                resetForm();
                setFormMessage("Station updated.", UiTheme.GREEN);
            } else {
                double[] prices = new double[FuelTypes.ALL.length];
                boolean anyPrice = false;
                for (int i = 0; i < priceFields.length; i++) {
                    String text = priceFields[i].getText().trim();
                    if (text.isEmpty()) {
                        continue;
                    }
                    double price;
                    try {
                        price = Double.parseDouble(text);
                    } catch (NumberFormatException exception) {
                        throw new IllegalArgumentException("Enter fuel prices as numbers.");
                    }
                    if (price <= 0) {
                        throw new IllegalArgumentException("Fuel prices must be above 0.");
                    }
                    prices[i] = price;
                    anyPrice = true;
                }
                if (!anyPrice) {
                    throw new IllegalArgumentException("Enter at least one fuel price for a new station.");
                }
                manager.addStation(name, brand, address, lat, lng, hours, contact, amenities, prices);
                resetForm();
                setFormMessage("Station added.", UiTheme.GREEN);
            }
            frame.refreshAll();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            setFormMessage(exception.getMessage(), UiTheme.RED);
        }
    }

    private double coordinate(String text, double min, double max, String label) {
        double value;
        try {
            value = Double.parseDouble(text.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(label + " must be a number.");
        }
        if (value < min || value > max) {
            throw new IllegalArgumentException(label + " must be between " + (int) min
                    + " and " + (int) max + ".");
        }
        return value;
    }

    private void setFormMessage(String text, Color color) {
        formMessage.setForeground(color);
        formMessage.setText(text);
    }

    private void resetForm() {
        editingId = null;
        nameField.setText("");
        brandBox.setSelectedItem("Independent");
        addressField.setText("");
        latField.setText("13.7565");
        lngField.setText("121.0583");
        hoursField.setText("24 hours");
        contactField.setText("");
        amenitiesField.setText("");
        for (JTextField field : priceFields) {
            field.setText("");
        }
        formTitle.setText("Add a Batangas City station");
        saveButton.setText("Add station");
        cancelButton.setVisible(false);
        pricesPanel.setVisible(true);
        pricesPanel.revalidate();
        formMessage.setText("");
        revalidate();
    }

    private void refreshAudit() {
        String query = auditFilter.getText() == null ? "" : auditFilter.getText().trim().toLowerCase();
        ArrayList<AuditEntry> entries = new ArrayList<>();
        for (AuditEntry entry : manager.getAuditLog()) {
            String haystack = (entry.getAction() + " " + entry.getActor() + " "
                    + entry.getRole() + " " + entry.getDetails()).toLowerCase();
            if (query.isEmpty() || haystack.contains(query)) {
                entries.add(entry);
            }
        }
        auditModel.setRows(entries);
        if ("audit".equals(currentTab)) {
            auditTab.setText("Audit log (" + manager.getAuditLog().size() + ")");
        }
    }

    private static String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    private class AuditTableModel extends AbstractTableModel {
        private final String[] columns = {"TIME", "ACTION", "ACTOR", "DETAILS"};
        private final ArrayList<AuditEntry> rows = new ArrayList<>();

        void setRows(ArrayList<AuditEntry> entries) {
            rows.clear();
            rows.addAll(entries);
            fireTableDataChanged();
        }

        AuditEntry rowAt(int index) {
            return rows.get(index);
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            AuditEntry entry = rows.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return entry.getTimestamp();
                case 1:
                    return capitalize(entry.getActionLabel().replace('_', ' '));
                case 2:
                    return entry.getActor();
                default:
                    return entry.getDetails();
            }
        }
    }

    private class AuditCellRenderer extends DefaultTableCellRenderer {
        private final int column;

        AuditCellRenderer(int column) {
            this.column = column;
        }

        @Override
        public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                                                       boolean focus, int rowIndex, int columnIndex) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    source, value, selected, focus, rowIndex, columnIndex);
            AuditEntry entry = auditModel.rowAt(auditTable.convertRowIndexToModel(rowIndex));
            label.setBackground(UiTheme.CARD);
            label.setOpaque(true);
            label.setBorder(new EmptyBorder(0, 12, 0, 12));
            label.setToolTipText(entry.getDetails());
            if (column == 0) {
                label.setText(entry.getTimestamp());
                label.setForeground(UiTheme.MUTED);
                label.setFont(UiTheme.font(10, false));
            } else if (column == 1) {
                label.setText(capitalize(entry.getActionLabel().replace('_', ' ')));
                label.setForeground(UiTheme.PRIMARY);
                label.setFont(UiTheme.font(10, true));
            } else if (column == 2) {
                label.setText("<html>" + escape(entry.getActor())
                        + "<br><font color='#A0AEC0' size='2'>" + escape(entry.getRole())
                        + "</font></html>");
                label.setForeground(UiTheme.TEXT);
                label.setFont(UiTheme.font(10, false));
            } else {
                label.setText("<html><div style='width:430px'>" + escape(entry.getDetails())
                        + "</div></html>");
                label.setForeground(UiTheme.TEXT);
                label.setFont(UiTheme.font(10, false));
            }
            return label;
        }

        private String escape(String text) {
            return text == null ? "" : text.replace("&", "&amp;").replace("<", "&lt;")
                    .replace(">", "&gt;");
        }
    }
}
