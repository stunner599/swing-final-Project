package components;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/** Rounded surface used to group related POS controls and information. */
public class RoundedPanel extends JPanel {
    private final int cornerRadius;

    public RoundedPanel(LayoutManager layout, Color background, int cornerRadius) {
        super(layout);
        this.cornerRadius = cornerRadius;
        setBackground(background);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(24, 42, 66, 14));
        g2.fillRoundRect(0, 3, getWidth(), getHeight() - 3, cornerRadius, cornerRadius);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight() - 4, cornerRadius, cornerRadius);
        g2.dispose();
        super.paintComponent(graphics);
    }
}
