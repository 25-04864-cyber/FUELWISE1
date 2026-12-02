package fuelwise;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.io.InputStream;
import java.net.URI;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;

/**
 * Interactive OpenStreetMap / CARTO dark map.
 *
 * <p>Drag to pan, scroll or use the +/- buttons to zoom, and click a station
 * marker to open its details. Tiles load in the background and are cached in
 * memory; an offline fallback keeps markers usable without a connection.</p>
 */
public class TileMapPanel extends JPanel {
    public interface StationListener {
        void stationSelected(GasStation station);
    }

    private static final int TILE_SIZE = 256;
    private static final int MIN_ZOOM = 10;
    private static final int MAX_ZOOM = 17;
    private static final Color MAP_BASE = new Color(0x1C2532);

    private final StationListener listener;
    private final List<GasStation> stations = new ArrayList<>();
    private final Map<String, Image> baseTiles = new ConcurrentHashMap<>();
    private final Map<String, Image> labelTiles = new ConcurrentHashMap<>();
    private final Set<String> loading = ConcurrentHashMap.newKeySet();
    private final Set<String> failed = ConcurrentHashMap.newKeySet();
    private final ExecutorService pool = Executors.newFixedThreadPool(4, runnable -> {
        Thread thread = new Thread(runnable, "fuelwise-map-tiles");
        thread.setDaemon(true);
        return thread;
    });

    private final UiTheme.IconButton zoomIn = UiTheme.iconButton("plus");
    private final UiTheme.IconButton zoomOut = UiTheme.iconButton("minus");

    private String activeFuel;
    private int radiusKm = 3;
    private int zoom = 13;
    private double centerX;
    private double centerY;
    private Point dragStart;
    private double dragCenterX;
    private double dragCenterY;
    private boolean dragged;
    private GasStation hovered;

    public TileMapPanel(StationListener listener) {
        this.listener = listener;
        setOpaque(true);
        setBackground(MAP_BASE);
        setLayout(null);
        setFocusable(true);
        setCenter(UiTheme.USER_LAT, UiTheme.USER_LNG);

        zoomIn.setToolTipText("Zoom in");
        zoomOut.setToolTipText("Zoom out");
        zoomIn.addActionListener(event -> zoomBy(1));
        zoomOut.addActionListener(event -> zoomBy(-1));
        add(zoomIn);
        add(zoomOut);

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    dragStart = event.getPoint();
                    dragCenterX = centerX;
                    dragCenterY = centerY;
                    dragged = false;
                    setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                }
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                if (dragStart == null) {
                    return;
                }
                int dx = event.getX() - dragStart.x;
                int dy = event.getY() - dragStart.y;
                if (Math.abs(dx) + Math.abs(dy) > 4) {
                    dragged = true;
                }
                centerX = dragCenterX - dx;
                centerY = clampCenterY(dragCenterY - dy);
                loadTiles();
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                if (dragStart == null) {
                    return;
                }
                boolean wasDragged = dragged;
                dragStart = null;
                dragged = false;
                if (!wasDragged) {
                    GasStation station = stationAt(event.getX(), event.getY());
                    if (station != null) {
                        listener.stationSelected(station);
                    }
                }
                updateCursor(event.getPoint());
                repaint();
            }

            @Override
            public void mouseMoved(MouseEvent event) {
                GasStation station = stationAt(event.getX(), event.getY());
                if (station != hovered) {
                    hovered = station;
                    repaint();
                }
                updateCursor(event.getPoint());
            }

            @Override
            public void mouseExited(MouseEvent event) {
                hovered = null;
                setCursor(Cursor.getDefaultCursor());
                repaint();
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent event) {
                zoomBy(event.getWheelRotation() < 0 ? 1 : -1);
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);
        ToolTipManager.sharedInstance().registerComponent(this);
    }

    public void setData(List<GasStation> stations, String activeFuel, int radiusKm) {
        this.stations.clear();
        this.stations.addAll(stations);
        this.activeFuel = activeFuel;
        this.radiusKm = radiusKm;
        if (hovered != null && !stations.contains(hovered)) {
            hovered = null;
        }
        repaint();
    }

    public void recenter() {
        setCenter(UiTheme.USER_LAT, UiTheme.USER_LNG);
        loadTiles();
        repaint();
    }

    private void updateCursor(Point point) {
        if (dragStart != null) {
            setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
        } else if (stationAt(point.x, point.y) != null) {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        } else {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void zoomBy(int direction) {
        int next = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom + direction));
        if (next == zoom) {
            return;
        }
        double lat = latitudeAt(centerY, zoom);
        double lng = longitudeAt(centerX, zoom);
        zoom = next;
        setCenter(lat, lng);
        loadTiles();
        repaint();
    }

    private void setCenter(double latitude, double longitude) {
        centerX = longitudeToWorldX(longitude, zoom);
        centerY = clampCenterY(latitudeToWorldY(latitude, zoom));
    }

    private double clampCenterY(double value) {
        double worldSize = TILE_SIZE * Math.pow(2, zoom);
        return Math.max(0, Math.min(worldSize - 1, value));
    }

    private double centerLatitude() {
        return latitudeAt(centerY, zoom);
    }

    private int screenX(double longitude) {
        return (int) Math.round(longitudeToWorldX(longitude, zoom) - centerX + getWidth() / 2.0);
    }

    private int screenY(double latitude) {
        return (int) Math.round(latitudeToWorldY(latitude, zoom) - centerY + getHeight() / 2.0);
    }

    private GasStation stationAt(int x, int y) {
        for (int i = stations.size() - 1; i >= 0; i--) {
            GasStation station = stations.get(i);
            int markerX = screenX(station.getLongitude());
            int markerY = screenY(station.getLatitude());
            if (Math.hypot(x - markerX, y - markerY) <= 21) {
                return station;
            }
        }
        return null;
    }

    private GasStation nearestStation(Point point) {
        return stationAt(point.x, point.y);
    }

    @Override
    public String getToolTipText(MouseEvent event) {
        GasStation station = nearestStation(event.getPoint());
        if (station == null) {
            return null;
        }
        return "<html><b>" + station.getName() + "</b><br>" + station.getAddress()
                + "<br><i>Click for details</i></html>";
    }

    @Override
    public void doLayout() {
        int width = getWidth();
        int height = getHeight();
        zoomIn.setBounds(width - 54, height - 134, 36, 36);
        zoomOut.setBounds(width - 54, height - 90, 36, 36);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int width = getWidth();
        int height = getHeight();
        g.setColor(MAP_BASE);
        g.fillRect(0, 0, width, height);
        if (width < 80 || height < 80) {
            g.dispose();
            return;
        }
        loadTiles();
        paintTiles(g);
        paintRadius(g);
        paintMarkers(g);
        paintUserLocation(g);
        paintInfoCard(g);
        paintLegend(g);
        paintAttribution(g);
        g.dispose();
    }

    private void paintTiles(Graphics2D g) {
        int width = getWidth();
        int height = getHeight();
        int count = 1 << zoom;
        int minTileX = (int) Math.floor((centerX - width / 2.0) / TILE_SIZE);
        int maxTileX = (int) Math.floor((centerX + width / 2.0) / TILE_SIZE);
        int minTileY = (int) Math.floor((centerY - height / 2.0) / TILE_SIZE);
        int maxTileY = (int) Math.floor((centerY + height / 2.0) / TILE_SIZE);

        boolean anyTile = false;
        for (int tileX = minTileX; tileX <= maxTileX; tileX++) {
            if (tileX < 0 || tileX >= count) {
                continue;
            }
            for (int tileY = minTileY; tileY <= maxTileY; tileY++) {
                if (tileY < 0 || tileY >= count) {
                    continue;
                }
                String key = zoom + "/" + tileX + "/" + tileY;
                int x = (int) Math.round(tileX * (double) TILE_SIZE - centerX + width / 2.0);
                int y = (int) Math.round(tileY * (double) TILE_SIZE - centerY + height / 2.0);
                Image base = baseTiles.get(key);
                if (base != null) {
                    g.drawImage(base, x, y, TILE_SIZE, TILE_SIZE, null);
                    anyTile = true;
                } else {
                    g.setColor(new Color(0x0F2035));
                    g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
                    g.setColor(new Color(0x132C46));
                    g.drawRect(x, y, TILE_SIZE, TILE_SIZE);
                }
                Image labels = labelTiles.get(key);
                if (labels != null) {
                    g.drawImage(labels, x, y, TILE_SIZE, TILE_SIZE, null);
                }
            }
        }

        if (!anyTile) {
            g.setColor(UiTheme.alpha(UiTheme.PANEL, 45));
            g.setStroke(new BasicStroke(1f));
            for (int x = 0; x < width; x += 64) {
                g.drawLine(x, 0, x, height);
            }
            for (int y = 0; y < height; y += 64) {
                g.drawLine(0, y, width, y);
            }
            boolean failures = !failed.isEmpty() && loading.isEmpty();
            String note = failures
                    ? "Map tiles are offline - station markers still work"
                    : "Loading map...";
            g.setFont(UiTheme.font(11, false));
            g.setColor(UiTheme.alpha(UiTheme.MUTED, 180));
            int textWidth = g.getFontMetrics().stringWidth(note);
            g.drawString(note, (width - textWidth) / 2, height / 2 + 70);
        }
    }

    private void paintRadius(Graphics2D g) {
        if (radiusKm >= 999) {
            return;
        }
        int userX = screenX(UiTheme.USER_LNG);
        int userY = screenY(UiTheme.USER_LAT);
        double metersPerPixel = 156543.03392
                * Math.cos(Math.toRadians(centerLatitude())) / Math.pow(2, zoom);
        int radiusPixels = (int) Math.round(radiusKm * 1000.0 / metersPerPixel);
        if (radiusPixels < 6) {
            return;
        }
        g.setColor(UiTheme.alpha(UiTheme.BLUE, 16));
        g.fillOval(userX - radiusPixels, userY - radiusPixels,
                radiusPixels * 2, radiusPixels * 2);
        g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                1f, new float[]{6f, 8f}, 0f));
        g.setColor(UiTheme.alpha(UiTheme.BLUE, 170));
        g.drawOval(userX - radiusPixels, userY - radiusPixels,
                radiusPixels * 2, radiusPixels * 2);
    }

    private void paintMarkers(Graphics2D g) {
        GasStation hoverCopy = hovered;
        for (GasStation station : stations) {
            if (station != hoverCopy) {
                paintMarker(g, station, false);
            }
        }
        if (hoverCopy != null) {
            paintMarker(g, hoverCopy, true);
        }
    }

    private void paintMarker(Graphics2D g, GasStation station, boolean isHovered) {
        int x = screenX(station.getLongitude());
        int y = screenY(station.getLatitude());
        if (x < -60 || x > getWidth() + 60 || y < -60 || y > getHeight() + 60) {
            return;
        }
        Fuel fuel = displayFuel(station);
        Color brand = UiTheme.hex(station.getBrandColor());
        int radius = isHovered ? 19 : 16;

        if (isHovered) {
            g.setColor(UiTheme.alpha(brand, 55));
            g.fillOval(x - radius - 8, y - radius - 8, (radius + 8) * 2, (radius + 8) * 2);
        }

        g.setColor(UiTheme.alpha(Color.BLACK, 85));
        g.fillOval(x - radius + 1, y - radius + 4, radius * 2, radius * 2);
        g.setColor(brand);
        g.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        g.setColor(isHovered ? UiTheme.TEXT : UiTheme.alpha(UiTheme.TEXT, 225));
        g.setStroke(new BasicStroke(isHovered ? 2.4f : 2f));
        g.drawOval(x - radius, y - radius, radius * 2, radius * 2);

        String price = fuel == null ? "P" : "P" + Math.round(fuel.getPricePerLiter());
        g.setFont(UiTheme.font(9, true));
        g.setColor(isDark(brand) ? UiTheme.BG : UiTheme.TEXT);
        int priceWidth = g.getFontMetrics().stringWidth(price);
        g.drawString(price, x - priceWidth / 2, y + 3);

        String label = fuel == null ? "Fuel" : FuelTypes.label(fuel.getTypeKey()).split(" ")[0];
        g.setFont(UiTheme.font(8, true));
        int labelWidth = g.getFontMetrics().stringWidth(label) + 12;
        int labelY = y + radius + 4;
        g.setColor(UiTheme.alpha(UiTheme.BG, 235));
        g.fillRoundRect(x - labelWidth / 2, labelY, labelWidth, 15, 7, 7);
        g.setColor(UiTheme.alpha(brand, 235));
        g.setStroke(new BasicStroke(1f));
        g.drawRoundRect(x - labelWidth / 2, labelY, labelWidth, 15, 7, 7);
        g.setColor(UiTheme.TEXT);
        g.drawString(label, x - g.getFontMetrics().stringWidth(label) / 2, labelY + 11);
    }

    private Fuel displayFuel(GasStation station) {
        if (activeFuel != null) {
            Fuel selected = station.findFuel(activeFuel);
            if (selected != null) {
                return selected;
            }
        }
        Fuel diesel = station.findFuel("diesel");
        return diesel != null ? diesel : station.getCheapestFuel();
    }

    private void paintUserLocation(Graphics2D g) {
        int x = screenX(UiTheme.USER_LNG);
        int y = screenY(UiTheme.USER_LAT);
        g.setColor(UiTheme.alpha(UiTheme.BLUE, 35));
        g.fill(new Ellipse2D.Double(x - 15, y - 15, 30, 30));
        g.setColor(UiTheme.alpha(UiTheme.BLUE, 80));
        g.fill(new Ellipse2D.Double(x - 10, y - 10, 20, 20));
        g.setColor(UiTheme.BLUE);
        g.fill(new Ellipse2D.Double(x - 6.5, y - 6.5, 13, 13));
        g.setColor(UiTheme.TEXT);
        g.setStroke(new BasicStroke(2.4f));
        g.draw(new Ellipse2D.Double(x - 6.5, y - 6.5, 13, 13));
    }

    private void paintInfoCard(Graphics2D g) {
        int x = 16;
        int y = 16;
        int width = 292;
        int height = 54;
        g.setColor(UiTheme.alpha(UiTheme.CARD, 235));
        g.fill(new RoundRectangle2D.Double(x, y, width, height, 14, 14));
        g.setColor(UiTheme.alpha(UiTheme.PANEL, 225));
        g.draw(new RoundRectangle2D.Double(x, y, width, height, 14, 14));
        g.setColor(UiTheme.TEXT);
        g.setFont(UiTheme.font(12, true));
        g.drawString(FuelWiseManager.CITY_NAME, x + 14, y + 22);
        g.setColor(UiTheme.MUTED);
        g.setFont(UiTheme.font(9, false));
        g.drawString("Drag to move  ·  Scroll to zoom  ·  Click a station", x + 14, y + 39);
    }

    private void paintLegend(Graphics2D g) {
        String[] names = {"Shell", "Petron", "Caltex", "Phoenix", "SEAOIL", "Total", "Independent"};
        String[] colors = {"#FBCE07", "#E31837", "#0055A5", "#F36F21", "#00A651", "#DA291C", "#6B7280"};
        int height = 26 + names.length * 17;
        int y = getHeight() - height - 16;
        g.setColor(UiTheme.alpha(UiTheme.CARD, 230));
        g.fill(new RoundRectangle2D.Double(16, y, 140, height, 12, 12));
        g.setColor(UiTheme.alpha(UiTheme.PANEL, 210));
        g.draw(new RoundRectangle2D.Double(16, y, 140, height, 12, 12));
        g.setFont(UiTheme.font(9, true));
        g.setColor(UiTheme.MUTED);
        g.drawString("BRAND COLORS", 28, y + 18);
        g.setFont(UiTheme.font(9, false));
        for (int i = 0; i < names.length; i++) {
            int dotY = y + 30 + i * 17;
            g.setColor(UiTheme.hex(colors[i]));
            g.fill(new Ellipse2D.Double(28, dotY - 4, 8, 8));
            g.setColor(UiTheme.MUTED);
            g.drawString(names[i], 42, dotY + 3);
        }
    }

    private void paintAttribution(Graphics2D g) {
        String text = "© Esri, HERE, Garmin, OpenStreetMap contributors";
        g.setFont(UiTheme.font(8, false));
        g.setColor(UiTheme.alpha(UiTheme.MUTED, 210));
        int width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, getWidth() - width - 10, getHeight() - 9);
    }

    private void loadTiles() {
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        int z = zoom;
        int count = 1 << z;
        int minTileX = (int) Math.floor((centerX - width / 2.0) / TILE_SIZE);
        int maxTileX = (int) Math.floor((centerX + width / 2.0) / TILE_SIZE);
        int minTileY = (int) Math.floor((centerY - height / 2.0) / TILE_SIZE);
        int maxTileY = (int) Math.floor((centerY + height / 2.0) / TILE_SIZE);
        for (int tileX = Math.max(0, minTileX); tileX <= Math.min(count - 1, maxTileX); tileX++) {
            for (int tileY = Math.max(0, minTileY); tileY <= Math.min(count - 1, maxTileY); tileY++) {
                String key = z + "/" + tileX + "/" + tileY;
                if ((baseTiles.containsKey(key) && labelTiles.containsKey(key))
                        || loading.contains(key) || failed.contains(key)) {
                    continue;
                }
                loading.add(key);
                final int fetchX = tileX;
                final int fetchY = tileY;
                pool.submit(() -> {
                    try {
                        Image base = fetchTile("Canvas/World_Dark_Gray_Base", z, fetchX, fetchY);
                        Image labels = fetchTile("Canvas/World_Dark_Gray_Reference", z, fetchX, fetchY);
                        if (base != null) {
                            baseTiles.put(key, base);
                        }
                        if (labels != null) {
                            labelTiles.put(key, labels);
                        }
                        if (base == null && labels == null) {
                            failed.add(key);
                        }
                    } catch (RuntimeException exception) {
                        failed.add(key);
                    } finally {
                        loading.remove(key);
                    }
                    SwingUtilities.invokeLater(TileMapPanel.this::repaint);
                });
            }
        }
    }

    private Image fetchTile(String layer, int z, int x, int y) {
        return readImage("https://server.arcgisonline.com/ArcGIS/rest/services/"
                + layer + "/MapServer/tile/" + z + "/" + y + "/" + x);
    }

    private Image readImage(String address) {
        try {
            URLConnection connection = URI.create(address).toURL().openConnection();
            connection.setRequestProperty("User-Agent",
                    "FuelWiseDesktop/1.1 (Java Swing; Batangas City fuel comparison)");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(7000);
            connection.setUseCaches(true);
            try (InputStream stream = connection.getInputStream()) {
                return ImageIO.read(stream);
            }
        } catch (Exception exception) {
            return null;
        }
    }

    private static boolean isDark(Color color) {
        double luminance = 0.299 * color.getRed() + 0.587 * color.getGreen()
                + 0.114 * color.getBlue();
        return luminance > 165;
    }

    private static double longitudeToWorldX(double longitude, int z) {
        return (longitude + 180.0) / 360.0 * TILE_SIZE * Math.pow(2, z);
    }

    private static double latitudeToWorldY(double latitude, int z) {
        double radians = Math.toRadians(Math.max(-85.05112878, Math.min(85.05112878, latitude)));
        double mercator = Math.log(Math.tan(radians) + 1.0 / Math.cos(radians));
        return (0.5 - mercator / (2.0 * Math.PI)) * TILE_SIZE * Math.pow(2, z);
    }

    private static double longitudeAt(double worldX, int z) {
        return worldX / (TILE_SIZE * Math.pow(2, z)) * 360.0 - 180.0;
    }

    private static double latitudeAt(double worldY, int z) {
        double n = Math.PI - 2.0 * Math.PI * worldY / (TILE_SIZE * Math.pow(2, z));
        return Math.toDegrees(Math.atan(Math.sinh(n)));
    }
}
