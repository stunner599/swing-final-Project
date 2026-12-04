package components;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;

/** Colorful welcome surface with subtle floating shapes for the POS dashboard. */
public class AnimatedHeroPanel extends JPanel {
    private float phase;
    private Timer animationTimer;

    public AnimatedHeroPanel() {
        this(new BorderLayout());
    }

    public AnimatedHeroPanel(java.awt.LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        g2.setPaint(new GradientPaint(0, 0, new Color(48, 82, 194),
                width, height, new Color(27, 177, 171)));
        g2.fillRoundRect(0, 0, width, height - 4, 24, 24);

        float x = width * 0.78f + (float) Math.sin(phase) * 18f;
        float y = height * 0.55f + (float) Math.cos(phase * 0.8f) * 10f;

        g2.setComposite(AlphaComposite.SrcOver.derive(0.13f));
        g2.setColor(Color.WHITE);
        g2.fill(new Ellipse2D.Float(x - 63, y - 63, 126, 126));
        g2.setComposite(AlphaComposite.SrcOver.derive(0.20f));
        g2.setColor(new Color(255, 201, 122));
        g2.fill(new Ellipse2D.Float(x + 55, y - 68, 30, 30));
        g2.setComposite(AlphaComposite.SrcOver.derive(0.24f));
        g2.setColor(new Color(195, 246, 232));
        g2.fill(new Ellipse2D.Float(x - 112, y + 54, 18, 18));
        g2.setComposite(AlphaComposite.SrcOver);
        g2.dispose();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (animationTimer == null) {
            animationTimer = new Timer(35, event -> {
                phase += 0.035f;
                if (phase > Math.PI * 2) {
                    phase = 0;
                }
                repaint();
            });
        }
        animationTimer.start();
    }

    @Override
    public void removeNotify() {
        if (animationTimer != null) {
            animationTimer.stop();
        }
        super.removeNotify();
    }
}
