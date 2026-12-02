package fuelwise;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/** "Prices" screen: comparison table plus the smart refuel estimator panel. */
public class PricesScreen extends JPanel {
    private final FuelWiseFrame frame;
    private final FuelWiseManager manager;

    private final CardLayout bodyLayout = new CardLayout();
    private final JPanel body = new JPanel(bodyLayout);
    private final JPanel chipRow = UiTheme.hstack(5);
    private final JLabel footerCount = UiTheme.muted("");
    private final JLabel footerDeals = UiTheme.label("", 11, UiTheme.GREEN, true);
    private final PriceTableModel model = new PriceTableModel();
    private final JTable table = new JTable(model);
    private final CardLayout tableLayout = new CardLayout();
    private final JPanel tableCardBody = new JPanel(tableLayout);
    private final UiTheme.PillButton listToggle;
    private final UiTheme.PillButton estimatorToggle;
    private final SmartEstimatorPanel estimator;
    private final ArrayList<PriceRow> rows = new ArrayList<>();
    private final java.util.LinkedHashMap<String, UiTheme.PillButton> filterButtons
            = new java.util.LinkedHashMap<>();

    private String fuelFilter = "all";
    private String sortBy = "price";
    private boolean ascending = true;

    public PricesScreen(FuelWiseFrame frame, FuelWiseManager manager) {
        this.frame = frame;
        this.manager = manager;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);

        listToggle = new UiTheme.PillButton("Prices", UiTheme.PANEL, UiTheme.MUTED, 11, true,
                new java.awt.Insets(6, 10, 6, 10));
        listToggle.setIcon(UiTheme.newIcon("list", 12, UiTheme.MUTED));
        listToggle.setIconTextGap(5);
        listToggle.setActive(true);

        estimatorToggle = new UiTheme.PillButton("Smart Estimator", UiTheme.PANEL, UiTheme.MUTED, 11, true,
                new java.awt.Insets(6, 10, 6, 10));
        estimatorToggle.setIcon(UiTheme.newIcon("calculator", 12, UiTheme.MUTED));
        estimatorToggle.setIconTextGap(5);

        UiTheme.RoundedPanel toggleWrap = new UiTheme.RoundedPanel(UiTheme.alpha(UiTheme.PANEL, 140), null, 20);
        toggleWrap.setLayout(new FlowLayout(FlowLayout.LEFT, 3, 3));
        toggleWrap.add(listToggle);
        toggleWrap.add(estimatorToggle);

        add(UiTheme.screenHeaderCentered("Price Comparison",
                "Compare fuel prices across " + manager.getStations().size() + " stations", toggleWrap),
                BorderLayout.NORTH);

        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBackground(UiTheme.BG);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 12));
        filters.setBackground(UiTheme.BG);
        filters.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.PANEL),
                new EmptyBorder(2, 14, 2, 14)));
        filters.add(new JLabel(UiTheme.newIcon("filter", 14, UiTheme.MUTED)));
        filters.add(chipRow);
        listPanel.add(filters, BorderLayout.NORTH);

        tableCardBody.setOpaque(false);
        tableCardBody.add(buildTableCard(), "table");
        JPanel emptyPanel = new JPanel(new BorderLayout());
        emptyPanel.setOpaque(false);
        JLabel empty = UiTheme.label("No prices found for the selected filter", 12, UiTheme.MUTED, false);
        empty.setHorizontalAlignment(JLabel.CENTER);
        emptyPanel.add(empty, BorderLayout.CENTER);
        tableCardBody.add(emptyPanel, "empty");

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBackground(UiTheme.BG);
        tableWrapper.setBorder(new EmptyBorder(12, 16, 12, 16));
        tableWrapper.add(tableCardBody, BorderLayout.CENTER);
        listPanel.add(tableWrapper, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UiTheme.CARD);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.PANEL),
                new EmptyBorder(9, 18, 9, 18)));
        footer.add(footerCount, BorderLayout.WEST);
        JPanel deals = UiTheme.hstack(4);
        deals.add(new JLabel(UiTheme.newIcon("arrowUpRight", 12, UiTheme.GREEN)));
        deals.add(footerDeals);
        footer.add(deals, BorderLayout.EAST);
        listPanel.add(footer, BorderLayout.SOUTH);

        estimator = new SmartEstimatorPanel(frame, manager);
        body.add(listPanel, "list");
        body.add(estimator, "estimator");
        add(body, BorderLayout.CENTER);

        buildFilterChips();
        styleTable();

        listToggle.addActionListener(event -> showPanel("list"));
        estimatorToggle.addActionListener(event -> showPanel("estimator"));
        refresh();
    }

    private void showPanel(String panel) {
        bodyLayout.show(body, panel);
        listToggle.setActive("list".equals(panel));
        estimatorToggle.setActive("estimator".equals(panel));
        listToggle.setIcon(UiTheme.newIcon("list", 12,
                "list".equals(panel) ? UiTheme.TEXT : UiTheme.MUTED));
        estimatorToggle.setIcon(UiTheme.newIcon("calculator", 12,
                "estimator".equals(panel) ? UiTheme.TEXT : UiTheme.MUTED));
        if ("estimator".equals(panel)) {
            estimator.refresh();
        }
    }

    private void buildFilterChips() {
        addChip("All Fuel Types", "all");
        for (String key : FuelTypes.ALL) {
            addChip(FuelTypes.label(key), key);
        }
    }

    private void addChip(String label, String key) {
        UiTheme.PillButton chip = new UiTheme.PillButton(label, UiTheme.PANEL, UiTheme.MUTED, 11, true,
                new java.awt.Insets(5, 9, 5, 9));
        chip.setActive(key.equals(fuelFilter));
        chip.addActionListener(event -> {
            fuelFilter = key;
            for (UiTheme.PillButton button : filterButtons.values()) {
                button.setActive(false);
            }
            chip.setActive(true);
            refresh();
        });
        filterButtons.put(key, chip);
        chipRow.add(chip);
    }

    private JPanel buildTableCard() {
        UiTheme.RoundedPanel card = new UiTheme.RoundedPanel(UiTheme.CARD, UiTheme.PANEL, 12);
        card.setLayout(new BorderLayout());
        card.add(table.getTableHeader(), BorderLayout.NORTH);
        card.add(UiTheme.scroll(table), BorderLayout.CENTER);
        return card;
    }

    private void styleTable() {
        table.setBackground(UiTheme.CARD);
        table.setForeground(UiTheme.TEXT);
        table.setFont(UiTheme.font(12, false));
        table.setRowHeight(58);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(UiTheme.PANEL);
        table.setSelectionForeground(UiTheme.TEXT);
        table.setFocusable(false);
        table.setAutoCreateRowSorter(false);

        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setBackground(UiTheme.CARD);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.PANEL));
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
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
        table.getColumnModel().getColumn(0).setPreferredWidth(520);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(130);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(new PriceCellRenderer(i));
        }

        table.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                int column = table.getTableHeader().columnAtPoint(event.getPoint());
                if (column == 0) {
                    setSort("brand");
                } else if (column == 1) {
                    setSort("price");
                } else if (column == 2) {
                    setSort("distance");
                }
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                int viewRow = table.rowAtPoint(event.getPoint());
                if (viewRow < 0) {
                    return;
                }
                PriceRow row = model.rowAt(table.convertRowIndexToModel(viewRow));
                if (SwingUtilities.isRightMouseButton(event)) {
                    table.setRowSelectionInterval(viewRow, viewRow);
                    buildPopup(row).show(table, event.getX(), event.getY());
                } else if (SwingUtilities.isLeftMouseButton(event)) {
                    frame.openStation(row.station);
                }
            }
        });
    }

    private JPopupMenu buildPopup(PriceRow row) {
        JPopupMenu popup = new JPopupMenu();
        popup.setBackground(UiTheme.CARD);
        popup.setBorder(BorderFactory.createLineBorder(UiTheme.PANEL));
        JMenuItem details = new JMenuItem("Station details");
        details.setBackground(UiTheme.CARD);
        details.setForeground(UiTheme.TEXT);
        details.setFont(UiTheme.font(12, false));
        details.addActionListener(event -> frame.openStation(row.station));
        JMenuItem report = new JMenuItem("Report / Update price");
        report.setBackground(UiTheme.CARD);
        report.setForeground(UiTheme.PRIMARY);
        report.setFont(UiTheme.font(12, false));
        report.addActionListener(event -> frame.openPriceReport(row.station));
        popup.add(details);
        popup.add(report);
        return popup;
    }

    private void setSort(String key) {
        if (key.equals(sortBy)) {
            ascending = !ascending;
        } else {
            sortBy = key;
            ascending = true;
        }
        refresh();
    }

    private ArrayList<PriceRow> buildRows() {
        ArrayList<GasStation> stations = manager.getStations();
        ArrayList<PriceRow> result = new ArrayList<>();
        for (GasStation station : stations) {
            for (Fuel fuel : station.getFuels()) {
                if (!"all".equals(fuelFilter) && !fuel.getTypeKey().equals(fuelFilter)) {
                    continue;
                }
                double sum = 0;
                int count = 0;
                double min = Double.MAX_VALUE;
                for (GasStation other : stations) {
                    Fuel match = other.findFuel(fuel.getTypeKey());
                    if (match == null) {
                        continue;
                    }
                    sum += match.getPricePerLiter();
                    count++;
                    min = Math.min(min, match.getPricePerLiter());
                }
                double average = count == 0 ? 0 : sum / count;
                PriceRow row = new PriceRow();
                row.station = station;
                row.fuel = fuel;
                row.distance = station.distanceTo(UiTheme.USER_LAT, UiTheme.USER_LNG);
                row.isCheapest = Math.abs(fuel.getPricePerLiter() - min) < 0.001;
                row.isAboveAverage = fuel.getPricePerLiter() > average;
                row.alertHit = manager.isAlertHit(station.getId(), fuel.getTypeKey());
                row.trend = stableChange(station.getId() + "-" + fuel.getTypeKey());
                result.add(row);
            }
        }

        Comparator<PriceRow> comparator;
        if ("distance".equals(sortBy)) {
            comparator = Comparator.comparingDouble(row -> row.distance);
        } else if ("brand".equals(sortBy)) {
            comparator = Comparator.comparing((PriceRow row) -> row.station.getBrand(),
                            String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(row -> row.station.getName(), String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(row -> row.fuel.getTypeKey());
        } else {
            comparator = Comparator.comparingDouble((PriceRow row) -> row.fuel.getPricePerLiter())
                    .thenComparing(row -> row.station.getName());
        }
        if (!ascending) {
            comparator = comparator.reversed();
        }
        result.sort(comparator);
        return result;
    }

    private static double stableChange(String key) {
        long hash = 0;
        for (int i = 0; i < key.length(); i++) {
            hash = (hash * 31 + key.charAt(i)) % 2001;
        }
        return Math.round(((hash - 1000) / 1000.0) * 100.0) / 100.0;
    }

    public void refresh() {
        rows.clear();
        rows.addAll(buildRows());
        model.fireTableDataChanged();

        int bestDeals = 0;
        for (PriceRow row : rows) {
            if (row.isCheapest) {
                bestDeals++;
            }
        }
        footerCount.setText(rows.size() + " price" + (rows.size() == 1 ? "" : "s") + " listed");
        footerDeals.setText(bestDeals + " best deal" + (bestDeals == 1 ? "" : "s"));
        tableLayout.show(tableCardBody, rows.isEmpty() ? "empty" : "table");

        String stationHeader = "STATION" + ("brand".equals(sortBy) ? (ascending ? "  ↑" : "  ↓") : "");
        String priceHeader = "PRICE" + ("price".equals(sortBy) ? (ascending ? "  ↑" : "  ↓") : "");
        String distanceHeader = "DISTANCE" + ("distance".equals(sortBy) ? (ascending ? "  ↑" : "  ↓") : "");
        table.getColumnModel().getColumn(0).setHeaderValue(stationHeader);
        table.getColumnModel().getColumn(1).setHeaderValue(priceHeader);
        table.getColumnModel().getColumn(2).setHeaderValue(distanceHeader);
        table.getColumnModel().getColumn(3).setHeaderValue("TREND");
        table.getTableHeader().repaint();

        estimator.refresh();
    }

    private static Color blend(Color from, Color to, double amount) {
        return new Color(
                (int) Math.round(from.getRed() + (to.getRed() - from.getRed()) * amount),
                (int) Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * amount),
                (int) Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * amount));
    }

    /** One row of the comparison table. */
    private static class PriceRow {
        GasStation station;
        Fuel fuel;
        double distance;
        boolean isCheapest;
        boolean isAboveAverage;
        boolean alertHit;
        double trend;
    }

    private class PriceTableModel extends AbstractTableModel {
        private final String[] columns = {"STATION", "PRICE", "DISTANCE", "TREND"};

        PriceRow rowAt(int index) {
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
            PriceRow row = rows.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return row.station.getName();
                case 1:
                    return UiTheme.peso(row.fuel.getPricePerLiter());
                case 2:
                    return FuelMath.formatDistance(row.distance);
                default:
                    return row.trend;
            }
        }
    }

    private class PriceCellRenderer extends DefaultTableCellRenderer {
        private final int column;

        PriceCellRenderer(int column) {
            this.column = column;
        }

        @Override
        public Component getTableCellRendererComponent(JTable source, Object value, boolean selected,
                                                       boolean focus, int rowIndex, int columnIndex) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    source, value, selected, focus, rowIndex, columnIndex);
            PriceRow row = model.rowAt(table.convertRowIndexToModel(rowIndex));
            Color background = row.alertHit ? blend(UiTheme.CARD, UiTheme.YELLOW, 0.12)
                    : row.isCheapest ? blend(UiTheme.CARD, UiTheme.GREEN, 0.07)
                    : UiTheme.CARD;
            label.setBackground(background);
            label.setOpaque(true);
            label.setBorder(new EmptyBorder(0, 12, 0, 12));
            label.setIcon(null);
            label.setFont(UiTheme.font(12, false));
            label.setForeground(UiTheme.TEXT);

            if (column == 0) {
                String tags = FuelTypes.label(row.fuel.getTypeKey());
                if (row.isCheapest) {
                    tags += "  ·  Best Price";
                }
                if (row.alertHit) {
                    tags += "  ·  Alert hit";
                }
                label.setText("<html><b>" + escape(row.station.getName())
                        + "</b><br><font color='#A0AEC0' size='2'>" + escape(tags) + "</font></html>");
                label.setForeground(UiTheme.TEXT);
            } else if (column == 1) {
                label.setText(UiTheme.peso(row.fuel.getPricePerLiter()));
                label.setFont(UiTheme.font(13, true));
                label.setForeground(row.isCheapest ? UiTheme.GREEN
                        : row.isAboveAverage ? UiTheme.RED : UiTheme.TEXT);
            } else if (column == 2) {
                label.setText(FuelMath.formatDistance(row.distance));
                label.setForeground(UiTheme.MUTED);
            } else {
                label.setFont(UiTheme.font(11, false));
                if (Math.abs(row.trend) < 0.05) {
                    label.setText("-");
                    label.setForeground(UiTheme.MUTED);
                } else {
                    boolean down = row.trend < 0;
                    label.setIcon(UiTheme.newIcon(down ? "trendDown" : "trendUp", 12,
                            down ? UiTheme.GREEN : UiTheme.RED));
                    label.setIconTextGap(4);
                    label.setText(UiTheme.decimal(Math.abs(row.trend), 1) + "%");
                    label.setForeground(down ? UiTheme.GREEN : UiTheme.RED);
                }
            }
            return label;
        }

        private String escape(String text) {
            return text == null ? "" : text.replace("&", "&amp;").replace("<", "&lt;")
                    .replace(">", "&gt;");
        }
    }
}
