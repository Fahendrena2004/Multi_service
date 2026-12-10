package com.multiservice.printmanager.views;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Input field helpers: placeholder text, focus/error border states, and real-time DocumentFilters.
 */
public final class FieldHelper {
    private static final Color BORDER_NORMAL = new Color(203, 213, 225);
    private static final Color BORDER_FOCUS = new Color(37, 99, 235);
    private static final Color BORDER_ERROR = new Color(220, 38, 38);
    private static final Color PLACEHOLDER_COLOR = new Color(148, 163, 184);

    private FieldHelper() { }

    public static class PlaceholderTextField extends JTextField {
        private String placeholder;
        private boolean errorState;

        public PlaceholderTextField(String placeholder) {
            this("", placeholder, 0);
        }

        public PlaceholderTextField(String text, String placeholder, int columns) {
            super(text, columns);
            this.placeholder = placeholder;
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            updateBorder(false);
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { updateBorder(true); repaint(); }
                @Override public void focusLost(FocusEvent e) { updateBorder(false); repaint(); }
            });
        }

        public void setPlaceholder(String placeholder) {
            this.placeholder = placeholder;
            repaint();
        }

        public void setError(boolean error) {
            this.errorState = error;
            updateBorder(isFocusOwner());
        }

        private void updateBorder(boolean focused) {
            Color lineColor = errorState ? BORDER_ERROR : (focused ? BORDER_FOCUS : BORDER_NORMAL);
            int thickness = (errorState || focused) ? 2 : 1;
            int padV = thickness == 2 ? 4 : 5;
            int padH = thickness == 2 ? 9 : 10;
            Border outer = BorderFactory.createLineBorder(lineColor, thickness);
            Border inner = BorderFactory.createEmptyBorder(padV, padH, padV, padH);
            setBorder(BorderFactory.createCompoundBorder(outer, inner));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (placeholder != null && !placeholder.isEmpty() && getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(PLACEHOLDER_COLOR);
                g2.setFont(getFont());
                Insets insets = getInsets();
                int y = (getHeight() - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent();
                g2.drawString(placeholder, insets.left, y);
                g2.dispose();
            }
        }
    }

    /** Restricts a text field to ASCII digits (0-9) up to maxLength characters. */
    public static void installDigitsOnlyFilter(JTextField field, final int maxLength) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                replace(fb, offset, 0, string, attr);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text == null) {
                    super.replace(fb, offset, length, null, attrs);
                    return;
                }
                String digits = text.replaceAll("[^0-9]", "");
                int currentLen = fb.getDocument().getLength();
                int allowed = maxLength - (currentLen - length);
                if (allowed <= 0) {
                    return;
                }
                if (digits.length() > allowed) {
                    digits = digits.substring(0, allowed);
                }
                if (!digits.isEmpty() || length > 0) {
                    super.replace(fb, offset, length, digits, attrs);
                }
            }
        });
    }

    /** Restricts a text field to at most maxLength characters. */
    public static void installMaxLengthFilter(JTextField field, final int maxLength) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                replace(fb, offset, 0, string, attr);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text == null) {
                    super.replace(fb, offset, length, null, attrs);
                    return;
                }
                int currentLen = fb.getDocument().getLength();
                int allowed = maxLength - (currentLen - length);
                if (allowed <= 0) {
                    return;
                }
                String clipped = text.length() > allowed ? text.substring(0, allowed) : text;
                super.replace(fb, offset, length, clipped, attrs);
            }
        });
    }
}
