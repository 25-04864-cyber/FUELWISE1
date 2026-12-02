package fuelwise;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.LinkedHashMap;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** FuelWise desktop shell: top navigation bar and the screen card layout. */
public class FuelWiseFrame extends JFrame {
    private final FuelWiseManager manager = new FuelWiseManager();

    private final java.awt.CardLayout cards = new java.awt.CardLayout();
    private final JPanel content = new JPanel(cards);
    private final ScreenRevealPanel contentHost = new ScreenRevealPanel(new BorderLayout());
    private final MapScreen mapScreen;
    private final PricesScreen pricesScreen;
    private final TripsScreen tripsScreen;
    private final DashboardScreen dashboardScreen;
    private final AdminScreen adminScreen;

    private final JPanel navWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
    private final UiTheme.IconButton bell = UiTheme.iconButton("bell");
    private final LinkedHashMap<String, UiTheme.PillButton> navButtons = new LinkedHashMap<>();
    private final LinkedHashMap<String, String> navIcons = new LinkedHashMap<>();
    private String currentView = "map";

    public FuelWiseFrame() {
        this(AccountStore.currentIsAdmin());
    }

    /** The role comes from the signed-up account identifier, not a header switcher. */
    public FuelWiseFrame(boolean adminRole) {
        super(FuelWiseManager.APP_NAME + " - " + FuelWiseManager.CITY_NAME);
        manager.applyRole(adminRole);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1340, 880);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UiTheme.BG);
        setLayout(new BorderLayout());

        mapScreen = new MapScreen(this, manager);
        pricesScreen = new PricesScreen(this, manager);
        tripsScreen = new TripsScreen(this, manager);
        dashboardScreen = new DashboardScreen(this, manager);
        adminScreen = new AdminScreen(this, manager);

        content.setBackground(UiTheme.BG);
        content.add(mapScreen, "map");
        content.add(pricesScreen, "comparison");
        content.add(tripsScreen, "trips");
        content.add(dashboardScreen, "dashboard");
        content.add(adminScreen, "admin");

        contentHost.add(content, BorderLayout.CENTER);
        add(buildHeader(), BorderLayout.NORTH);
        add(contentHost, BorderLayout.CENTER);

        rebuildNav();
        showView("map");
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(UiTheme.CARD);
        header.setPreferredSize(new Dimension(0, 60));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.PANEL),
                new EmptyBorder(9, 16, 9, 16)));

        // Logo + wordmark
        JPanel left = UiTheme.hstack(9);
        UiTheme.RoundedPanel logo = new UiTheme.RoundedPanel(UiTheme.PRIMARY, null, 9);
        logo.setLayout(new BorderLayout());
        logo.setPreferredSize(new Dimension(32, 32));
        logo.setMinimumSize(new Dimension(32, 32));
        logo.setMaximumSize(new Dimension(32, 32));
        JLabel pump = new JLabel(UiTheme.newIcon("fuel", 17, UiTheme.TEXT));
        pump.setHorizontalAlignment(JLabel.CENTER);
        logo.add(pump, BorderLayout.CENTER);
        left.add(logo);

        JPanel titles = UiTheme.vstack();
        titles.add(UiTheme.label(FuelWiseManager.APP_NAME, 14, UiTheme.TEXT, true));
        titles.add(UiTheme.label(FuelWiseManager.CITY_NAME, 10, UiTheme.MUTED, false));
        left.add(titles);
        header.add(left, BorderLayout.WEST);

        // Center navigation
        navWrap.setOpaque(false);
        UiTheme.RoundedPanel navPill = new UiTheme.RoundedPanel(
                UiTheme.alpha(UiTheme.PANEL, 150), null, 20);
        navPill.setLayout(new BorderLayout());
        navPill.setBorder(new EmptyBorder(3, 3, 3, 3));
        navPill.add(navWrap, BorderLayout.CENTER);
        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        center.setOpaque(false);
        center.add(navPill);
        header.add(center, BorderLayout.CENTER);

        // Signed-in account + role identifier + actions
        JPanel right = UiTheme.hstack(9);
        UiTheme.RoundedPanel account = new UiTheme.RoundedPanel(
                UiTheme.alpha(UiTheme.PRIMARY, 40), UiTheme.alpha(UiTheme.PRIMARY, 130), 9);
        account.setLayout(new BorderLayout());
        account.setPreferredSize(new Dimension(34, 34));
        account.setMinimumSize(new Dimension(34, 34));
        account.setMaximumSize(new Dimension(34, 34));
        JLabel initials = UiTheme.label(AccountStore.initials(), 11, UiTheme.TEXT, true);
        initials.setHorizontalAlignment(JLabel.CENTER);
        account.add(initials, BorderLayout.CENTER);
        account.setToolTipText("Signed in as " + AccountStore.currentName());
        right.add(account);

        // Role identifier: assigned by the email used on the sign-up / log-in page.
        boolean adminRole = manager.isAdmin();
        UiTheme.Badge role = UiTheme.badge(adminRole ? "ADMIN" : "GUEST",
                adminRole ? UiTheme.PRIMARY : UiTheme.MUTED,
                adminRole ? UiTheme.alpha(UiTheme.PRIMARY, 40) : UiTheme.alpha(UiTheme.PANEL, 170));
        role.setToolTipText(adminRole
                ? "Admin identifier: reports, stations and the audit log"
                : "Guest identifier: compare prices, log trips and set alerts");
        right.add(role);

        bell.setToolTipText("Price alerts");
        bell.addActionListener(event -> openAlerts());
        right.add(bell);

        UiTheme.IconButton share = UiTheme.iconButton("share");
        share.setToolTipText("Share a price summary");
        share.addActionListener(event -> sharePrices());
        right.add(share);

        header.add(right, BorderLayout.EAST);
        return header;
    }

    private void addNav(String key, String label, String icon) {
        UiTheme.PillButton button = new UiTheme.PillButton(label, UiTheme.PANEL, UiTheme.MUTED,
                11, true, new java.awt.Insets(6, 11, 6, 11));
        button.setIcon(UiTheme.newIcon(icon, 14, UiTheme.MUTED));
        button.setIconTextGap(6);
        button.addActionListener(event -> showView(key));
        navButtons.put(key, button);
        navIcons.put(key, icon);
        navWrap.add(button);
    }

    private void rebuildNav() {
        navWrap.removeAll();
        navButtons.clear();
        navIcons.clear();
        addNav("map", "Map", "map");
        addNav("comparison", "Prices", "list");
        addNav("trips", "Trips", "route");
        addNav("dashboard", "Dashboard", "chart");
        if (manager.can("view_audit_log")) {
            addNav("admin", "Admin & Audit Logs", "shield");
        }
        navWrap.revalidate();
        navWrap.repaint();
        updateNavSelection();
    }

    private void updateNavSelection() {
        for (String key : navButtons.keySet()) {
            UiTheme.PillButton button = navButtons.get(key);
            boolean active = key.equals(currentView);
            button.setActive(active);
            button.setIcon(UiTheme.newIcon(navIcons.get(key), 14,
                    active ? UiTheme.TEXT : UiTheme.MUTED));
        }
    }

    public void showView(String key) {
        if ("admin".equals(key) && !manager.can("view_audit_log")) {
            key = "map";
        }
        currentView = key;
        cards.show(content, key);
        contentHost.reveal();
        updateNavSelection();

        if ("map".equals(key)) {
            mapScreen.refresh();
        } else if ("comparison".equals(key)) {
            pricesScreen.refresh();
        } else if ("trips".equals(key)) {
            tripsScreen.refresh();
        } else if ("dashboard".equals(key)) {
            dashboardScreen.refresh();
        } else if ("admin".equals(key)) {
            adminScreen.refresh();
        }
        bell.setBadgeCount(manager.getTriggeredAlerts().size());
    }

    public void refreshAll() {
        mapScreen.refresh();
        pricesScreen.refresh();
        tripsScreen.refresh();
        dashboardScreen.refresh();
        adminScreen.refresh();
        bell.setBadgeCount(manager.getTriggeredAlerts().size());
        updateNavSelection();
    }

    public String getTransportMode() {
        return mapScreen.getTransportMode();
    }

    public void openStation(GasStation station) {
        StationDetailDialog dialog = new StationDetailDialog(this, manager, station);
        dialog.setVisible(true);
        refreshAll();
    }

    public void openPriceReport(GasStation station) {
        PriceReportDialog dialog = new PriceReportDialog(this, manager, station);
        UiTheme.showDialog(dialog);
        refreshAll();
    }

    private void openAlerts() {
        AlertsDialog dialog = new AlertsDialog(this, manager);
        dialog.setVisible(true);
        refreshAll();
    }

    private void sharePrices() {
        StringBuilder summary = new StringBuilder();
        summary.append("FuelWise - ").append(FuelWiseManager.CITY_NAME).append(" fuel prices\n");
        for (String key : FuelTypes.ALL) {
            GasStation cheapest = manager.getCheapestStation(key);
            if (cheapest == null) {
                continue;
            }
            double price = cheapest.priceOf(key);
            summary.append(FuelTypes.label(key)).append(": ")
                    .append(UiTheme.peso(price))
                    .append("/L at ").append(cheapest.getName()).append('\n');
        }
        summary.append("\nCompare, log trips and track CO2 with FuelWise.");
        String text = summary.toString();
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new StringSelection(text), null);
            JOptionPane.showMessageDialog(this,
                    "A price summary was copied to your clipboard.\n\n" + text,
                    "Share FuelWise", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(this, text, "FuelWise",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
