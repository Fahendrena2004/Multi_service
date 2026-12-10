package com.multiservice.printmanager.views;

import com.multiservice.printmanager.views.StyledButton.Variant;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Non-modal desktop calculator matching the MultiService visual theme.
 */
public class CalculatorDialog extends JDialog {
    private static final Color CANVAS_BG = new Color(241, 245, 249);
    private static final Color DISPLAY_BG = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(148, 163, 184);

    private final JLabel expressionLabel = new JLabel(" ");
    private final JLabel displayLabel = new JLabel("0");
    private final JLabel feedbackLabel = new JLabel(" ");

    private BigDecimal storedValue = BigDecimal.ZERO;
    private String pendingOp = null;
    private boolean startNewInput = true;
    private boolean hasError = false;

    public CalculatorDialog(JFrame owner) {
        super(owner, "Calculatrice — MultiService", false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        setSize(330, 460);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(CANVAS_BG);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        root.add(buildDisplay(), BorderLayout.NORTH);
        root.add(buildKeypad(), BorderLayout.CENTER);
        root.add(buildBottomBar(), BorderLayout.SOUTH);

        setContentPane(root);
        setupKeyboardSupport();
    }

    private JPanel buildDisplay() {
        RoundedPanel display = new RoundedPanel(DISPLAY_BG, new Color(30, 41, 59), 12);
        display.setLayout(new BorderLayout(0, 6));
        display.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        expressionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        expressionLabel.setForeground(TEXT_MUTED);
        expressionLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        displayLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        displayLabel.setForeground(Color.WHITE);
        displayLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        display.add(expressionLabel, BorderLayout.NORTH);
        display.add(displayLabel, BorderLayout.CENTER);
        return display;
    }

    private JPanel buildKeypad() {
        JPanel grid = new JPanel(new GridLayout(5, 4, 8, 8));
        grid.setOpaque(false);

        String[][] keys = {
            {"C", "⌫", "%", "÷"},
            {"7", "8", "9", "×"},
            {"4", "5", "6", "−"},
            {"1", "2", "3", "+"},
            {"±", "0", ".", "="}
        };

        for (String[] row : keys) {
            for (String key : row) {
                Variant variant = Variant.SECONDARY;
                if ("=".equals(key)) {
                    variant = Variant.PRIMARY;
                } else if ("÷×−+%".contains(key)) {
                    variant = Variant.HEADER_SUBTLE;
                }
                StyledButton btn = new StyledButton(key, variant, 10);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
                btn.setPreferredSize(new Dimension(64, 48));
                btn.setFocusable(false);
                btn.addActionListener(e -> handleKey(key));
                grid.add(btn);
            }
        }
        return grid;
    }

    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setOpaque(false);

        feedbackLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        feedbackLabel.setForeground(new Color(5, 150, 105));

        StyledButton copyBtn = new StyledButton("Copier le résultat", Variant.SECONDARY, 8);
        copyBtn.setFocusable(false);
        copyBtn.addActionListener(e -> {
            String value = displayLabel.getText();
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(value), null);
            feedbackLabel.setText("Copié : " + value);
        });

        bar.add(feedbackLabel, BorderLayout.CENTER);
        bar.add(copyBtn, BorderLayout.EAST);
        return bar;
    }

    private void setupKeyboardSupport() {
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (c >= '0' && c <= '9') {
                    handleKey(String.valueOf(c));
                } else if (c == '.' || c == ',') {
                    handleKey(".");
                } else if (c == '+') {
                    handleKey("+");
                } else if (c == '-') {
                    handleKey("−");
                } else if (c == '*') {
                    handleKey("×");
                } else if (c == '/') {
                    handleKey("÷");
                } else if (c == '%') {
                    handleKey("%");
                } else if (c == '\n' || c == '=') {
                    handleKey("=");
                }
            }

            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                    handleKey("⌫");
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    dispose();
                } else if (e.getKeyCode() == KeyEvent.VK_DELETE) {
                    handleKey("C");
                }
            }
        });
    }

    private void handleKey(String key) {
        feedbackLabel.setText(" ");
        if ("C".equals(key)) {
            storedValue = BigDecimal.ZERO;
            pendingOp = null;
            startNewInput = true;
            hasError = false;
            expressionLabel.setText(" ");
            displayLabel.setText("0");
            return;
        }
        if (hasError) {
            return;
        }
        if (key.length() == 1 && Character.isDigit(key.charAt(0))) {
            if (startNewInput || "0".equals(displayLabel.getText())) {
                displayLabel.setText(key);
                startNewInput = false;
            } else if (displayLabel.getText().length() < 16) {
                displayLabel.setText(displayLabel.getText() + key);
            }
            return;
        }
        if (".".equals(key)) {
            if (startNewInput) {
                displayLabel.setText("0.");
                startNewInput = false;
            } else if (!displayLabel.getText().contains(".")) {
                displayLabel.setText(displayLabel.getText() + ".");
            }
            return;
        }
        if ("⌫".equals(key)) {
            if (!startNewInput) {
                String txt = displayLabel.getText();
                displayLabel.setText(txt.length() <= 1 ? "0" : txt.substring(0, txt.length() - 1));
            }
            return;
        }
        if ("±".equals(key)) {
            BigDecimal current = parseCurrent();
            displayLabel.setText(formatNumber(current.negate()));
            return;
        }
        if ("%".equals(key)) {
            BigDecimal current = parseCurrent();
            BigDecimal pct = current.divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_UP);
            displayLabel.setText(formatNumber(pct));
            startNewInput = true;
            return;
        }
        if ("=".equals(key)) {
            if (pendingOp != null) {
                BigDecimal right = parseCurrent();
                BigDecimal result = compute(storedValue, right, pendingOp);
                if (!hasError) {
                    expressionLabel.setText(formatNumber(storedValue) + " " + pendingOp + " " + formatNumber(right) + " =");
                    displayLabel.setText(formatNumber(result));
                    storedValue = result;
                    pendingOp = null;
                    startNewInput = true;
                }
            }
            return;
        }
        // Operator (+, −, ×, ÷)
        BigDecimal current = parseCurrent();
        if (pendingOp != null && !startNewInput) {
            storedValue = compute(storedValue, current, pendingOp);
            if (hasError) {
                return;
            }
            displayLabel.setText(formatNumber(storedValue));
        } else {
            storedValue = current;
        }
        pendingOp = key;
        expressionLabel.setText(formatNumber(storedValue) + " " + pendingOp);
        startNewInput = true;
    }

    private BigDecimal parseCurrent() {
        try {
            return new BigDecimal(displayLabel.getText());
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }

    private BigDecimal compute(BigDecimal left, BigDecimal right, String op) {
        switch (op) {
            case "+":
                return left.add(right);
            case "−":
                return left.subtract(right);
            case "×":
                return left.multiply(right);
            case "÷":
                if (right.compareTo(BigDecimal.ZERO) == 0) {
                    hasError = true;
                    expressionLabel.setText("Division par zéro");
                    displayLabel.setText("Erreur");
                    return BigDecimal.ZERO;
                }
                return left.divide(right, 8, RoundingMode.HALF_UP);
            default:
                return right;
        }
    }

    private String formatNumber(BigDecimal val) {
        BigDecimal stripped = val.stripTrailingZeros();
        if (stripped.compareTo(BigDecimal.ZERO) == 0) {
            return "0";
        }
        return stripped.toPlainString();
    }
}
