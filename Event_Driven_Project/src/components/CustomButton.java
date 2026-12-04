package components;

import javax.swing.JButton;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Reusable rounded button with animated hover and keyboard-focus states. */
public class CustomButton extends JButton {
    private final Color baseColor;
    private float hoverAmount;
    private Timer hoverTimer;

    public CustomButton(String text) {
        this(text, new Color(43, 104, 196));
    }

    public CustomButton(String text, Color color) {
        super(text);
        this.baseColor = color;
        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setForeground(Color.WHITE);
        setContentAreaFilled(false);
        setOpaque(false);
        setFocusPainted(false);
        setBorder(new EmptyBorder(11, 18, 11, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        getAccessibleContext().setAccessibleName(text);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                animateHover(1f);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                animateHover(0f);
            }
        });
    }

    private void animateHover(float target) {
        if (hoverTimer != null && hoverTimer.isRunning()) {
            hoverTimer.stop();
        }
        hoverTimer = new Timer(15, event -> {
            float difference = target - hoverAmount;
            if (Math.abs(difference) < 0.08f) {
                hoverAmount = target;
                hoverTimer.stop();
            } else {
                hoverAmount += difference * 0.32f;
            }
            repaint();
        });
        hoverTimer.start();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color hoverColor = blend(baseColor, Color.WHITE, 0.16f);
        Color fill = blend(baseColor, hoverColor, hoverAmount);
        if (getModel().isPressed()) {
            fill = fill.darker();
        }
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
        if (hasFocus()) {
            g2.setColor(new Color(255, 255, 255, 190));
            g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 13, 13);
        }
        g2.dispose();
        super.paintComponent(graphics);
    }

    private Color blend(Color start, Color end, float amount) {
        float progress = Math.max(0f, Math.min(1f, amount));
        int red = (int) (start.getRed() + (end.getRed() - start.getRed()) * progress);
        int green = (int) (start.getGreen() + (end.getGreen() - start.getGreen()) * progress);
        int blue = (int) (start.getBlue() + (end.getBlue() - start.getBlue()) * progress);
        return new Color(red, green, blue);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension size = super.getPreferredSize();
        return new Dimension(Math.max(size.width, 116), Math.max(size.height, 42));
    }

    public Color getBaseColor() {
        return baseColor;
    }
}
