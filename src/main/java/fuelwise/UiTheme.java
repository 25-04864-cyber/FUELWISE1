package fuelwise;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.HashSet;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** Shared dark theme copied from the FuelCompare React/Tailwind palette. */
public final class UiTheme {
    public static final Color BG = new Color(0x1A1A2E);
    public static final Color CARD = new Color(0x16213E);
    public static final Color PANEL = new Color(0x0F3460);
    public static final Color PANEL_HOVER = new Color(0x1A4A80);
    public static final Color PRIMARY = new Color(0xE94560);
    public static final Color PRIMARY_HOVER = new Color(0xD63D56);
    public static final Color TEXT = Color.WHITE;
    public static final Color MUTED = new Color(0xA0AEC0);
    public static final Color GREEN = new Color(0x4ADE80);
    public static final Color RED = new Color(0xF87171);
    public static final Color YELLOW = new Color(0xFACC15);
    public static final Color BLUE = new Color(0x60A5FA);
    public static final Color ORANGE = new Color(0xF36F21);

    public static final Color[] CHART_COLORS = {
            PRIMARY, PANEL, new Color(0xFBCE07), new Color(0x00A651), ORANGE, new Color(0x3B82F6)
    };

    public static final String FONT_FAMILY = pickFont();
    public static final double USER_LAT = 13.7565;
    public static final double USER_LNG = 121.0583;

    private UiTheme() {
    }

    private static String pickFont() {
        HashSet<String> installed = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String candidate : new String[]{"Segoe UI", "Inter", "Arial", "Dialog"}) {
            if (installed.contains(candidate)) {
                return candidate;
            }
        }
        return "SansSerif";
    }

    // ------------------------------------------------------------------
    // Colors and text helpers
    // ------------------------------------------------------------------

    public static Color hex(String value) {
        try {
            return Color.decode(value);
        } catch (RuntimeException exception) {
            return new Color(0x6B7280);
        }
    }

    public static Color alpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    public static Color lighten(Color color, int amount) {
        return new Color(
                Math.min(255, color.getRed() + amount),
                Math.min(255, color.getGreen() + amount),
                Math.min(255, color.getBlue() + amount),
                color.getAlpha());
    }

    public static String rgb(Color color) {
        return String.format("#%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
    }

    public static Font font(int size, boolean bold) {
        return new Font(FONT_FAMILY, bold ? Font.BOLD : Font.PLAIN, size);
    }

    public static String peso(double value) {
        return String.format("P%.2f", value);
    }

    public static String decimal(double value, int places) {
        return String.format("%." + places + "f", value);
    }

    public static JLabel label(String text, int size, Color color, boolean bold) {
        JLabel label = new JLabel(text);
        label.setFont(font(size, bold));
        label.setForeground(color);
        // Java2D's hinted glyph advances run slightly wider than FontMetrics on
        // Segoe UI, so exact-width labels would clip their last characters.
        label.setBorder(new EmptyBorder(0, 0, 0, 16));
        return label;
    }

    public static JLabel heading(String text) {
        return label(text, 20, TEXT, true);
    }

    public static JLabel subheading(String text) {
        return label(text, 13, TEXT, true);
    }

    public static JLabel muted(String text) {
        return label(text, 11, MUTED, false);
    }

    public static JLabel mutedBold(String text) {
        return label(text, 11, MUTED, true);
    }

    public static JLabel wrap(String text, int width, int size, Color color, boolean bold) {
        JLabel label = new JLabel("<html><div style='width:" + width + "px'>" + escape(text) + "</div></html>");
        label.setFont(font(size, bold));
        label.setForeground(color);
        return label;
    }

    private static String escape(String text) {
        return text == null ? "" : text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static JPanel hstack(int gap) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel vstack() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        return panel;
    }

    public static void gap(JPanel stack, int height) {
        stack.add(Box.createVerticalStrut(height));
    }

    /** Wrapper that lets a component stretch horizontally inside a BoxLayout. */
    public static JPanel fullWidth(Component child) {
        JPanel wrapper = new JPanel(new java.awt.BorderLayout()) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        wrapper.setOpaque(false);
        wrapper.add(child, java.awt.BorderLayout.CENTER);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        return wrapper;
    }

    public static JPanel hline() {
        JPanel line = new JPanel();
        line.setBackground(PANEL);
        line.setPreferredSize(new Dimension(0, 1));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return line;
    }

    // ------------------------------------------------------------------
    // Cards, badges and inputs
    // ------------------------------------------------------------------

    public static RoundedPanel card() {
        RoundedPanel panel = new RoundedPanel(CARD, PANEL, 12);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    public static JPanel screenHeader(String title, String subtitle, JComponent right) {
        JPanel header = new JPanel(new java.awt.BorderLayout(12, 4));
        header.setBackground(BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, PANEL),
                new EmptyBorder(14, 20, 14, 20)));

        JPanel text = vstack();
        text.add(heading(title));
        if (subtitle != null) {
            gap(text, 3);
            text.add(muted(subtitle));
        }
        header.add(text, java.awt.BorderLayout.WEST);
        if (right != null) {
            header.add(right, java.awt.BorderLayout.EAST);
        }
        return header;
    }

    /** Screen header whose controls sit in the horizontal middle of the bar. */
    public static JPanel screenHeaderCentered(String title, String subtitle,
                                              JComponent center) {
        JPanel header = new JPanel(new java.awt.BorderLayout(12, 4));
        header.setBackground(BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, PANEL),
                new EmptyBorder(14, 20, 14, 20)));

        JPanel text = vstack();
        text.add(heading(title));
        if (subtitle != null) {
            gap(text, 3);
            text.add(muted(subtitle));
        }
        header.add(text, java.awt.BorderLayout.WEST);

        JPanel centerWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        centerWrap.setOpaque(false);
        centerWrap.add(center);
        header.add(centerWrap, java.awt.BorderLayout.CENTER);

        // Balances the title block so the centre group lands on the true middle.
        JPanel balance = new JPanel();
        balance.setOpaque(false);
        balance.setPreferredSize(new Dimension(text.getPreferredSize().width, 1));
        header.add(balance, java.awt.BorderLayout.EAST);
        return header;
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane pane = new JScrollPane();
        pane.setBorder(null);
        pane.setOpaque(false);
        pane.getViewport().setOpaque(false);
        pane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        Component content = view instanceof JPanel
                ? new ScrollableWidthPanel((JPanel) view) : view;
        pane.setViewportView(content);
        pane.getVerticalScrollBar().setUnitIncrement(18);
        styleScrollBar(pane.getVerticalScrollBar());
        styleScrollBar(pane.getHorizontalScrollBar());
        return pane;
    }

    /** Forces a vertical column to follow the viewport width instead of its widest child. */
    private static class ScrollableWidthPanel extends JPanel implements javax.swing.Scrollable {
        private final JPanel contentPanel;

        ScrollableWidthPanel(JPanel contentPanel) {
            super(new java.awt.BorderLayout());
            this.contentPanel = contentPanel;
            setOpaque(false);
            add(contentPanel, java.awt.BorderLayout.CENTER);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return contentPanel.getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle visibleRect, int orientation,
                                              int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle visibleRect, int orientation,
                                               int direction) {
            return Math.max(18, visibleRect.height - 40);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private static void styleScrollBar(JScrollBar bar) {
        bar.setBackground(BG);
        bar.setPreferredSize(new Dimension(8, 8));
        bar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = PANEL;
                trackColor = BG;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return zeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return zeroButton();
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle bounds) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PANEL);
                g2.fillRoundRect(bounds.x + 1, bounds.y + 1, bounds.width - 2, bounds.height - 2, 8, 8);
                g2.dispose();
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle bounds) {
                g.setColor(BG);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
    }

    private static JButton zeroButton() {
        JButton button = new JButton();
        button.setPreferredSize(new Dimension(0, 0));
        button.setMinimumSize(new Dimension(0, 0));
        button.setMaximumSize(new Dimension(0, 0));
        return button;
    }

    public static JTextField input(String placeholder) {
        PlaceholderField field = new PlaceholderField(placeholder);
        field.setBackground(PANEL);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setFont(font(12, false));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(PANEL, 1, true), new EmptyBorder(6, 9, 6, 9)));
        field.setSelectionColor(alpha(PRIMARY, 120));
        field.setSelectedTextColor(TEXT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return field;
    }

    public static JComboBox<String> combo(String[] items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setFont(font(12, false));
        box.setBackground(PANEL);
        box.setForeground(TEXT);
        box.setBorder(new EmptyBorder(2, 2, 2, 2));
        box.setFocusable(false);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
                label.setFont(font(12, false));
                label.setBackground(selected ? PANEL_HOVER : PANEL);
                label.setForeground(TEXT);
                label.setBorder(new EmptyBorder(4, 8, 4, 8));
                return label;
            }
        });
        return box;
    }

    public static JButton primary(String text) {
        JButton button = new PillButton(text, PRIMARY, TEXT, 12, true, new Insets(8, 14, 8, 14));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, button.getPreferredSize().height));
        return button;
    }

    public static JButton primary(String text, String icon) {
        JButton button = primary(text);
        button.setIcon(newIcon(icon, 14, TEXT));
        button.setIconTextGap(6);
        return button;
    }

    public static JButton dark(String text) {
        JButton button = new PillButton(text, PANEL, TEXT, 12, true, new Insets(8, 14, 8, 14));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, button.getPreferredSize().height));
        return button;
    }

    public static JButton dark(String text, String icon) {
        JButton button = dark(text);
        button.setIcon(newIcon(icon, 14, TEXT));
        button.setIconTextGap(6);
        return button;
    }

    public static JButton link(String text, String iconName, Color color) {
        LinkButton button = new LinkButton(text, color);
        button.setFont(font(10, false));
        if (iconName != null) {
            button.setIcon(newIcon(iconName, 10, color));
            button.setIconTextGap(4);
        }
        return button;
    }

    public static PillButton chip(String text) {
        return new PillButton(text, PANEL, MUTED, 11, true, new Insets(5, 10, 5, 10));
    }

    public static IconButton iconButton(String iconName) {
        return new IconButton(iconName, 16);
    }

    public static Badge badge(String text, Color fg, Color bg) {
        return new Badge(text, fg, bg);
    }

    public static JPanel iconSquare(String iconName, Color fg, Color bg, int size) {
        RoundedPanel panel = new RoundedPanel(bg, null, 8);
        panel.setLayout(new java.awt.BorderLayout());
        panel.setPreferredSize(new Dimension(size, size));
        panel.setMinimumSize(new Dimension(size, size));
        panel.setMaximumSize(new Dimension(size, size));
        JLabel icon = new JLabel(newIcon(iconName, size - 14, fg));
        icon.setHorizontalAlignment(JLabel.CENTER);
        panel.add(icon, java.awt.BorderLayout.CENTER);
        return panel;
    }

    public static JPanel brandBadge(GasStation station, int size) {
        Color brand = hex(station.getBrandColor());
        RoundedPanel panel = new RoundedPanel(alpha(brand, 32), alpha(brand, 90), 10);
        panel.setLayout(new java.awt.BorderLayout());
        panel.setPreferredSize(new Dimension(size, size));
        panel.setMinimumSize(new Dimension(size, size));
        panel.setMaximumSize(new Dimension(size, size));
        String brandName = station.getBrand();
        String initials = brandName.length() >= 2
                ? brandName.substring(0, 2).toUpperCase() : brandName.toUpperCase();
        JLabel text = label(initials, size >= 40 ? 11 : 10, brand, true);
        text.setHorizontalAlignment(JLabel.CENTER);
        panel.add(text, java.awt.BorderLayout.CENTER);
        return panel;
    }

    /** Adds a click handler to a panel and all of its passive children. */
    public static void onClick(Component root, Runnable action) {
        if (root instanceof JButton || root instanceof JTextField || root instanceof JComboBox) {
            return;
        }
        root.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        root.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                action.run();
            }
        });
        if (root instanceof Container) {
            for (Component child : ((Container) root).getComponents()) {
                onClick(child, action);
            }
        }
    }

    public static void clear(JPanel panel) {
        panel.removeAll();
        panel.revalidate();
        panel.repaint();
    }

    public static Color blend(Color from, Color to, float amount) {
        float t = Math.max(0f, Math.min(1f, amount));
        return new Color(
                Math.round(from.getRed() + (to.getRed() - from.getRed()) * t),
                Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * t),
                Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * t),
                Math.round(from.getAlpha() + (to.getAlpha() - from.getAlpha()) * t));
    }

    /** Fades a dialog in as it opens, with a safe fallback for unsupported platforms. */
    public static void showDialog(java.awt.Window window) {
        boolean translucent = supportsTranslucency();
        if (translucent) {
            try {
                window.addNotify();
                window.setOpacity(0f);
            } catch (RuntimeException exception) {
                translucent = false;
            }
        }
        window.setVisible(true);
        if (translucent) {
            animateOpacity(window, 0f);
        }
    }

    /** Fades an already visible window in from transparent. */
    public static void fadeIn(java.awt.Window window) {
        if (!supportsTranslucency()) {
            return;
        }
        try {
            window.setOpacity(0f);
        } catch (RuntimeException exception) {
            return;
        }
        animateOpacity(window, 0f);
    }

    private static void animateOpacity(java.awt.Window window, float start) {
        final float[] progress = {start};
        Timer timer = new Timer(14, null);
        timer.addActionListener(event -> {
            progress[0] = Math.min(1f, progress[0] + 0.11f);
            try {
                window.setOpacity(progress[0]);
            } catch (RuntimeException exception) {
                timer.stop();
                return;
            }
            if (progress[0] >= 1f) {
                timer.stop();
            }
        });
        timer.start();
    }

    private static boolean supportsTranslucency() {
        try {
            GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice();
            return device.isWindowTranslucencySupported(
                    GraphicsDevice.WindowTranslucency.TRANSLUCENT);
        } catch (RuntimeException exception) {
            return false;
        }
    }

    // ------------------------------------------------------------------
    // Blurred modal overlay (matches the React alert drawer and station modal)
    // ------------------------------------------------------------------

    /** Turns a dialog into a blurred, dimmed overlay that covers its owner frame. */
    public static void setupOverlay(javax.swing.JDialog dialog, java.awt.Window owner,
                                    JComponent card, int cardWidth, int cardHeight,
                                    boolean drawer) {
        dialog.setUndecorated(true);
        java.awt.Container pane = owner instanceof javax.swing.RootPaneContainer
                ? ((javax.swing.RootPaneContainer) owner).getContentPane() : null;
        int width = pane != null && pane.getWidth() > 0 ? pane.getWidth() : owner.getWidth();
        int height = pane != null && pane.getHeight() > 0 ? pane.getHeight() : owner.getHeight();
        if (pane != null && owner.isShowing()) {
            java.awt.Point origin = pane.getLocationOnScreen();
            dialog.setBounds(origin.x, origin.y, width, height);
        } else {
            dialog.setSize(width, height);
        }

        OverlayPanel overlay = new OverlayPanel(owner);
        if (drawer) {
            overlay.setBorder(new EmptyBorder(14, 14, 14, 14));
            card.setPreferredSize(new Dimension(cardWidth, height - 28));
            overlay.add(card, java.awt.BorderLayout.EAST);
        } else {
            overlay.setLayout(new java.awt.GridBagLayout());
            card.setPreferredSize(new Dimension(cardWidth, Math.min(cardHeight, height - 48)));
            java.awt.GridBagConstraints slot = new java.awt.GridBagConstraints();
            slot.gridx = 0;
            slot.gridy = 0;
            overlay.add(card, slot);
        }

        overlay.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                dialog.dispose();
            }
        });
        dialog.getRootPane().registerKeyboardAction(event -> dialog.dispose(),
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setContentPane(overlay);

        // The card eases in instead of popping: drawers slide from the right,
        // modals lift up from just below their resting place.
        final int startX = drawer ? cardWidth + 46 : 0;
        final int startY = drawer ? 0 : 46;
        final int duration = drawer ? 300 : 240;
        overlay.setOffset(startX, startY);
        overlay.setDim(0.3f);
        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent event) {
                slideIn(overlay, startX, startY, duration);
            }
        });
    }

    /** Eases an overlay's card from an offset into place while the dim fades up. */
    private static void slideIn(OverlayPanel overlay, int startX, int startY, int duration) {
        final long[] started = {System.currentTimeMillis()};
        Timer timer = new Timer(12, null);
        timer.addActionListener(event -> {
            float progress = Math.min(1f,
                    (System.currentTimeMillis() - started[0]) / (float) duration);
            float eased = 1f - (1f - progress) * (1f - progress) * (1f - progress);
            overlay.setOffset(Math.round(startX * (1f - eased)), Math.round(startY * (1f - eased)));
            overlay.setDim(0.3f + 0.7f * eased);
            if (progress >= 1f) {
                overlay.setOffset(0, 0);
                overlay.setDim(1f);
                timer.stop();
            }
        });
        timer.start();
    }

    /** Paints a blurred snapshot of the owner frame behind a modal card. */
    public static class OverlayPanel extends JPanel {
        private final java.awt.Window owner;
        private java.awt.image.BufferedImage backdrop;
        private int offsetX;
        private int offsetY;
        private float dim = 1f;

        public OverlayPanel(java.awt.Window owner) {
            this.owner = owner;
            setOpaque(true);
            setBackground(BG);
            setLayout(new java.awt.BorderLayout());
        }

        /** Draws the card displaced from its laid-out position (open animation). */
        public void setOffset(int x, int y) {
            offsetX = x;
            offsetY = y;
            repaint();
        }

        /** Strength of the dark wash over the blurred backdrop, 0 to 1. */
        public void setDim(float value) {
            dim = Math.max(0f, Math.min(1f, value));
            repaint();
        }

        @Override
        protected void paintChildren(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.translate(offsetX, offsetY);
            super.paintChildren(g);
            g.dispose();
        }

        private java.awt.image.BufferedImage backdrop() {
            if (backdrop == null) {
                java.awt.Component source = owner instanceof javax.swing.RootPaneContainer
                        ? ((javax.swing.RootPaneContainer) owner).getContentPane() : owner;
                backdrop = blur(capture(source));
            }
            return backdrop;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            java.awt.image.BufferedImage image = backdrop();
            if (image != null) {
                g.drawImage(image, 0, 0, getWidth(), getHeight(), null);
            }
            g.setColor(alpha(BG, Math.max(0, Math.min(255, Math.round(150f * dim)))));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.dispose();
        }
    }

    private static java.awt.image.BufferedImage capture(Component source) {
        int width = Math.max(1, source.getWidth());
        int height = Math.max(1, source.getHeight());
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
                width, height, java.awt.image.BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        source.paint(g);
        g.dispose();
        return image;
    }

    /** Repeated box blur; cheap and close enough to CSS backdrop-filter. */
    private static java.awt.image.BufferedImage blur(java.awt.image.BufferedImage source) {
        float[] weights = new float[25];
        Arrays.fill(weights, 1f / 25f);
        java.awt.image.ConvolveOp operation = new java.awt.image.ConvolveOp(
                new java.awt.image.Kernel(5, 5, weights),
                java.awt.image.ConvolveOp.EDGE_NO_OP, null);
        java.awt.image.BufferedImage result = source;
        for (int pass = 0; pass < 3; pass++) {
            result = operation.filter(result, null);
        }
        return result;
    }

    // ------------------------------------------------------------------
    // Reusable components
    // ------------------------------------------------------------------

    /** Panel with a rounded background and optional rounded border. */
    public static class RoundedPanel extends JPanel {
        private Color fill;
        private Color stroke;
        private final int radius;

        public RoundedPanel(Color fill, Color stroke, int radius) {
            this.fill = fill;
            this.stroke = stroke;
            this.radius = radius;
            setOpaque(false);
        }

        public void setFill(Color fill) {
            this.fill = fill;
            repaint();
        }

        public void setStroke(Color stroke) {
            this.stroke = stroke;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D shape = new RoundRectangle2D.Float(
                    0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, radius * 2f, radius * 2f);
            if (fill != null && fill.getAlpha() > 0) {
                g2.setColor(fill);
                g2.fill(shape);
            }
            if (stroke != null && stroke.getAlpha() > 0) {
                g2.setColor(stroke);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
            }
            g2.dispose();
        }
    }

    /** Rounded button used by navigation tabs, chips and actions. */
    public static class PillButton extends JButton {
        private final Color base;
        private final Color baseForeground;
        private boolean active;
        private float hoverAmount;
        private float hoverTarget;
        private float pressAmount;
        private float pressTarget;
        private final Timer animator;

        public PillButton(String text, Color base, Color foreground, int fontSize,
                          boolean bold, Insets padding) {
            super(text);
            this.base = base;
            this.baseForeground = foreground;
            setFont(font(fontSize, bold));
            setForeground(foreground);
            setBorder(new EmptyBorder(padding));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setRolloverEnabled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            animator = new Timer(14, event -> tick());
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    hoverTarget = 1f;
                    animator.start();
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    hoverTarget = 0f;
                    pressTarget = 0f;
                    animator.start();
                }

                @Override
                public void mousePressed(MouseEvent event) {
                    pressTarget = 1f;
                    animator.start();
                }

                @Override
                public void mouseReleased(MouseEvent event) {
                    pressTarget = 0f;
                    animator.start();
                }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            setForeground(active ? TEXT : baseForeground);
            setFont(font(getFont().getSize(), active || getFont().isBold()));
            repaint();
        }

        public boolean isActive() {
            return active;
        }

        private void tick() {
            hoverAmount = approach(hoverAmount, hoverTarget, 0.18f);
            pressAmount = approach(pressAmount, pressTarget, 0.25f);
            repaint();
            if (Math.abs(hoverAmount - hoverTarget) < 0.01f
                    && Math.abs(pressAmount - pressTarget) < 0.01f) {
                hoverAmount = hoverTarget;
                pressAmount = pressTarget;
                animator.stop();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float scale = 1f - 0.035f * pressAmount;
            if (scale < 0.999f) {
                double centerX = getWidth() / 2.0;
                double centerY = getHeight() / 2.0;
                g2.translate(centerX, centerY);
                g2.scale(scale, scale);
                g2.translate(-centerX, -centerY);
            }
            Color fill = active
                    ? blend(PRIMARY, lighten(PRIMARY, 28), hoverAmount * 0.55f)
                    : blend(base, lighten(base, 26), hoverAmount);
            if (fill.getAlpha() > 0) {
                g2.setColor(fill);
                // Full capsule: the corner arc spans the button height so every
                // action button reads as round as the chips and badges.
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            }
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    /** Text link with an animated colour lift on hover. */
    public static class LinkButton extends JButton {
        private final Color baseColor;
        private float amount;
        private float target;
        private final Timer animator;

        public LinkButton(String text, Color baseColor) {
            super(text);
            this.baseColor = baseColor;
            setForeground(baseColor);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(0, 0, 0, 0));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            animator = new Timer(14, event -> tick());
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    target = 1f;
                    animator.start();
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    target = 0f;
                    animator.start();
                }
            });
        }

        private void tick() {
            amount = approach(amount, target, 0.18f);
            setForeground(blend(baseColor, TEXT, amount));
            if (Math.abs(amount - target) < 0.01f) {
                amount = target;
                setForeground(blend(baseColor, TEXT, amount));
                animator.stop();
            }
        }
    }

    /** Card that smoothly lightens when hovered. */
    public static class HoverCard extends RoundedPanel {
        private final Color normalFill;
        private final Color hoverFill;
        private final Color normalStroke;
        private final Color hoverStroke;
        private float amount;
        private float target;
        private final Timer animator;

        public HoverCard(Color normalFill, Color hoverFill, Color normalStroke,
                         Color hoverStroke, int radius) {
            super(normalFill, normalStroke, radius);
            this.normalFill = normalFill;
            this.hoverFill = hoverFill;
            this.normalStroke = normalStroke;
            this.hoverStroke = hoverStroke;
            animator = new Timer(14, event -> tick());
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    target = 1f;
                    animator.start();
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    target = 0f;
                    animator.start();
                }
            });
        }

        private void tick() {
            amount = approach(amount, target, 0.16f);
            setFill(blend(normalFill, hoverFill, amount));
            setStroke(blend(normalStroke, hoverStroke, amount));
            if (Math.abs(amount - target) < 0.01f) {
                amount = target;
                setFill(blend(normalFill, hoverFill, amount));
                setStroke(blend(normalStroke, hoverStroke, amount));
                animator.stop();
            }
        }
    }

    private static float approach(float current, float target, float step) {
        if (current < target) {
            return Math.min(target, current + step);
        }
        return Math.max(target, current - step);
    }

    /** Small square icon button used in the header and dialogs. */
    public static class IconButton extends JButton {
        private final String iconName;
        private final int iconSize;
        private int badgeCount;
        private float hoverAmount;
        private float hoverTarget;
        private float pressAmount;
        private float pressTarget;
        private final Timer animator;

        public IconButton(String iconName, int iconSize) {
            this.iconName = iconName;
            this.iconSize = iconSize;
            setPreferredSize(new Dimension(36, 36));
            setMinimumSize(new Dimension(36, 36));
            setMaximumSize(new Dimension(36, 36));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(iconName);
            animator = new Timer(14, event -> tick());
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    hoverTarget = 1f;
                    animator.start();
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    hoverTarget = 0f;
                    pressTarget = 0f;
                    animator.start();
                }

                @Override
                public void mousePressed(MouseEvent event) {
                    pressTarget = 1f;
                    animator.start();
                }

                @Override
                public void mouseReleased(MouseEvent event) {
                    pressTarget = 0f;
                    animator.start();
                }
            });
        }

        public void setBadgeCount(int count) {
            this.badgeCount = count;
            repaint();
        }

        private void tick() {
            hoverAmount = approach(hoverAmount, hoverTarget, 0.18f);
            pressAmount = approach(pressAmount, pressTarget, 0.25f);
            repaint();
            if (Math.abs(hoverAmount - hoverTarget) < 0.01f
                    && Math.abs(pressAmount - pressTarget) < 0.01f) {
                hoverAmount = hoverTarget;
                pressAmount = pressTarget;
                animator.stop();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float scale = 1f - 0.045f * pressAmount;
            if (scale < 0.999f) {
                double centerX = getWidth() / 2.0;
                double centerY = getHeight() / 2.0;
                g2.translate(centerX, centerY);
                g2.scale(scale, scale);
                g2.translate(-centerX, -centerY);
            }
            g2.setColor(blend(PANEL, PANEL_HOVER, hoverAmount));
            // Square icon buttons become circles, matching the rounded pill buttons.
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            Icon icon = newIcon(iconName, iconSize, blend(MUTED, TEXT, hoverAmount));
            icon.paintIcon(this, g2, (getWidth() - iconSize) / 2, (getHeight() - iconSize) / 2);
            if (badgeCount > 0) {
                String text = badgeCount > 9 ? "9+" : String.valueOf(badgeCount);
                int width = Math.max(16, 8 + text.length() * 6);
                g2.setColor(PRIMARY);
                g2.fillRoundRect(getWidth() - width - 1, 0, width, 15, 8, 8);
                g2.setColor(TEXT);
                g2.setFont(font(9, true));
                int textWidth = g2.getFontMetrics().stringWidth(text);
                g2.drawString(text, getWidth() - width / 2 - textWidth / 2 - 1, 11);
            }
            g2.dispose();
        }
    }

    public static class Badge extends JLabel {
        private final Color fill;

        public Badge(String text, Color foreground, Color fill) {
            super(text);
            this.fill = fill;
            setForeground(foreground);
            setFont(font(10, true));
            setBorder(new EmptyBorder(2, 7, 2, 7));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class PlaceholderField extends JTextField {
        private final String placeholder;

        PlaceholderField(String placeholder) {
            this.placeholder = placeholder == null ? "" : placeholder;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner() && !placeholder.isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(MUTED);
                g2.setFont(getFont());
                Insets insets = getInsets();
                int y = (getHeight() + g2.getFontMetrics().getAscent()
                        - g2.getFontMetrics().getDescent()) / 2;
                g2.drawString(placeholder, insets.left, y);
                g2.dispose();
            }
        }
    }

    // ------------------------------------------------------------------
    // Vector icons (24x24 design space)
    // ------------------------------------------------------------------

    public static Icon newIcon(String name, int size, Color color) {
        return new VectorIcon(name, size, color);
    }

    public static class VectorIcon implements Icon {
        private final String name;
        private final int size;
        private final Color color;

        VectorIcon(String name, int size, Color color) {
            this.name = name;
            this.size = size;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.translate(x, y);
            g.scale(size / 24.0, size / 24.0);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(color);
            g.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            draw(g);
            g.dispose();
        }

        private static void line(Graphics2D g, double x1, double y1, double x2, double y2) {
            g.drawLine((int) Math.round(x1), (int) Math.round(y1),
                    (int) Math.round(x2), (int) Math.round(y2));
        }

        private static void oval(Graphics2D g, double x, double y, double width, double height) {
            g.drawOval((int) Math.round(x), (int) Math.round(y),
                    (int) Math.round(width), (int) Math.round(height));
        }

        private static void arc(Graphics2D g, double x, double y, double width, double height,
                                int start, int extent) {
            g.drawArc((int) Math.round(x), (int) Math.round(y),
                    (int) Math.round(width), (int) Math.round(height), start, extent);
        }

        private static void rect(Graphics2D g, double x, double y, double width, double height) {
            g.drawRect((int) Math.round(x), (int) Math.round(y),
                    (int) Math.round(width), (int) Math.round(height));
        }

        private static void fillRect(Graphics2D g, double x, double y, double width, double height) {
            g.fillRect((int) Math.round(x), (int) Math.round(y),
                    (int) Math.round(width), (int) Math.round(height));
        }

        private void draw(Graphics2D g) {
            if ("map".equals(name)) {
                Path2D pin = new Path2D.Double();
                pin.moveTo(12, 21.5);
                pin.curveTo(6.5, 15.5, 4.8, 12.4, 4.8, 9.8);
                pin.curveTo(4.8, 5.8, 8, 3, 12, 3);
                pin.curveTo(16, 3, 19.2, 5.8, 19.2, 9.8);
                pin.curveTo(19.2, 12.4, 17.5, 15.5, 12, 21.5);
                g.draw(pin);
                g.fill(new Ellipse2D.Double(9.4, 7.2, 5.2, 5.2));
            } else if ("list".equals(name)) {
                for (int row = 0; row < 3; row++) {
                    int y = 6 + row * 6;
                    line(g, 9, y, 20, y);
                    g.fill(new Ellipse2D.Double(4, y - 1.1, 2.4, 2.4));
                }
            } else if ("route".equals(name)) {
                line(g, 6, 17, 11, 7);
                line(g, 13, 7, 17, 13);
                g.fill(new Ellipse2D.Double(3, 15.5, 4, 4));
                g.fill(new Ellipse2D.Double(10.5, 5, 4, 4));
                g.fill(new Ellipse2D.Double(16, 12.5, 4, 4));
            } else if ("chart".equals(name)) {
                g.fill(new RoundRectangle2D.Double(3.5, 13, 4, 7.5, 2, 2));
                g.fill(new RoundRectangle2D.Double(10, 8, 4, 12.5, 2, 2));
                g.fill(new RoundRectangle2D.Double(16.5, 3.5, 4, 17, 2, 2));
            } else if ("shield".equals(name)) {
                Path2D shield = new Path2D.Double();
                shield.moveTo(12, 2.5);
                shield.lineTo(20, 5.8);
                shield.lineTo(20, 12);
                shield.curveTo(20, 16.8, 16.6, 19.9, 12, 21.5);
                shield.curveTo(7.4, 19.9, 4, 16.8, 4, 12);
                shield.lineTo(4, 5.8);
                shield.closePath();
                g.draw(shield);
                line(g, 8.5, 12, 11, 14.5);
                line(g, 11, 14.5, 15.5, 9.5);
            } else if ("bell".equals(name)) {
                Path2D bell = new Path2D.Double();
                bell.moveTo(5.5, 17.2);
                bell.curveTo(6.6, 15.6, 7, 13.2, 7, 10.6);
                bell.curveTo(7, 7, 9, 4.3, 12, 4.3);
                bell.curveTo(15, 4.3, 17, 7, 17, 10.6);
                bell.curveTo(17, 13.2, 17.4, 15.6, 18.5, 17.2);
                g.draw(bell);
                line(g, 4.5, 17.2, 19.5, 17.2);
                arc(g, 9.5, 17, 5, 4, 180, 180);
            } else if ("locate".equals(name)) {
                oval(g, 4, 4, 16, 16);
                line(g, 12, 1.8, 12, 5);
                line(g, 12, 19, 12, 22.2);
                line(g, 1.8, 12, 5, 12);
                line(g, 19, 12, 22.2, 12);
                g.fill(new Ellipse2D.Double(10, 10, 4, 4));
            } else if ("share".equals(name)) {
                line(g, 7, 11, 16, 6);
                line(g, 7, 13, 16, 18);
                g.fill(new Ellipse2D.Double(3.5, 10, 4.5, 4.5));
                g.fill(new Ellipse2D.Double(16, 4.5, 4.5, 4.5));
                g.fill(new Ellipse2D.Double(16, 15.5, 4.5, 4.5));
            } else if ("search".equals(name)) {
                oval(g, 3.5, 3.5, 13, 13);
                line(g, 15, 15, 20.5, 20.5);
            } else if ("close".equals(name) || "x".equals(name)) {
                line(g, 6, 6, 18, 18);
                line(g, 18, 6, 6, 18);
            } else if ("chevronDown".equals(name)) {
                line(g, 6, 9, 12, 15);
                line(g, 12, 15, 18, 9);
            } else if ("chevronUp".equals(name)) {
                line(g, 6, 15, 12, 9);
                line(g, 12, 9, 18, 15);
            } else if ("chevronRight".equals(name)) {
                line(g, 9, 6, 15, 12);
                line(g, 15, 12, 9, 18);
            } else if ("plus".equals(name)) {
                line(g, 12, 4.5, 12, 19.5);
                line(g, 4.5, 12, 19.5, 12);
            } else if ("car".equals(name)) {
                Path2D car = new Path2D.Double();
                car.moveTo(3.5, 16);
                car.lineTo(3.5, 13.2);
                car.lineTo(6, 12);
                car.lineTo(8, 7.5);
                car.lineTo(16, 7.5);
                car.lineTo(18, 12);
                car.lineTo(20.5, 13.2);
                car.lineTo(20.5, 16);
                car.closePath();
                g.draw(car);
                oval(g, 6, 15, 3.6, 3.6);
                oval(g, 14.4, 15, 3.6, 3.6);
            } else if ("flag".equals(name)) {
                line(g, 5.5, 3, 5.5, 21);
                Path2D flag = new Path2D.Double();
                flag.moveTo(5.5, 4);
                flag.lineTo(19, 4);
                flag.lineTo(16, 8);
                flag.lineTo(19, 12);
                flag.lineTo(5.5, 12);
                flag.closePath();
                g.fill(flag);
            } else if ("fuel".equals(name)) {
                g.draw(new RoundRectangle2D.Double(4.5, 3.5, 10.5, 17, 2, 2));
                rect(g, 6.8, 5.8, 6, 4.8);
                line(g, 15, 9.5, 18.2, 9.5);
                line(g, 18.2, 9.5, 18.2, 16);
                line(g, 18.2, 16, 20.4, 16);
                line(g, 4.5, 20.5, 15, 20.5);
            } else if ("navigation".equals(name)) {
                Path2D arrow = new Path2D.Double();
                arrow.moveTo(12, 2.8);
                arrow.lineTo(19.6, 21);
                arrow.lineTo(12, 16.6);
                arrow.lineTo(4.4, 21);
                arrow.closePath();
                g.fill(arrow);
            } else if ("clock".equals(name)) {
                oval(g, 3.5, 3.5, 17, 17);
                line(g, 12, 6.8, 12, 12.6);
                line(g, 12, 12.6, 16.4, 15);
            } else if ("trash".equals(name)) {
                line(g, 4, 6.8, 20, 6.8);
                line(g, 9, 6.8, 9, 4);
                line(g, 9, 4, 15, 4);
                line(g, 15, 4, 15, 6.8);
                Path2D can = new Path2D.Double();
                can.moveTo(6, 6.8);
                can.lineTo(7.2, 20.8);
                can.lineTo(16.8, 20.8);
                can.lineTo(18, 6.8);
                g.draw(can);
                line(g, 10.2, 10, 10.2, 17.5);
                line(g, 13.8, 10, 13.8, 17.5);
            } else if ("check".equals(name)) {
                line(g, 4.5, 12.5, 9.5, 17.5);
                line(g, 9.5, 17.5, 19.5, 6.5);
            } else if ("filter".equals(name)) {
                line(g, 3, 6.5, 21, 6.5);
                line(g, 3, 12, 21, 12);
                line(g, 3, 17.5, 21, 17.5);
                oval(g, 7, 4.9, 3.2, 3.2);
                oval(g, 14, 10.4, 3.2, 3.2);
                oval(g, 9, 15.9, 3.2, 3.2);
            } else if ("leaf".equals(name)) {
                Path2D leaf = new Path2D.Double();
                leaf.moveTo(20, 4);
                leaf.curveTo(11, 4, 4, 9, 4, 16);
                leaf.curveTo(4, 19, 7, 20.5, 10, 19.5);
                leaf.curveTo(17, 17.3, 20, 11, 20, 4);
                leaf.closePath();
                g.draw(leaf);
                line(g, 6, 19, 15, 9);
            } else if ("tree".equals(name)) {
                Path2D top = new Path2D.Double();
                top.moveTo(12, 2.5);
                top.lineTo(17.5, 11);
                top.lineTo(6.5, 11);
                top.closePath();
                g.draw(top);
                Path2D bottom = new Path2D.Double();
                bottom.moveTo(12, 7);
                bottom.lineTo(20, 17.5);
                bottom.lineTo(4, 17.5);
                bottom.closePath();
                g.draw(bottom);
                fillRect(g, 10.5, 17.5, 3, 3.8);
            } else if ("droplet".equals(name)) {
                Path2D drop = new Path2D.Double();
                drop.moveTo(12, 2.5);
                drop.curveTo(12, 2.5, 6, 10, 6, 14.5);
                drop.curveTo(6, 18, 8.7, 20.8, 12, 20.8);
                drop.curveTo(15.3, 20.8, 18, 18, 18, 14.5);
                drop.curveTo(18, 10, 12, 2.5, 12, 2.5);
                drop.closePath();
                g.draw(drop);
            } else if ("award".equals(name)) {
                oval(g, 7.5, 3, 9, 9);
                Path2D ribbon = new Path2D.Double();
                ribbon.moveTo(9, 11);
                ribbon.lineTo(7, 21);
                ribbon.lineTo(12, 18);
                ribbon.lineTo(17, 21);
                ribbon.lineTo(15, 11);
                g.draw(ribbon);
            } else if ("piggy".equals(name)) {
                oval(g, 3, 8, 15.5, 9.5);
                oval(g, 17, 10.5, 3.8, 4.2);
                line(g, 7, 17.5, 7, 20);
                line(g, 14.5, 17.5, 14.5, 20);
                oval(g, 8.5, 3.5, 3.2, 3.2);
                line(g, 18.5, 9, 20.5, 6);
            } else if ("calendar".equals(name)) {
                g.draw(new RoundRectangle2D.Double(3.5, 5, 17, 15.5, 2, 2));
                line(g, 8, 2.5, 8, 7);
                line(g, 16, 2.5, 16, 7);
                line(g, 3.5, 9.8, 20.5, 9.8);
            } else if ("gauge".equals(name)) {
                arc(g, 3.5, 5, 17, 17, 0, 180);
                line(g, 12, 13.8, 16.5, 8.8);
                g.fill(new Ellipse2D.Double(10.7, 12.5, 2.6, 2.6));
            } else if ("trendUp".equals(name)) {
                line(g, 3.5, 17.5, 9.5, 11.5);
                line(g, 9.5, 11.5, 12.5, 14.5);
                line(g, 12.5, 14.5, 20, 6.5);
                line(g, 14.5, 6.5, 20, 6.5);
                line(g, 20, 6.5, 20, 12);
            } else if ("trendDown".equals(name)) {
                line(g, 3.5, 6.5, 9.5, 12.5);
                line(g, 9.5, 12.5, 12.5, 9.5);
                line(g, 12.5, 9.5, 20, 17.5);
                line(g, 14.5, 17.5, 20, 17.5);
                line(g, 20, 17.5, 20, 12);
            } else if ("arrowUpRight".equals(name)) {
                line(g, 5.5, 18.5, 18, 6);
                line(g, 10.5, 6, 18, 6);
                line(g, 18, 6, 18, 13.5);
            } else if ("dollar".equals(name)) {
                oval(g, 3.5, 3.5, 17, 17);
                g.setFont(font(14, true));
                g.drawString("P", 8.5f, 17f);
            } else if ("calculator".equals(name)) {
                g.draw(new RoundRectangle2D.Double(5, 2.5, 14, 19, 2.5, 2.5));
                rect(g, 7.5, 5, 9, 4);
                for (int row = 0; row < 3; row++) {
                    for (int column = 0; column < 3; column++) {
                        g.fill(new Ellipse2D.Double(7.6 + column * 3.6, 11.5 + row * 3.2, 1.8, 1.8));
                    }
                }
            } else if ("edit".equals(name)) {
                Path2D pencil = new Path2D.Double();
                pencil.moveTo(3.5, 20.5);
                pencil.lineTo(4.8, 15.8);
                pencil.lineTo(16, 4.5);
                pencil.lineTo(19.5, 8);
                pencil.lineTo(8.2, 19.3);
                pencil.closePath();
                g.draw(pencil);
                line(g, 14, 6.5, 17.5, 10);
            } else if ("building".equals(name)) {
                rect(g, 3.5, 8, 7, 13);
                rect(g, 13, 3.5, 7.5, 17.5);
                line(g, 5.5, 11.5, 8.5, 11.5);
                line(g, 5.5, 15, 8.5, 15);
                line(g, 15, 7, 18.5, 7);
                line(g, 15, 11, 18.5, 11);
                line(g, 15, 15, 18.5, 15);
            } else if ("scroll".equals(name)) {
                g.draw(new RoundRectangle2D.Double(4.5, 3, 15, 18, 2, 2));
                line(g, 7.5, 8, 16.5, 8);
                line(g, 7.5, 12, 16.5, 12);
                line(g, 7.5, 16, 13, 16);
            } else if ("info".equals(name)) {
                oval(g, 3.5, 3.5, 17, 17);
                line(g, 12, 10.5, 12, 16.5);
                g.fill(new Ellipse2D.Double(10.9, 6.6, 2.2, 2.2));
            } else {
                oval(g, 4, 4, 16, 16);
            }
        }
    }
}
