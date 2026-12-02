package fuelwise;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.TreeMap;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** "Dashboard" screen: summary cards, carbon footprint and charts. */
public class DashboardScreen extends JPanel {
    private final FuelWiseFrame frame;
    private final FuelWiseManager manager;
    private final JPanel body = UiTheme.vstack();

    public DashboardScreen(FuelWiseFrame frame, FuelWiseManager manager) {
        this.frame = frame;
        this.manager = manager;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);

        add(UiTheme.screenHeader("Trip Dashboard",
                "Monitor your fuel consumption, savings and carbon footprint", null), BorderLayout.NORTH);
        body.setBorder(new EmptyBorder(14, 20, 24, 20));
        add(UiTheme.scroll(body), BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        UiTheme.clear(body);
        boolean hasData = !manager.getTrips().isEmpty();

        JPanel summary = new JPanel(new GridLayout(1, 4, 12, 0));
        summary.setOpaque(false);
        summary.add(statCard("route", UiTheme.PRIMARY, UiTheme.alpha(UiTheme.PRIMARY, 32),
                "Distance", hasData ? UiTheme.decimal(manager.getTotalDistance(), 1) : "0",
                "kilometers"));
        summary.add(statCard("droplet", UiTheme.BLUE, UiTheme.PANEL,
                "Fuel Used", hasData ? UiTheme.decimal(manager.getTotalLiters(), 2) : "0",
                "liters"));
        summary.add(statCard("dollar", UiTheme.GREEN, UiTheme.alpha(UiTheme.GREEN, 30),
                "Total Spent", UiTheme.peso(manager.getTotalSpending()), "all time"));
        summary.add(statCard("gauge", UiTheme.YELLOW, UiTheme.alpha(UiTheme.YELLOW, 30),
                "Avg Efficiency", hasData ? UiTheme.decimal(manager.getAverageEfficiency(), 2) : "0",
                "km per liter"));
        body.add(UiTheme.fullWidth(summary));
        UiTheme.gap(body, 12);

        ImageRow:
        {
            JPanel emissions = new JPanel(new GridLayout(1, 2, 12, 0));
            emissions.setOpaque(false);
            emissions.add(statCard("leaf", UiTheme.GREEN, UiTheme.alpha(UiTheme.GREEN, 30),
                    "Total CO2", UiTheme.decimal(manager.getTotalCo2Kg(), 2), "kg of CO2 emitted"));
            int trees = manager.getTreesRoundedUp();
            emissions.add(statCard("tree", UiTheme.GREEN, UiTheme.alpha(UiTheme.GREEN, 30),
                    "Trees Needed", UiTheme.decimal(manager.getTreesNeeded(), 2),
                    hasData ? "about " + trees + " tree" + (trees == 1 ? "" : "s") + " for one year"
                            : "trees to offset for one year"));
            body.add(UiTheme.fullWidth(emissions));
        }
        UiTheme.gap(body, 12);

        if (!hasData) {
            UiTheme.RoundedPanel empty = UiTheme.card();
            empty.setBorder(new EmptyBorder(34, 20, 34, 20));
            JLabel icon = new JLabel(UiTheme.newIcon("calendar", 32, UiTheme.PANEL));
            icon.setAlignmentX(CENTER_ALIGNMENT);
            empty.add(icon);
            UiTheme.gap(empty, 8);
            JLabel title = UiTheme.label("No trip data yet", 12, UiTheme.MUTED, false);
            title.setAlignmentX(CENTER_ALIGNMENT);
            empty.add(title);
            UiTheme.gap(empty, 3);
            JLabel hint = UiTheme.label("Log your trips to see analytics and charts",
                    11, UiTheme.MUTED, false);
            hint.setAlignmentX(CENTER_ALIGNMENT);
            empty.add(hint);
            body.add(UiTheme.fullWidth(empty));
            body.revalidate();
            body.repaint();
            return;
        }

        TripLog best = manager.getBestTrip();
        JPanel insights = new JPanel(new GridLayout(1, 4, 12, 0));
        insights.setOpaque(false);
        insights.add(insightCard("map", UiTheme.PRIMARY, "Most Visited",
                manager.getMostVisitedStation(), UiTheme.TEXT));
        insights.add(insightCard("fuel", UiTheme.BLUE, "Preferred Fuel",
                manager.getMostUsedFuelLabel(), UiTheme.TEXT));
        insights.add(insightCard("award", UiTheme.YELLOW, "Best Trip",
                best == null ? "N/A" : UiTheme.decimal(best.getFuelEfficiency(), 2) + " km/L",
                UiTheme.TEXT));
        insights.add(insightCard("piggy", UiTheme.GREEN, "Est. Savings",
                UiTheme.peso(manager.getEstimatedSavings()), UiTheme.GREEN));
        body.add(UiTheme.fullWidth(insights));
        UiTheme.gap(body, 12);

        ArrayList<TripLog> trips = new ArrayList<>(manager.getTrips());
        trips.sort((a, b) -> a.getDate().compareTo(b.getDate()));

        // Efficiency trend (last 10 trips)
        ArrayList<String> efficiencyLabels = new ArrayList<>();
        ArrayList<Double> efficiencyValues = new ArrayList<>();
        int from = Math.max(0, trips.size() - 10);
        for (int i = from; i < trips.size(); i++) {
            efficiencyLabels.add("Trip " + (i - from + 1));
            efficiencyValues.add(trips.get(i).getFuelEfficiency());
        }
        if (efficiencyValues.size() > 1) {
            body.add(UiTheme.fullWidth(chartCard("trendUp", UiTheme.PRIMARY,
                    "Fuel Efficiency Trend",
                    new ChartPanel(ChartPanel.LINE, efficiencyLabels, efficiencyValues,
                            UiTheme.PRIMARY, "km/L"))));
            UiTheme.gap(body, 12);
        }

        // Monthly spending
        TreeMap<String, Double> monthly = new TreeMap<>();
        for (TripLog trip : trips) {
            String key = trip.getDate().length() >= 7 ? trip.getDate().substring(0, 7)
                    : trip.getDate();
            monthly.merge(key, trip.getTotalCost(), Double::sum);
        }
        ArrayList<String> monthLabels = new ArrayList<>();
        ArrayList<Double> monthValues = new ArrayList<>();
        DateTimeFormatter monthFormat = DateTimeFormatter.ofPattern("MMM yyyy", Locale.US);
        for (String key : monthly.keySet()) {
            String label = key;
            try {
                label = YearMonth.parse(key).format(monthFormat);
            } catch (RuntimeException ignored) {
                // Keep the raw date label.
            }
            monthLabels.add(label);
            monthValues.add(FuelMath.round2(monthly.get(key)));
        }
        if (!monthValues.isEmpty()) {
            body.add(UiTheme.fullWidth(chartCard("dollar", UiTheme.GREEN, "Monthly Spending",
                    new ChartPanel(ChartPanel.BAR, monthLabels, monthValues, UiTheme.PANEL, "P"))));
            UiTheme.gap(body, 12);
        }

        // Fuel distribution
        LinkedHashMap<String, Double> distribution = manager.getFuelDistribution();
        if (!distribution.isEmpty()) {
            ArrayList<String> fuelLabels = new ArrayList<>(distribution.keySet());
            ArrayList<Double> fuelValues = new ArrayList<>(distribution.values());
            ChartPanel pie = new ChartPanel(ChartPanel.PIE, fuelLabels, fuelValues,
                    UiTheme.PRIMARY, "L");
            pie.setPreferredSize(new Dimension(170, 160));
            pie.setMaximumSize(new Dimension(170, 160));

            JPanel legend = UiTheme.vstack();
            for (int i = 0; i < fuelLabels.size(); i++) {
                JPanel row = UiTheme.hstack(8);
                UiTheme.RoundedPanel dot = new UiTheme.RoundedPanel(
                        UiTheme.CHART_COLORS[i % UiTheme.CHART_COLORS.length], null, 5);
                dot.setPreferredSize(new Dimension(11, 11));
                dot.setMaximumSize(new Dimension(11, 11));
                row.add(dot);
                JLabel name = UiTheme.label(fuelLabels.get(i), 11, UiTheme.MUTED, false);
                name.setPreferredSize(new Dimension(180, 16));
                row.add(name);
                row.add(UiTheme.label(UiTheme.decimal(fuelValues.get(i), 2) + "L",
                        11, UiTheme.TEXT, true));
                legend.add(row);
                UiTheme.gap(legend, 8);
            }

            JPanel content = new JPanel(new BorderLayout(16, 0));
            content.setOpaque(false);
            content.add(pie, BorderLayout.WEST);
            content.add(legend, BorderLayout.CENTER);
            body.add(UiTheme.fullWidth(chartCard("fuel", UiTheme.BLUE,
                    "Fuel Type Distribution", content)));
            UiTheme.gap(body, 12);
        }

        // Top stations visited
        LinkedHashMap<String, Integer> visits = manager.getStationVisits(5);
        if (!visits.isEmpty()) {
            ArrayList<String> visitLabels = new ArrayList<>(visits.keySet());
            ArrayList<Double> visitValues = new ArrayList<>();
            for (Integer count : visits.values()) {
                visitValues.add((double) count);
            }
            ChartPanel bars = new ChartPanel(ChartPanel.BAR_H, visitLabels, visitValues,
                    new Color(0xFBCE07), null);
            bars.setPreferredSize(new Dimension(400, 160));
            bars.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
            body.add(UiTheme.fullWidth(chartCard("map", UiTheme.YELLOW,
                    "Top Stations Visited", bars)));
        }

        body.revalidate();
        body.repaint();
    }

    private JPanel statCard(String icon, Color iconColor, Color iconBackground,
                            String label, String value, String sub) {
        UiTheme.RoundedPanel card = UiTheme.card();
        JPanel top = UiTheme.hstack(7);
        top.add(UiTheme.iconSquare(icon, iconColor, iconBackground, 30));
        top.add(UiTheme.label(label.toUpperCase(), 9, UiTheme.MUTED, false));
        card.add(top);
        UiTheme.gap(card, 4);
        card.add(UiTheme.label(value, 21, UiTheme.TEXT, true));
        card.add(UiTheme.label(sub, 9, UiTheme.MUTED, false));
        return card;
    }

    private JPanel insightCard(String icon, Color color, String label, String value,
                               Color valueColor) {
        UiTheme.RoundedPanel card = UiTheme.card();
        JPanel top = UiTheme.hstack(5);
        top.add(new JLabel(UiTheme.newIcon(icon, 10, color)));
        top.add(UiTheme.label(label, 9, UiTheme.MUTED, false));
        card.add(top);
        UiTheme.gap(card, 3);
        card.add(UiTheme.wrap(value, 170, 11, valueColor, true));
        return card;
    }

    private JPanel chartCard(String icon, Color iconColor, String title, JComponent chart) {
        UiTheme.RoundedPanel card = UiTheme.card();
        JPanel header = UiTheme.hstack(6);
        header.add(new JLabel(UiTheme.newIcon(icon, 13, iconColor)));
        header.add(UiTheme.subheading(title));
        card.add(header);
        UiTheme.gap(card, 8);
        chart.setAlignmentX(LEFT_ALIGNMENT);
        if (chart instanceof JPanel && !(chart instanceof ChartPanel)) {
            chart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));
        } else if (chart instanceof ChartPanel) {
            ChartPanel panel = (ChartPanel) chart;
            if (panel.getMaximumSize().height > 200 || panel.getMaximumSize().height == 0) {
                panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
            }
        }
        card.add(chart);
        return card;
    }
}
