package fuelwise;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import javax.swing.JPanel;

/** Small hand-drawn chart (line, bars, horizontal bars, donut) in the dark theme. */
public class ChartPanel extends JPanel {
    public static final int LINE = 0;
    public static final int BAR = 1;
    public static final int BAR_H = 2;
    public static final int PIE = 3;

    private final int kind;
    private final ArrayList<String> labels;
    private final ArrayList<Double> values;
    private final Color accent;
    private final String unit;

    public ChartPanel(int kind, ArrayList<String> labels, ArrayList<Double> values,
                      Color accent, String unit) {
        this.kind = kind;
        this.labels = labels;
        this.values = values;
        this.accent = accent;
        this.unit = unit;
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(400, 200));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setFont(UiTheme.font(9, false));
        int width = getWidth();
        int height = getHeight();
        if (values.isEmpty() || width < 40 || height < 40) {
            g.setColor(UiTheme.MUTED);
            g.drawString("No data yet", width / 2 - 28, height / 2);
            g.dispose();
            return;
        }
        if (kind == PIE) {
            paintPie(g, width, height);
        } else if (kind == BAR_H) {
            paintHorizontalBars(g, width, height);
        } else {
            paintAxesChart(g, width, height);
        }
        g.dispose();
    }

    private double maxValue() {
        double max = 0;
        for (Double value : values) {
            if (value != null && value > max) {
                max = value;
            }
        }
        return max <= 0 ? 1 : max;
    }

    private void paintAxesChart(Graphics2D g, int width, int height) {
        int left = 42;
        int right = 14;
        int top = 14;
        int bottom = 26;
        int plotWidth = Math.max(10, width - left - right);
        int plotHeight = Math.max(10, height - top - bottom);
        double max = maxValue() * 1.15;

        for (int i = 0; i <= 4; i++) {
            int y = top + plotHeight * i / 4;
            g.setColor(UiTheme.alpha(UiTheme.PANEL, 150));
            g.drawLine(left, y, left + plotWidth, y);
            g.setColor(UiTheme.MUTED);
            String text = UiTheme.decimal(max * (4 - i) / 4, 1);
            g.drawString(text, 6, y + 3);
        }

        g.setColor(UiTheme.MUTED);
        int count = values.size();
        double step = count > 1 ? plotWidth / (double) (count - 1) : plotWidth;
        FontMetrics metrics = g.getFontMetrics();
        int lastEnd = -100;
        for (int i = 0; i < count; i++) {
            String text = labels.size() > i ? labels.get(i) : String.valueOf(i + 1);
            int x = count > 1 ? (int) Math.round(left + i * step) : left + plotWidth / 2;
            int textWidth = metrics.stringWidth(text);
            int drawX = x - textWidth / 2;
            if (drawX > lastEnd + 6 || count <= 4) {
                g.drawString(text, drawX, height - 8);
                lastEnd = drawX + textWidth;
            }
        }

        if (kind == LINE) {
            Path2D line = new Path2D.Double();
            Path2D area = new Path2D.Double();
            ArrayList<int[]> points = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                double value = values.get(i) == null ? 0 : values.get(i);
                int x = count > 1 ? (int) Math.round(left + i * step) : left + plotWidth / 2;
                int y = (int) Math.round(top + plotHeight - (value / max) * plotHeight);
                points.add(new int[]{x, y});
                if (i == 0) {
                    line.moveTo(x, y);
                    area.moveTo(x, top + plotHeight);
                    area.lineTo(x, y);
                } else {
                    line.lineTo(x, y);
                    area.lineTo(x, y);
                }
            }
            int[] lastPoint = points.get(points.size() - 1);
            area.lineTo(lastPoint[0], top + plotHeight);
            area.closePath();
            g.setColor(UiTheme.alpha(accent, 40));
            g.fill(area);
            g.setColor(accent);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(line);
            for (int[] point : points) {
                g.fillOval(point[0] - 3, point[1] - 3, 6, 6);
            }
        } else {
            double barWidth = Math.min(52, (plotWidth / (double) count) * 0.55);
            for (int i = 0; i < count; i++) {
                double value = values.get(i) == null ? 0 : values.get(i);
                int x = count > 1 ? (int) Math.round(left + i * step) : left + plotWidth / 2;
                int barHeight = (int) Math.round((value / max) * plotHeight);
                int barX = (int) Math.round(x - barWidth / 2);
                int barY = top + plotHeight - barHeight;
                g.setColor(UiTheme.alpha(UiTheme.PANEL, 120));
                g.fill(new RoundRectangle2D.Double(barX, top, barWidth, plotHeight, 6, 6));
                g.setColor(accent);
                g.fill(new RoundRectangle2D.Double(barX, barY, barWidth, Math.max(3, barHeight), 6, 6));
            }
        }
    }

    private void paintHorizontalBars(Graphics2D g, int width, int height) {
        int labelWidth = Math.min(160, Math.max(90, width / 3));
        int rightPad = 36;
        int trackWidth = Math.max(20, width - labelWidth - rightPad);
        int rowHeight = Math.max(20, height / values.size());
        double max = maxValue();
        for (int i = 0; i < values.size(); i++) {
            String text = labels.size() > i ? labels.get(i) : "";
            if (text.length() > 20) {
                text = text.substring(0, 19) + "…";
            }
            int centerY = i * rowHeight + rowHeight / 2;
            g.setColor(UiTheme.MUTED);
            g.drawString(text, 2, centerY + 3);
            g.setColor(UiTheme.alpha(UiTheme.PANEL, 150));
            g.fill(new RoundRectangle2D.Double(labelWidth, centerY - 6, trackWidth, 12, 8, 8));
            double value = values.get(i) == null ? 0 : values.get(i);
            int barWidth = (int) Math.round(trackWidth * (value / max));
            g.setColor(accent);
            g.fill(new RoundRectangle2D.Double(labelWidth, centerY - 6, Math.max(4, barWidth), 12, 8, 8));
            String count = unit == null ? UiTheme.decimal(value, 0) : UiTheme.decimal(value, 0) + unit;
            g.setColor(UiTheme.TEXT);
            g.drawString(count, labelWidth + trackWidth + 6, centerY + 3);
        }
    }

    private void paintPie(Graphics2D g, int width, int height) {
        double total = 0;
        for (Double value : values) {
            total += value == null ? 0 : value;
        }
        if (total <= 0) {
            return;
        }
        int size = Math.min(width, height) - 12;
        int x = (width - size) / 2;
        int y = (height - size) / 2;
        double start = 90;
        for (int i = 0; i < values.size(); i++) {
            double value = values.get(i) == null ? 0 : values.get(i);
            double angle = 360 * (value / total);
            g.setColor(UiTheme.CHART_COLORS[i % UiTheme.CHART_COLORS.length]);
            g.fillArc(x, y, size, size, (int) Math.round(start), (int) -Math.round(angle) - 1);
            start -= angle;
        }
        int hole = (int) (size * 0.56);
        g.setColor(UiTheme.CARD);
        g.fillOval(x + (size - hole) / 2, y + (size - hole) / 2, hole, hole);
        g.setColor(UiTheme.MUTED);
        g.setFont(UiTheme.font(9, true));
        String text = "Fuel mix";
        int textWidth = g.getFontMetrics().stringWidth(text);
        g.drawString(text, width / 2 - textWidth / 2, height / 2 + 3);
    }
}
