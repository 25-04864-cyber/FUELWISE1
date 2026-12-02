package fuelwise;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** "Map" screen: resizable station sidebar plus an interactive dark tile map. */
public class MapScreen extends JPanel {
    private final FuelWiseFrame frame;
    private final FuelWiseManager manager;

    private final JTextField search = UiTheme.input("Search stations...");
    private final JLabel headerSubtitle = UiTheme.muted("");
    private final JPanel fuelChips = new JPanel(new GridLayout(0, 2, 4, 4));
    private final JPanel moreFilters = UiTheme.vstack();
    private final JPanel stationList = UiTheme.vstack();
    private final JLabel footerCount = UiTheme.muted("");
    private final JLabel footerAvg = UiTheme.label("", 11, UiTheme.PRIMARY, true);
    private final JComboBox<String> sortBox = UiTheme.combo(
            new String[]{"Price: Low to High", "Distance: Nearest", "Brand"});
    private final LinkedHashMap<String, UiTheme.PillButton> fuelButtons = new LinkedHashMap<>();
    private final LinkedHashMap<Integer, UiTheme.PillButton> radiusButtons = new LinkedHashMap<>();
    private final LinkedHashMap<String, UiTheme.PillButton> transportButtons = new LinkedHashMap<>();
    private final TileMapPanel mapPanel;

    private String activeFuel = null;
    private int searchRadius = 10;
    private String sortOption = "price_asc";
    private String transportMode = "car";
    private String query = "";
    private boolean filtersOpen;
    private boolean syncingFilters;

    public MapScreen(FuelWiseFrame frame, FuelWiseManager manager) {
        this.frame = frame;
        this.manager = manager;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);

        mapPanel = new TileMapPanel(frame::openStation);
        mapPanel.setMinimumSize(new Dimension(420, 0));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildSidebar(), mapPanel);
        split.setBorder(null);
        split.setDividerSize(7);
        split.setContinuousLayout(true);
        split.setResizeWeight(0);
        split.setBackground(UiTheme.PANEL);
        split.setDividerLocation(376);
        split.setToolTipText("Drag the divider to resize the station list");
        add(split, BorderLayout.CENTER);
        refresh();
    }

    public String getTransportMode() {
        return transportMode;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UiTheme.BG);
        sidebar.setPreferredSize(new Dimension(376, 0));
        sidebar.setMinimumSize(new Dimension(300, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UiTheme.PANEL));

        JPanel header = UiTheme.vstack();
        header.setBorder(new EmptyBorder(18, 16, 10, 16));
        header.add(UiTheme.heading("Fuel Stations"));
        UiTheme.gap(header, 3);
        header.add(headerSubtitle);
        sidebar.add(header, BorderLayout.NORTH);

        JPanel filters = UiTheme.vstack();
        filters.setBorder(new EmptyBorder(0, 14, 10, 14));
        filters.add(search);
        UiTheme.gap(filters, 10);
        fuelChips.setOpaque(false);
        filters.add(fuelChips);
        UiTheme.gap(filters, 8);

        JButton moreToggle = UiTheme.link("More Filters", "filter", UiTheme.MUTED);
        JPanel toggleRow = UiTheme.hstack(4);
        toggleRow.add(moreToggle);
        filters.add(toggleRow);
        UiTheme.gap(filters, 8);

        moreFilters.setVisible(false);
        moreFilters.setBorder(new EmptyBorder(10, 10, 8, 10));
        moreFilters.setOpaque(false);
        buildMoreFilters();
        filters.add(moreFilters);

        JPanel listWrapper = new JPanel(new BorderLayout());
        listWrapper.setBackground(UiTheme.BG);
        JScrollPane scrollPane = UiTheme.scroll(stationList);
        listWrapper.add(scrollPane, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UiTheme.CARD);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.PANEL),
                new EmptyBorder(9, 14, 9, 14)));
        footer.add(footerCount, BorderLayout.WEST);
        footer.add(footerAvg, BorderLayout.EAST);
        listWrapper.add(footer, BorderLayout.SOUTH);
        stationList.setBorder(new EmptyBorder(10, 12, 14, 12));

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.add(filters, BorderLayout.NORTH);
        content.add(listWrapper, BorderLayout.CENTER);
        sidebar.add(content, BorderLayout.CENTER);

        // Search listener
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) {
                query = search.getText();
                refresh();
            }

            public void removeUpdate(DocumentEvent event) {
                query = search.getText();
                refresh();
            }

            public void changedUpdate(DocumentEvent event) {
                query = search.getText();
                refresh();
            }
        });

        // Fuel chips: two columns so the original labels never get clipped.
        addFuelChip("All Fuels", null);
        for (String key : FuelTypes.ALL) {
            addFuelChip(FuelTypes.label(key), key);
        }
        if (FuelTypes.ALL.length % 2 == 0) {
            JPanel filler = new JPanel();
            filler.setOpaque(false);
            fuelChips.add(filler);
        }

        moreToggle.addActionListener(event -> {
            filtersOpen = !filtersOpen;
            moreFilters.setVisible(filtersOpen);
            moreToggle.setText(filtersOpen ? "Hide Filters" : "More Filters");
            moreToggle.setIcon(UiTheme.newIcon(filtersOpen ? "chevronUp" : "filter", 10,
                    UiTheme.MUTED));
            filters.revalidate();
            filters.repaint();
        });

        sortBox.addActionListener(event -> {
            if (syncingFilters) {
                return;
            }
            int index = sortBox.getSelectedIndex();
            sortOption = index == 1 ? "distance_asc" : index == 2 ? "brand" : "price_asc";
            refresh();
        });

        return sidebar;
    }

    private void buildMoreFilters() {
        JPanel radiusLabel = UiTheme.hstack(4);
        radiusLabel.add(new JLabel(UiTheme.newIcon("map", 10, UiTheme.MUTED)));
        radiusLabel.add(UiTheme.muted("Search Radius"));
        moreFilters.add(radiusLabel);
        UiTheme.gap(moreFilters, 6);

        JPanel radiusRow = new JPanel(new GridLayout(1, 5, 4, 0));
        radiusRow.setOpaque(false);
        int[] options = {1, 3, 5, 10, 999};
        String[] labels = {"1 km", "3 km", "5 km", "10 km", "All"};
        for (int i = 0; i < options.length; i++) {
            final int value = options[i];
            UiTheme.PillButton chip = new UiTheme.PillButton(labels[i], UiTheme.PANEL,
                    UiTheme.MUTED, 10, true, new java.awt.Insets(5, 4, 5, 4));
            chip.setActive(value == searchRadius);
            chip.addActionListener(event -> {
                searchRadius = value;
                for (UiTheme.PillButton button : radiusButtons.values()) {
                    button.setActive(false);
                }
                chip.setActive(true);
                refresh();
            });
            radiusButtons.put(value, chip);
            radiusRow.add(chip);
        }
        moreFilters.add(radiusRow);
        UiTheme.gap(moreFilters, 10);

        moreFilters.add(UiTheme.muted("Sort By"));
        UiTheme.gap(moreFilters, 4);
        moreFilters.add(sortBox);
        UiTheme.gap(moreFilters, 10);

        moreFilters.add(UiTheme.muted("Transport Mode"));
        UiTheme.gap(moreFilters, 4);
        JPanel transportRow = new JPanel(new GridLayout(1, 3, 4, 0));
        transportRow.setOpaque(false);
        String[] modes = {"motorcycle", "car", "walk"};
        for (String mode : modes) {
            UiTheme.PillButton chip = new UiTheme.PillButton(capitalize(mode), UiTheme.PANEL,
                    UiTheme.MUTED, 10, true, new java.awt.Insets(5, 4, 5, 4));
            chip.setActive(mode.equals(transportMode));
            chip.addActionListener(event -> {
                transportMode = mode;
                for (UiTheme.PillButton button : transportButtons.values()) {
                    button.setActive(false);
                }
                chip.setActive(true);
                refresh();
            });
            transportButtons.put(mode, chip);
            transportRow.add(chip);
        }
        moreFilters.add(transportRow);
    }

    private void addFuelChip(String label, String key) {
        UiTheme.PillButton chip = new UiTheme.PillButton(label, UiTheme.PANEL, UiTheme.MUTED,
                10, true, new java.awt.Insets(6, 8, 6, 8));
        chip.setActive(key == null);
        chip.setToolTipText(label);
        chip.addActionListener(event -> {
            activeFuel = key;
            for (UiTheme.PillButton button : fuelButtons.values()) {
                button.setActive(false);
            }
            chip.setActive(true);
            refresh();
        });
        fuelButtons.put(key == null ? "all" : key, chip);
        fuelChips.add(chip);
    }

    private static String capitalize(String text) {
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    private String sortKey() {
        return sortOption;
    }

    public ArrayList<GasStation> filteredStations() {
        ArrayList<GasStation> list = manager.filterStations(query, activeFuel, searchRadius,
                UiTheme.USER_LAT, UiTheme.USER_LNG);
        if ("distance_asc".equals(sortKey())) {
            manager.sortByDistance(list, UiTheme.USER_LAT, UiTheme.USER_LNG);
        } else if ("brand".equals(sortKey())) {
            manager.sortByBrand(list);
        } else if (activeFuel != null) {
            manager.sortByPrice(list, activeFuel);
        }
        return list;
    }

    public void refresh() {
        ArrayList<GasStation> visible = filteredStations();
        headerSubtitle.setText(visible.size() + " stations in " + FuelWiseManager.CITY_NAME);
        footerCount.setText("Showing " + visible.size() + " stations");
        if (activeFuel != null && !visible.isEmpty()) {
            footerAvg.setText("Avg " + UiTheme.peso(manager.getAveragePrice(activeFuel)));
        } else {
            footerAvg.setText("");
        }

        stationList.removeAll();
        if (visible.isEmpty()) {
            JPanel empty = UiTheme.vstack();
            empty.setBorder(new EmptyBorder(36, 0, 0, 0));
            JLabel title = UiTheme.muted("No stations found");
            title.setAlignmentX(CENTER_ALIGNMENT);
            JLabel hint = UiTheme.muted("Try adjusting your filters");
            hint.setAlignmentX(CENTER_ALIGNMENT);
            empty.add(title);
            UiTheme.gap(empty, 4);
            empty.add(hint);
            stationList.add(empty);
        } else {
            for (int i = 0; i < visible.size(); i++) {
                stationList.add(UiTheme.fullWidth(buildStationCard(visible.get(i))));
                if (i < visible.size() - 1) {
                    UiTheme.gap(stationList, 10);
                }
            }
        }
        stationList.revalidate();
        stationList.repaint();

        mapPanel.setData(visible, activeFuel, searchRadius);
    }

    private boolean hasAlert(GasStation station) {
        for (FuelWiseManager.AlertHit hit : manager.getTriggeredAlerts()) {
            if (hit.getStation().getId().equals(station.getId())) {
                return true;
            }
        }
        return false;
    }

    private JPanel buildStationCard(GasStation station) {
        boolean alert = hasAlert(station);
        double cheapest = activeFuel == null ? 0 : manager.getCheapestPrice(activeFuel);
        boolean isCheapest = activeFuel != null && station.hasFuel(activeFuel)
                && Math.abs(station.priceOf(activeFuel) - cheapest) < 0.001;
        boolean aboveAverage = activeFuel != null && station.hasFuel(activeFuel)
                && station.priceOf(activeFuel) > manager.getAveragePrice(activeFuel);

        Color border = alert ? UiTheme.alpha(UiTheme.YELLOW, 150)
                : isCheapest ? UiTheme.alpha(UiTheme.GREEN, 120)
                : aboveAverage ? UiTheme.alpha(UiTheme.RED, 90)
                : UiTheme.PANEL;

        UiTheme.HoverCard card = new UiTheme.HoverCard(
                UiTheme.CARD, new Color(0x1B2B49), border, UiTheme.PANEL_HOVER, 14);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(14, 14, 13, 14));

        // Header
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        // BorderLayout keeps the name block beside the badge; a FlowLayout row
        // wrapped it under the badge and clipped it when the widths did not fit.
        JPanel identity = new JPanel(new BorderLayout(10, 0));
        identity.setOpaque(false);
        identity.add(UiTheme.brandBadge(station, 40), BorderLayout.WEST);
        JPanel names = UiTheme.vstack();
        names.add(Box.createVerticalGlue());
        JLabel stationName = UiTheme.label(station.getName(), 12, UiTheme.TEXT, true);
        stationName.setAlignmentX(Component.LEFT_ALIGNMENT);
        names.add(stationName);
        JPanel addressRow = new JPanel(new BorderLayout(4, 0));
        addressRow.setOpaque(false);
        addressRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        addressRow.add(new JLabel(UiTheme.newIcon("map", 10, UiTheme.MUTED)), BorderLayout.WEST);
        JLabel address = UiTheme.label(station.getAddress(), 10, UiTheme.MUTED, false);
        address.setBorder(null); // the card already ends at the status badge; keep the full width
        addressRow.add(address, BorderLayout.CENTER);
        names.add(addressRow);
        names.add(Box.createVerticalGlue());
        identity.add(names, BorderLayout.CENTER);
        top.add(identity, BorderLayout.CENTER);

        JPanel status = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        status.setOpaque(false);
        boolean open = isOpen(station.getOperatingHours());
        status.add(UiTheme.badge(open ? "Open" : "Closed",
                open ? UiTheme.GREEN : UiTheme.RED,
                UiTheme.alpha(open ? UiTheme.GREEN : UiTheme.RED, 28)));
        if (alert) {
            JLabel alertLine = UiTheme.label("Alert hit", 10, UiTheme.YELLOW, true);
            alertLine.setIcon(UiTheme.newIcon("bell", 9, UiTheme.YELLOW));
            status.add(alertLine);
        }
        top.add(status, BorderLayout.EAST);
        card.add(top);
        UiTheme.gap(card, 9);

        // Verification + report link
        JPanel verification = new JPanel(new BorderLayout(6, 0));
        verification.setOpaque(false);
        verification.add(StationMeta.badge(manager, station), BorderLayout.WEST);
        JButton report = UiTheme.link("Report price", "flag", UiTheme.PRIMARY);
        report.addActionListener(event -> frame.openPriceReport(station));
        verification.add(report, BorderLayout.EAST);
        card.add(verification);
        UiTheme.gap(card, 9);

        // Main price
        Fuel display = activeFuel != null ? station.findFuel(activeFuel) : firstFuel(station);
        if (display != null) {
            UiTheme.RoundedPanel priceRow = new UiTheme.RoundedPanel(
                    isCheapest ? UiTheme.alpha(UiTheme.GREEN, 26)
                            : aboveAverage ? UiTheme.alpha(UiTheme.RED, 18)
                            : UiTheme.alpha(UiTheme.PANEL, 130),
                    isCheapest ? UiTheme.alpha(UiTheme.GREEN, 60)
                            : aboveAverage ? UiTheme.alpha(UiTheme.RED, 60) : null, 10);
            priceRow.setLayout(new BorderLayout(6, 0));
            priceRow.setBorder(new EmptyBorder(9, 10, 9, 10));

            JPanel fuelName = UiTheme.hstack(6);
            fuelName.add(new JLabel(UiTheme.newIcon("fuel", 13,
                    isCheapest ? UiTheme.GREEN : UiTheme.MUTED)));
            fuelName.add(UiTheme.label(FuelTypes.label(display.getTypeKey()), 11,
                    UiTheme.MUTED, false));
            priceRow.add(fuelName, BorderLayout.WEST);

            JPanel priceSide = UiTheme.hstack(6);
            priceSide.add(UiTheme.label(UiTheme.peso(display.getPricePerLiter()), 18,
                    isCheapest ? UiTheme.GREEN : aboveAverage ? UiTheme.RED : UiTheme.TEXT, true));
            if (isCheapest) {
                priceSide.add(UiTheme.badge("Cheapest", UiTheme.GREEN,
                        UiTheme.alpha(UiTheme.GREEN, 34)));
            }
            priceRow.add(priceSide, BorderLayout.EAST);
            card.add(priceRow);
            UiTheme.gap(card, 8);
        }

        // Other fuels
        ArrayList<Fuel> others = new ArrayList<>();
        for (Fuel fuel : station.getFuels()) {
            if (display == null || !fuel.getTypeKey().equals(display.getTypeKey())) {
                others.add(fuel);
            }
        }
        if (!others.isEmpty()) {
            JPanel chips = new JPanel(new GridLayout(0, 2, 5, 3));
            chips.setOpaque(false);
            for (Fuel fuel : others) {
                chips.add(UiTheme.badge(FuelTypes.label(fuel.getTypeKey()) + ": "
                        + UiTheme.peso(fuel.getPricePerLiter()), UiTheme.MUTED,
                        UiTheme.alpha(UiTheme.PANEL, 120)));
            }
            card.add(chips);
        }

        // Footer
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.PANEL),
                new EmptyBorder(7, 0, 0, 0)));
        JPanel facts = UiTheme.hstack(9);
        double distance = station.distanceTo(UiTheme.USER_LAT, UiTheme.USER_LNG);
        facts.add(fact("map", FuelMath.formatDistance(distance)));
        facts.add(fact("navigation", FuelMath.travelLabel(distance, transportMode)));
        facts.add(fact("clock", station.getOperatingHours()));
        footer.add(facts, BorderLayout.WEST);
        card.add(footer);

        UiTheme.onClick(card, () -> frame.openStation(station));
        report.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return card;
    }

    private JPanel fact(String icon, String text) {
        JPanel panel = UiTheme.hstack(3);
        panel.add(new JLabel(UiTheme.newIcon(icon, 9, UiTheme.MUTED)));
        panel.add(UiTheme.label(text, 9, UiTheme.MUTED, false));
        return panel;
    }

    private static Fuel firstFuel(GasStation station) {
        return station.getFuels().isEmpty() ? null : station.getFuels().get(0);
    }

    private static boolean isOpen(String hours) {
        if (hours == null || "24 hours".equalsIgnoreCase(hours.trim())) {
            return true;
        }
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("(\\d+):(\\d+)\\s*(AM|PM)\\s*-\\s*(\\d+):(\\d+)\\s*(AM|PM)",
                        java.util.regex.Pattern.CASE_INSENSITIVE)
                .matcher(hours);
        if (!matcher.find()) {
            return true;
        }
        try {
            int startHour = Integer.parseInt(matcher.group(1));
            int startMinute = Integer.parseInt(matcher.group(2));
            boolean startPm = "PM".equalsIgnoreCase(matcher.group(3));
            int endHour = Integer.parseInt(matcher.group(4));
            int endMinute = Integer.parseInt(matcher.group(5));
            boolean endPm = "PM".equalsIgnoreCase(matcher.group(6));
            if (startPm && startHour != 12) {
                startHour += 12;
            }
            if (!startPm && startHour == 12) {
                startHour = 0;
            }
            if (endPm && endHour != 12) {
                endHour += 12;
            }
            if (!endPm && endHour == 12) {
                endHour = 0;
            }
            java.time.LocalTime now = java.time.LocalTime.now();
            int current = now.getHour() * 60 + now.getMinute();
            int start = startHour * 60 + startMinute;
            int end = endHour * 60 + endMinute;
            if (end < start) {
                return current >= start || current <= end;
            }
            return current >= start && current <= end;
        } catch (RuntimeException exception) {
            return true;
        }
    }
}
