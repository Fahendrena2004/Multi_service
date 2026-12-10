package com.multiservice.printmanager.views;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

/**
 * Card container with antialiased rounded corners, subtle border, and optional top accent bar.
 */
public class RoundedPanel extends JPanel {
    private final int arc;
    private final Color borderColor;
    private final Color accentColor;

    public RoundedPanel(Color background, Color borderColor, int arc) {
        this(background, borderColor, arc, null);
    }

    public RoundedPanel(Color background, Color borderColor, int arc, Color accentColor) {
        this.arc = arc;
        this.borderColor = borderColor;
        this.accentColor = accentColor;
        setOpaque(false);
        setBackground(background);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        Shape cardShape = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, arc, arc);
        g2.setColor(getBackground());
        g2.fill(cardShape);

        if (accentColor != null) {
            Shape oldClip = g2.getClip();
            g2.setClip(cardShape);
            g2.setColor(accentColor);
            g2.fillRect(0, 0, w, 4);
            g2.setClip(oldClip);
        }

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.draw(cardShape);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
