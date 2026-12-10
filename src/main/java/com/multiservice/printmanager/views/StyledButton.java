package com.multiservice.printmanager.views;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/**
 * Custom-painted button that works consistently across Look & Feels (including Windows L&F)
 * with rounded corners, hover/pressed/disabled states, and accessible contrast.
 */
public class StyledButton extends JButton {
    public enum Variant {
        PRIMARY,
        SECONDARY,
        HEADER_SUBTLE,
        HEADER_ACCENT
    }

    private final int arc;
    private Color normalBg;
    private Color hoverBg;
    private Color pressedBg;
    private Color disabledBg;
    private Color normalFg;
    private Color disabledFg;
    private Color borderColor;
    private Color hoverBorderColor;
    private boolean hovered;
    private boolean pressed;

    public StyledButton(String text, Variant variant) {
        this(text, variant, 8);
    }

    public StyledButton(String text, Variant variant, int arc) {
        super(text);
        this.arc = arc;
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        applyVariant(variant);

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hovered = false; pressed = false; repaint(); }
            @Override public void mousePressed(MouseEvent e) { if (isEnabled()) { pressed = true; repaint(); } }
            @Override public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
        });
    }

    public void applyVariant(Variant variant) {
        switch (variant) {
            case PRIMARY:
                normalBg = new Color(37, 99, 235);
                hoverBg = new Color(29, 78, 216);
                pressedBg = new Color(30, 64, 175);
                disabledBg = new Color(203, 213, 225);
                normalFg = Color.WHITE;
                disabledFg = new Color(100, 116, 139);
                borderColor = null;
                hoverBorderColor = null;
                setFont(uiFont(Font.BOLD, 13));
                setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
                break;
            case SECONDARY:
                normalBg = Color.WHITE;
                hoverBg = new Color(241, 245, 249);
                pressedBg = new Color(226, 232, 240);
                disabledBg = new Color(248, 250, 252);
                normalFg = new Color(30, 41, 59);
                disabledFg = new Color(148, 163, 184);
                borderColor = new Color(203, 213, 225);
                hoverBorderColor = new Color(148, 163, 184);
                setFont(uiFont(Font.BOLD, 12));
                setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
                break;
            case HEADER_SUBTLE:
                normalBg = new Color(30, 41, 59);
                hoverBg = new Color(51, 65, 85);
                pressedBg = new Color(71, 85, 105);
                disabledBg = new Color(30, 41, 59);
                normalFg = new Color(241, 245, 249);
                disabledFg = new Color(148, 163, 184);
                borderColor = new Color(71, 85, 105);
                hoverBorderColor = new Color(100, 116, 139);
                setFont(uiFont(Font.PLAIN, 13));
                setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
                break;
            case HEADER_ACCENT:
                normalBg = new Color(37, 99, 235);
                hoverBg = new Color(59, 130, 246);
                pressedBg = new Color(29, 78, 216);
                disabledBg = new Color(51, 65, 85);
                normalFg = Color.WHITE;
                disabledFg = new Color(148, 163, 184);
                borderColor = new Color(96, 165, 250);
                hoverBorderColor = new Color(147, 197, 253);
                setFont(uiFont(Font.BOLD, 13));
                setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
                break;
        }
        setForeground(normalFg);
        repaint();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setCursor(enabled ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        Color bg;
        if (!isEnabled()) {
            bg = disabledBg;
        } else if (pressed) {
            bg = pressedBg;
        } else if (hovered) {
            bg = hoverBg;
        } else {
            bg = normalBg;
        }

        g2.setColor(bg);
        g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);

        Color activeBorder = (hovered && hoverBorderColor != null) ? hoverBorderColor : borderColor;
        if (activeBorder != null) {
            g2.setColor(activeBorder);
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
        }

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        String text = getText() == null ? "" : getText();
        Insets insets = getInsets();
        int availW = w - insets.left - insets.right;
        int textX = insets.left + Math.max(0, (availW - fm.stringWidth(text)) / 2);
        int textY = (h - fm.getHeight()) / 2 + fm.getAscent();

        g2.setColor(isEnabled() ? normalFg : disabledFg);
        g2.drawString(text, textX, textY);

        g2.dispose();
    }

    static Font uiFont(int style, int size) {
        return new Font("Segoe UI", style, size);
    }
}
