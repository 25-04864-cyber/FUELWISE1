package fuelwise;

import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Hosts the screen cards and fades/slides each newly opened page in. */
public class ScreenRevealPanel extends JPanel {
    private float progress = 1f;
    private final Timer animator;

    public ScreenRevealPanel(LayoutManager layout) {
        super(layout);
        setOpaque(true);
        setBackground(UiTheme.BG);
        animator = new Timer(14, event -> {
            progress = Math.min(1f, progress + 0.075f);
            repaint();
            if (progress >= 1f) {
                ((Timer) event.getSource()).stop();
            }
        });
    }

    public void reveal() {
        progress = 0f;
        animator.restart();
    }

    @Override
    protected void paintChildren(Graphics graphics) {
        if (progress >= 1f) {
            super.paintChildren(graphics);
            return;
        }
        float eased = 1f - (float) Math.pow(1f - progress, 3);
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setComposite(AlphaComposite.SrcOver.derive(Math.min(1f, eased * 1.35f)));
        g2.translate(0, Math.round((1f - eased) * 18f));
        super.paintChildren(g2);
        g2.dispose();
    }
}
