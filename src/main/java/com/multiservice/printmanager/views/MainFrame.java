package com.multiservice.printmanager.views;

import com.multiservice.printmanager.database.DatabaseManager;
import com.multiservice.printmanager.models.AnalysisResult;
import com.multiservice.printmanager.models.DocumentAnalysis;
import com.multiservice.printmanager.models.PriceSettings;
import com.multiservice.printmanager.services.DocumentService;
import com.multiservice.printmanager.services.PriceService;
import com.multiservice.printmanager.services.StorageErrorHelper;
import com.multiservice.printmanager.views.FieldHelper.PlaceholderTextField;
import com.multiservice.printmanager.views.StyledButton.Variant;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.io.File;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/** Main dashboard and navigation. */
public class MainFrame extends JFrame {
    private static final Color HEADER_BG = new Color(15, 23, 42);
    private static final Color CANVAS_BG = new Color(241, 245, 249);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color CARD_BORDER = new Color(226, 232, 240);
    private static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    private static final Color TEXT_SECONDARY = new Color(71, 85, 105);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);
    private static final Color ACCENT_VIOLET = new Color(124, 58, 237);
    private static final Color ACCENT_SLATE = new Color(51, 65, 85);
    private static final Color ACCENT_EMERALD = new Color(5, 150, 105);
    private static final Color STRIP_BG = new Color(239, 246, 255);
    private static final Color STRIP_BORDER = new Color(191, 219, 254);

    private final DocumentService documentService;
    private final PriceService priceService;
    private final DatabaseManager database;

    private final JLabel fileName = new JLabel("Aucun document sélectionné");
    private final JLabel filePath = new JLabel("Importez un fichier PDF ou DOCX pour commencer.");
    private final JLabel fileBadge = new JLabel("Aucun fichier");
    private final JLabel totalValue = valueLabel("—");
    private final JLabel colorValue = valueLabel("—");
    private final JLabel bwValue = valueLabel("—");
    private final JLabel priceValue = valueLabel("—");
    private final JLabel priceBreakdown = new JLabel(" ");
    private final JLabel pricingSummary = new JLabel();
    private final JLabel pricingExtraSummary = new JLabel();
    private final JLabel extrasBadge = new JLabel("+ 0 Ar");
    private final JLabel extrasErrorLabel = new JLabel(" ");
    private final JLabel status = new JLabel("Prêt");
    private final JProgressBar progress = new JProgressBar();
    private final List<ExtraServiceItem> extraItems = new ArrayList<>();
    private final JPanel extrasListPanel = new JPanel();

    private JComboBox<String> extraTypeCombo;
    private PlaceholderTextField extraDetailField;
    private PlaceholderTextField extraAmountField;
    private StyledButton calculatorButton;
    private StyledButton historyButton;
    private StyledButton settingsButton;
    private StyledButton importButton;
    private StyledButton analyzeButton;
    private StyledButton editRatesButton;
    private StyledButton addExtraButton;
    private StyledButton clearExtrasButton;
    private CalculatorDialog calculatorDialog;

    private File selectedFile;
    private AnalysisResult currentResult;

    public MainFrame(DocumentService documentService, PriceService priceService, DatabaseManager database) {
        this.documentService = documentService;
        this.priceService = priceService;
        this.database = database;

        setTitle("MultiService — Gestion d'impression");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(920, 660));
        setSize(1080, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(CANVAS_BG);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(30, 41, 59)),
                BorderFactory.createEmptyBorder(16, 28, 16, 28)));

        JPanel brandBox = new JPanel(new GridLayout(2, 1, 0, 2));
        brandBox.setOpaque(false);
        JLabel brand = new JLabel("MultiService");
        brand.setForeground(Color.WHITE);
        brand.setFont(uiFont(Font.BOLD, 20));
        JLabel tagline = new JLabel("Analyse de documents & tarification");
        tagline.setForeground(new Color(148, 163, 184));
        tagline.setFont(uiFont(Font.PLAIN, 12));
        brandBox.add(brand);
        brandBox.add(tagline);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        nav.setOpaque(false);
        calculatorButton = new StyledButton("Calculatrice", Variant.HEADER_SUBTLE);
        calculatorButton.setToolTipText("Ouvrir la calculatrice");
        calculatorButton.addActionListener(e -> openCalculator());

        historyButton = new StyledButton("Historique", Variant.HEADER_SUBTLE);
        historyButton.setToolTipText("Consulter les analyses précédentes");
        historyButton.addActionListener(e -> showHistory());

        settingsButton = new StyledButton("Tarifs & paramètres", Variant.HEADER_ACCENT);
        settingsButton.setToolTipText("Modifier les tarifs et le seuil de détection");
        settingsButton.addActionListener(e -> showSettings());

        nav.add(calculatorButton);
        nav.add(historyButton);
        nav.add(settingsButton);

        header.add(brandBox, BorderLayout.WEST);
        header.add(nav, BorderLayout.EAST);
        return header;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(CANVAS_BG);
        content.setBorder(BorderFactory.createEmptyBorder(24, 30, 20, 30));

        // Top title
        JPanel top = new JPanel(new GridLayout(2, 1, 0, 4));
        top.setOpaque(false);
        JLabel title = new JLabel("Tableau de bord");
        title.setFont(uiFont(Font.BOLD, 24));
        title.setForeground(TEXT_PRIMARY);
        JLabel subtitle = new JLabel("Vérifiez les tarifs, importez un document PDF ou DOCX puis lancez l’analyse.");
        subtitle.setFont(uiFont(Font.PLAIN, 13));
        subtitle.setForeground(TEXT_SECONDARY);
        top.add(title);
        top.add(subtitle);

        // Selected file card (with import + analyze buttons)
        JPanel fileCard = card(null);
        fileCard.setLayout(new BorderLayout(0, 10));
        JPanel fileHeader = new JPanel(new BorderLayout());
        fileHeader.setOpaque(false);
        JLabel fileTitle = new JLabel("DOCUMENT SÉLECTIONNÉ");
        fileTitle.setFont(uiFont(Font.BOLD, 11));
        fileTitle.setForeground(TEXT_MUTED);
        styleBadge(fileBadge, new Color(241, 245, 249), TEXT_MUTED);
        fileHeader.add(fileTitle, BorderLayout.WEST);
        fileHeader.add(fileBadge, BorderLayout.EAST);

        fileName.setFont(uiFont(Font.BOLD, 16));
        fileName.setForeground(TEXT_PRIMARY);
        filePath.setFont(uiFont(Font.PLAIN, 13));
        filePath.setForeground(TEXT_SECONDARY);

        JPanel fileInfo = new JPanel(new GridLayout(2, 1, 0, 4));
        fileInfo.setOpaque(false);
        fileInfo.add(fileName);
        fileInfo.add(filePath);

        importButton = new StyledButton("+  Importer un document", Variant.PRIMARY);
        importButton.addActionListener(this::chooseFile);

        analyzeButton = new StyledButton("Analyser le document", Variant.PRIMARY);
        analyzeButton.setEnabled(false);
        analyzeButton.setToolTipText("Importez d’abord un document PDF ou DOCX");
        analyzeButton.addActionListener(e -> analyzeDocument());

        JPanel fileActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        fileActions.setOpaque(false);
        fileActions.add(importButton);
        fileActions.add(analyzeButton);

        JPanel fileBody = new JPanel(new BorderLayout(16, 0));
        fileBody.setOpaque(false);
        fileBody.add(fileInfo, BorderLayout.CENTER);
        fileBody.add(fileActions, BorderLayout.EAST);

        progress.setStringPainted(true);
        progress.setString("En attente");
        progress.setForeground(ACCENT_BLUE);
        progress.setBackground(new Color(226, 232, 240));
        progress.setFont(uiFont(Font.BOLD, 12));
        progress.setPreferredSize(new Dimension(0, 20));
        progress.setVisible(false);

        fileCard.add(fileHeader, BorderLayout.NORTH);
        fileCard.add(fileBody, BorderLayout.CENTER);
        fileCard.add(progress, BorderLayout.SOUTH);

        // KPI stat cards
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.add(statCard("PAGES TOTALES", totalValue, ACCENT_BLUE));
        stats.add(statCard("PAGES COULEUR", colorValue, ACCENT_VIOLET));
        stats.add(statCard("NOIR & BLANC", bwValue, ACCENT_SLATE));
        stats.add(statCard("MONTANT À PAYER", priceValue, ACCENT_EMERALD));

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(buildPricingStrip(), BorderLayout.NORTH);
        center.add(fileCard, BorderLayout.CENTER);
        center.add(stats, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(center, BorderLayout.NORTH);
        body.add(buildExtrasCard(), BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(CANVAS_BG);
        wrapper.add(body, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(wrapper);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(CANVAS_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        content.add(top, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);
        return content;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, CARD_BORDER),
                BorderFactory.createEmptyBorder(10, 30, 12, 30)));
        footer.setBackground(CANVAS_BG);

        status.setFont(uiFont(Font.PLAIN, 12));
        status.setForeground(TEXT_MUTED);

        JLabel offline = new JLabel("Fonctionne hors ligne  •  Données enregistrées sur cet ordinateur");
        offline.setFont(uiFont(Font.PLAIN, 12));
        offline.setForeground(TEXT_MUTED);

        footer.add(status, BorderLayout.WEST);
        footer.add(offline, BorderLayout.EAST);
        return footer;
    }

    private JPanel card(Color accentColor) {
        RoundedPanel p = new RoundedPanel(CARD_BG, CARD_BORDER, 12, accentColor);
        p.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        return p;
    }

    private JPanel statCard(String title, JLabel value, Color accent) {
        JPanel p = card(accent);
        p.setLayout(new BorderLayout(0, 10));
        JLabel label = new JLabel(title);
        label.setFont(uiFont(Font.BOLD, 11));
        label.setForeground(TEXT_MUTED);
        value.setForeground(accent);
        p.add(label, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        if (value == priceValue) {
            priceBreakdown.setFont(uiFont(Font.PLAIN, 11));
            priceBreakdown.setForeground(TEXT_MUTED);
            p.add(priceBreakdown, BorderLayout.SOUTH);
        }
        return p;
    }

    private JPanel buildExtrasCard() {
        JPanel extrasCard = card(null);
        extrasCard.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("SERVICES SUPPLÉMENTAIRES (RELIURE, SCAN, AUTRE…)");
        title.setFont(uiFont(Font.BOLD, 11));
        title.setForeground(TEXT_MUTED);

        JPanel rightBadges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBadges.setOpaque(false);
        styleBadge(extrasBadge, new Color(209, 250, 229), new Color(4, 120, 87));
        clearExtrasButton = new StyledButton("Tout effacer", Variant.SECONDARY, 6);
        clearExtrasButton.setFont(uiFont(Font.PLAIN, 11));
        clearExtrasButton.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        clearExtrasButton.setVisible(false);
        clearExtrasButton.addActionListener(e -> {
            extraItems.clear();
            refreshExtrasList();
            recalculateTotal();
        });
        rightBadges.add(clearExtrasButton);
        rightBadges.add(extrasBadge);
        header.add(title, BorderLayout.WEST);
        header.add(rightBadges, BorderLayout.EAST);

        // Input form with field labels, input filters & inline validation
        JPanel formRow = new JPanel(new GridBagLayout());
        formRow.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 4, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: micro-labels (user help)
        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.weightx = 0.22;
        formRow.add(fieldLabel("Type de service"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.43;
        formRow.add(fieldLabel("Précision / libellé"), gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.20;
        formRow.add(fieldLabel("Montant (Ar)"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.15;
        gbc.insets = new Insets(0, 0, 4, 0);
        formRow.add(new JLabel(" "), gbc);

        // Row 1: inputs
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 10);

        String[] types = {"Reliure", "Scan", "Photocopie couleur", "Photocopie N&B", "Plastification", "Saisie / Mise en page", "Autre"};
        extraTypeCombo = new JComboBox<>(types);
        extraTypeCombo.setFont(uiFont(Font.PLAIN, 13));
        extraTypeCombo.setPreferredSize(new Dimension(170, 34));
        extraTypeCombo.setToolTipText("Choisissez le type de prestation supplémentaire");
        gbc.gridx = 0;
        gbc.weightx = 0.22;
        formRow.add(extraTypeCombo, gbc);

        extraDetailField = new PlaceholderTextField("Optionnel (ex : Spirale, A4)");
        extraDetailField.setPreferredSize(new Dimension(200, 34));
        extraDetailField.setToolTipText("Précision optionnelle, ou nom obligatoire si « Autre » est choisi (max 60 caractères)");
        FieldHelper.installMaxLengthFilter(extraDetailField, 60);
        gbc.gridx = 1;
        gbc.weightx = 0.43;
        formRow.add(extraDetailField, gbc);

        JPanel amountWrap = new JPanel(new BorderLayout(6, 0));
        amountWrap.setOpaque(false);
        extraAmountField = new PlaceholderTextField("Ex : 1500");
        extraAmountField.setFont(uiFont(Font.BOLD, 13));
        extraAmountField.setPreferredSize(new Dimension(110, 34));
        extraAmountField.setToolTipText("Chiffres uniquement, supérieur à 0 Ar");
        FieldHelper.installDigitsOnlyFilter(extraAmountField, 9);
        extraAmountField.addActionListener(e -> addExtraService());

        extraTypeCombo.addActionListener(e -> {
            String sel = String.valueOf(extraTypeCombo.getSelectedItem());
            boolean isOther = "Autre".equals(sel);
            extraDetailField.setPlaceholder(isOther ? "Nom du service (obligatoire)" : "Optionnel (ex : Spirale, A4)");
            extraDetailField.setError(false);
            extrasErrorLabel.setText(" ");
            applyDefaultExtraAmount(sel);
        });
        applyDefaultExtraAmount(String.valueOf(extraTypeCombo.getSelectedItem()));
        JLabel unitLabel = new JLabel("Ar");
        unitLabel.setFont(uiFont(Font.BOLD, 13));
        unitLabel.setForeground(TEXT_SECONDARY);
        amountWrap.add(extraAmountField, BorderLayout.CENTER);
        amountWrap.add(unitLabel, BorderLayout.EAST);
        gbc.gridx = 2;
        gbc.weightx = 0.2;
        formRow.add(amountWrap, gbc);

        addExtraButton = new StyledButton("+ Ajouter", Variant.PRIMARY);
        addExtraButton.addActionListener(e -> addExtraService());
        gbc.gridx = 3;
        gbc.weightx = 0.15;
        gbc.insets = new Insets(0, 0, 0, 0);
        formRow.add(addExtraButton, gbc);

        onTextChange(extraDetailField, () -> {
            extraDetailField.setError(false);
            extrasErrorLabel.setText(" ");
        });
        onTextChange(extraAmountField, () -> {
            extraAmountField.setError(false);
            extrasErrorLabel.setText(" ");
        });

        extrasErrorLabel.setFont(uiFont(Font.PLAIN, 12));
        extrasErrorLabel.setForeground(new Color(220, 38, 38));

        extrasListPanel.setOpaque(false);
        extrasListPanel.setLayout(new BoxLayout(extrasListPanel, BoxLayout.Y_AXIS));
        refreshExtrasList();

        JPanel formSection = new JPanel(new BorderLayout(0, 6));
        formSection.setOpaque(false);
        formSection.add(formRow, BorderLayout.NORTH);
        formSection.add(extrasErrorLabel, BorderLayout.SOUTH);

        extrasCard.add(header, BorderLayout.NORTH);
        extrasCard.add(formSection, BorderLayout.CENTER);
        extrasCard.add(extrasListPanel, BorderLayout.SOUTH);
        return extrasCard;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(uiFont(Font.BOLD, 11));
        l.setForeground(TEXT_SECONDARY);
        return l;
    }

    private void addExtraService() {
        String selectedType = String.valueOf(extraTypeCombo.getSelectedItem());
        String detail = extraDetailField.getText().trim();
        String rawAmount = extraAmountField.getText().trim();
        extraDetailField.setError(false);
        extraAmountField.setError(false);

        if ("Autre".equals(selectedType) && detail.isEmpty()) {
            extraDetailField.setError(true);
            extrasErrorLabel.setText("Veuillez saisir le nom du service (obligatoire pour « Autre »).");
            extraDetailField.requestFocusInWindow();
            return;
        }
        if (rawAmount.isEmpty()) {
            extraAmountField.setError(true);
            extrasErrorLabel.setText("Veuillez saisir un montant en Ariary.");
            extraAmountField.requestFocusInWindow();
            return;
        }
        long amount;
        try {
            amount = Long.parseLong(rawAmount);
            if (amount <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            extraAmountField.setError(true);
            extrasErrorLabel.setText("Le montant doit être supérieur à 0 Ar.");
            extraAmountField.requestFocusInWindow();
            return;
        }
        extrasErrorLabel.setText(" ");
        String label = detail.isEmpty() ? selectedType : ("Autre".equals(selectedType) ? detail : selectedType + " — " + detail);
        extraItems.add(new ExtraServiceItem(label, amount));
        extraDetailField.setText("");
        extraAmountField.setText("");
        refreshExtrasList();
        recalculateTotal();
        status.setText("Service ajouté : " + label + " (+" + formatMoney(amount) + ")");
    }

    private void refreshExtrasList() {
        extrasListPanel.removeAll();
        clearExtrasButton.setVisible(!extraItems.isEmpty());
        if (extraItems.isEmpty()) {
            JLabel empty = new JLabel("Aucun service supplémentaire ajouté (choisissez un type, précisez si besoin, puis entrez le montant).");
            empty.setFont(uiFont(Font.ITALIC, 12));
            empty.setForeground(TEXT_MUTED);
            empty.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 0));
            extrasListPanel.add(empty);
        } else {
            for (int i = 0; i < extraItems.size(); i++) {
                final int index = i;
                ExtraServiceItem item = extraItems.get(i);
                RoundedPanel row = new RoundedPanel(new Color(248, 250, 252), CARD_BORDER, 8);
                row.setLayout(new BorderLayout(12, 0));
                row.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 10));

                JLabel nameLbl = new JLabel(item.label);
                nameLbl.setFont(uiFont(Font.PLAIN, 13));
                nameLbl.setForeground(TEXT_PRIMARY);

                JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
                right.setOpaque(false);
                JLabel priceLbl = new JLabel("+ " + formatMoney(item.amount));
                priceLbl.setFont(uiFont(Font.BOLD, 13));
                priceLbl.setForeground(ACCENT_EMERALD);

                StyledButton removeBtn = new StyledButton("Supprimer", Variant.SECONDARY, 6);
                removeBtn.setFont(uiFont(Font.PLAIN, 11));
                removeBtn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
                removeBtn.addActionListener(e -> {
                    extraItems.remove(index);
                    refreshExtrasList();
                    recalculateTotal();
                });

                right.add(priceLbl);
                right.add(removeBtn);
                row.add(nameLbl, BorderLayout.CENTER);
                row.add(right, BorderLayout.EAST);

                JPanel spacer = new JPanel(new BorderLayout());
                spacer.setOpaque(false);
                spacer.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
                spacer.add(row, BorderLayout.CENTER);
                extrasListPanel.add(spacer);
            }
        }
        extrasListPanel.revalidate();
        extrasListPanel.repaint();
    }

    private long getExtrasTotal() {
        long sum = 0;
        for (ExtraServiceItem item : extraItems) {
            sum += item.amount;
        }
        return sum;
    }

    private void recalculateTotal() {
        long extrasTotal = getExtrasTotal();
        extrasBadge.setText("+ " + formatMoney(extrasTotal));
        if (currentResult == null && extraItems.isEmpty()) {
            priceValue.setText("—");
            priceBreakdown.setText(" ");
            return;
        }
        long basePrice = currentResult == null ? 0L : currentResult.getTotalPrice();
        priceValue.setText(formatMoney(basePrice + extrasTotal));
        if (extrasTotal > 0 && currentResult != null) {
            priceBreakdown.setText("Impr. " + formatMoney(basePrice) + " + Suppl. " + formatMoney(extrasTotal));
        } else if (extrasTotal > 0) {
            priceBreakdown.setText("Services suppl. uniquement");
        } else {
            priceBreakdown.setText(" ");
        }
    }

    private void openCalculator() {
        if (calculatorDialog == null || !calculatorDialog.isDisplayable()) {
            calculatorDialog = new CalculatorDialog(this);
        }
        calculatorDialog.setVisible(true);
        calculatorDialog.toFront();
    }

    private JLabel valueLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(uiFont(Font.BOLD, 26));
        return l;
    }

    private void styleBadge(JLabel badge, Color bg, Color fg) {
        badge.setOpaque(true);
        badge.setBackground(bg);
        badge.setForeground(fg);
        badge.setFont(uiFont(Font.BOLD, 11));
        badge.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
    }

    private JPanel buildPricingStrip() {
        RoundedPanel strip = new RoundedPanel(STRIP_BG, STRIP_BORDER, 10);
        strip.setLayout(new BorderLayout(12, 0));
        strip.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 14));

        JPanel labels = new JPanel(new GridLayout(3, 1, 0, 3));
        labels.setOpaque(false);
        JLabel heading = new JLabel("TARIFS CONFIGURÉS");
        heading.setFont(uiFont(Font.BOLD, 11));
        heading.setForeground(new Color(30, 64, 175));
        pricingSummary.setFont(uiFont(Font.BOLD, 13));
        pricingSummary.setForeground(TEXT_PRIMARY);
        pricingExtraSummary.setFont(uiFont(Font.PLAIN, 12));
        pricingExtraSummary.setForeground(TEXT_SECONDARY);
        labels.add(heading);
        labels.add(pricingSummary);
        labels.add(pricingExtraSummary);

        editRatesButton = new StyledButton("Modifier les tarifs  ›", Variant.SECONDARY);
        editRatesButton.addActionListener(e -> showSettings());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        right.setOpaque(false);
        right.add(editRatesButton);

        strip.add(labels, BorderLayout.CENTER);
        strip.add(right, BorderLayout.EAST);
        refreshPricingSummary();
        return strip;
    }

    private void refreshPricingSummary() {
        PriceSettings settings = priceService.getSettings();
        pricingSummary.setText("Impression : Couleur " + formatMoney(settings.getColorPagePrice())
                + "  •  Noir & blanc " + formatMoney(settings.getBlackWhitePagePrice()));
        pricingExtraSummary.setText("Photocopie : Couleur " + formatMoney(settings.getPhotocopyColorPrice())
                + "  •  N&B " + formatMoney(settings.getPhotocopyBwPrice())
                + "   |   Scan : " + formatMoney(settings.getScanPrice())
                + "   •   Reliure : " + formatMoney(settings.getBindingPrice()));
    }

    private void applyDefaultExtraAmount(String serviceType) {
        PriceSettings s = priceService.getSettings();
        if ("Reliure".equals(serviceType)) {
            extraAmountField.setText(String.valueOf(s.getBindingPrice()));
        } else if ("Scan".equals(serviceType)) {
            extraAmountField.setText(String.valueOf(s.getScanPrice()));
        } else if ("Photocopie couleur".equals(serviceType)) {
            extraAmountField.setText(String.valueOf(s.getPhotocopyColorPrice()));
        } else if ("Photocopie N&B".equals(serviceType)) {
            extraAmountField.setText(String.valueOf(s.getPhotocopyBwPrice()));
        } else {
            extraAmountField.setText("");
        }
    }

    private void chooseFile(ActionEvent event) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Documents PDF et Word (.pdf, .docx)", "pdf", "docx"));
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int dialogWidth = Math.min(1200, Math.max(900, screen.width - 100));
        int dialogHeight = Math.min(800, Math.max(600, screen.height - 100));
        chooser.setPreferredSize(new Dimension(dialogWidth, dialogHeight));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            currentResult = null;
            fileName.setText(selectedFile.getName());
            filePath.setText(selectedFile.getAbsolutePath());
            fileBadge.setText("Prêt à analyser");
            styleBadge(fileBadge, new Color(219, 234, 254), new Color(29, 78, 216));
            totalValue.setText("—");
            colorValue.setText("—");
            bwValue.setText("—");
            recalculateTotal();
            importButton.applyVariant(Variant.SECONDARY);
            analyzeButton.setEnabled(true);
            analyzeButton.setToolTipText("Lancer l’analyse des pages du document");
            status.setText("Document prêt à analyser");
        }
    }

    private void analyzeDocument() {
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(this, "Importez d’abord un document.", "Aucun document", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        final PriceSettings settings = priceService.getSettings();
        progress.setVisible(true);
        progress.setIndeterminate(true);
        progress.setString("Analyse en cours…");
        status.setText("Analyse des pages…");
        setActionsEnabled(false);

        new SwingWorker<DocumentAnalysis, Integer>() {
            @Override
            protected DocumentAnalysis doInBackground() throws Exception {
                return documentService.analyze(selectedFile, settings.getChannelTolerance(), settings.getColorThresholdPercent(),
                        (done, total) -> publish(done * 100 / Math.max(total, 1)));
            }

            @Override
            protected void process(java.util.List<Integer> values) {
                int v = values.get(values.size() - 1);
                progress.setIndeterminate(false);
                progress.setValue(v);
                progress.setString("Analyse : " + v + "%");
            }

            @Override
            protected void done() {
                try {
                    DocumentAnalysis analysis = get();
                    currentResult = new AnalysisResult(analysis.getSourceFile(), analysis.getTotalPages(), analysis.getColorPages(),
                            analysis.getBlackWhitePages(), priceService.calculate(analysis.getColorPages(), analysis.getBlackWhitePages()));
                    showResult(currentResult);
                    fileBadge.setText("Analysé");
                    styleBadge(fileBadge, new Color(209, 250, 229), new Color(4, 120, 87));
                    try {
                        database.save(currentResult);
                        status.setText("Analyse terminée • Résultat ajouté à l’historique");
                    } catch (Exception storageError) {
                        status.setText("Analyse terminée • Historique non enregistré");
                        String message = StorageErrorHelper.isDiskFull(storageError)
                                ? StorageErrorHelper.diskFullMessage() + " Le résultat de l’analyse est affiché, mais n’a pas été ajouté à l’historique."
                                : "L’analyse est terminée, mais l’historique n’a pas pu être enregistré : " + storageError.getMessage();
                        JOptionPane.showMessageDialog(MainFrame.this, message, "Historique non enregistré", JOptionPane.WARNING_MESSAGE);
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                    status.setText("L’analyse a échoué");
                    String message = StorageErrorHelper.isDiskFull(cause)
                            ? StorageErrorHelper.diskFullMessage() + " L’analyse n’a pas pu se terminer."
                            : cause.getMessage();
                    JOptionPane.showMessageDialog(MainFrame.this, message, "Erreur d’analyse", JOptionPane.ERROR_MESSAGE);
                } finally {
                    progress.setVisible(false);
                    setActionsEnabled(true);
                }
            }
        }.execute();
    }

    private void showResult(AnalysisResult r) {
        totalValue.setText(String.valueOf(r.getTotalPages()));
        colorValue.setText(String.valueOf(r.getColorPages()));
        bwValue.setText(String.valueOf(r.getBlackWhitePages()));
        recalculateTotal();
    }

    private String formatMoney(long amount) {
        return NumberFormat.getIntegerInstance(Locale.FRANCE).format(amount) + " Ar";
    }

    private void setActionsEnabled(boolean enabled) {
        calculatorButton.setEnabled(enabled);
        historyButton.setEnabled(enabled);
        settingsButton.setEnabled(enabled);
        importButton.setEnabled(enabled);
        editRatesButton.setEnabled(enabled);
        addExtraButton.setEnabled(enabled);
        clearExtrasButton.setEnabled(enabled);
        analyzeButton.setEnabled(enabled && selectedFile != null);
    }

    private static final class ExtraServiceItem {
        private final String label;
        private final long amount;

        private ExtraServiceItem(String label, long amount) {
            this.label = label;
            this.amount = amount;
        }
    }

    private void showSettings() {
        PriceSettings current = priceService.getSettings();
        PlaceholderTextField color = new PlaceholderTextField(String.valueOf(current.getColorPagePrice()), "Ex : 500", 12);
        PlaceholderTextField bw = new PlaceholderTextField(String.valueOf(current.getBlackWhitePagePrice()), "Ex : 100", 12);
        PlaceholderTextField photoColor = new PlaceholderTextField(String.valueOf(current.getPhotocopyColorPrice()), "Ex : 500", 12);
        PlaceholderTextField photoBw = new PlaceholderTextField(String.valueOf(current.getPhotocopyBwPrice()), "Ex : 100", 12);
        PlaceholderTextField scan = new PlaceholderTextField(String.valueOf(current.getScanPrice()), "Ex : 300", 12);
        PlaceholderTextField binding = new PlaceholderTextField(String.valueOf(current.getBindingPrice()), "Ex : 1500", 12);
        PlaceholderTextField threshold = new PlaceholderTextField(String.valueOf(current.getColorThresholdPercent()), "0 à 100", 12);
        PlaceholderTextField tolerance = new PlaceholderTextField(String.valueOf(current.getChannelTolerance()), "0 à 255", 12);

        FieldHelper.installDigitsOnlyFilter(color, 9);
        FieldHelper.installDigitsOnlyFilter(bw, 9);
        FieldHelper.installDigitsOnlyFilter(photoColor, 9);
        FieldHelper.installDigitsOnlyFilter(photoBw, 9);
        FieldHelper.installDigitsOnlyFilter(scan, 9);
        FieldHelper.installDigitsOnlyFilter(binding, 9);
        FieldHelper.installDigitsOnlyFilter(threshold, 3);
        FieldHelper.installDigitsOnlyFilter(tolerance, 3);

        JDialog dialog = new JDialog(this, "Personnalisation des tarifs et paramètres", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(CANVAS_BG);
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addSettingsSection(form, gbc, 0, "IMPRESSION & PHOTOCOPIE");
        addSettingsRow(form, gbc, 1, "Impression couleur (Ar / page)", color, "Tarif d'une page imprimée en couleur");
        addSettingsRow(form, gbc, 3, "Impression noir & blanc (Ar / page)", bw, "Tarif d'une page imprimée en noir & blanc");
        addSettingsRow(form, gbc, 5, "Photocopie couleur (Ar / page)", photoColor, "Tarif d'une photocopie en couleur");
        addSettingsRow(form, gbc, 7, "Photocopie noir & blanc (Ar / page)", photoBw, "Tarif d'une photocopie en noir & blanc");

        addSettingsSection(form, gbc, 9, "SCAN & RELIURE");
        addSettingsRow(form, gbc, 10, "Tarif Scan (Ar / page)", scan, "Tarif par défaut pré-rempli lors de l'ajout d'un scan");
        addSettingsRow(form, gbc, 12, "Tarif Reliure (Ar)", binding, "Tarif par défaut pré-rempli lors de l'ajout d'une reliure");

        addSettingsSection(form, gbc, 14, "DÉTECTION COULEUR");
        addSettingsRow(form, gbc, 15, "Seuil couleur (%)", threshold, "Entre 0 et 100 % — Plus le seuil est bas, plus la détection est sensible");
        addSettingsRow(form, gbc, 17, "Tolérance des nuances", tolerance, "Entre 0 et 255 — Valeur conseillée : 24");

        JLabel errorLabel = new JLabel(" ");
        errorLabel.setFont(uiFont(Font.PLAIN, 12));
        errorLabel.setForeground(new Color(220, 38, 38));

        Runnable clearErrors = () -> {
            color.setError(false);
            bw.setError(false);
            photoColor.setError(false);
            photoBw.setError(false);
            scan.setError(false);
            binding.setError(false);
            threshold.setError(false);
            tolerance.setError(false);
            errorLabel.setText(" ");
        };
        onTextChange(color, clearErrors);
        onTextChange(bw, clearErrors);
        onTextChange(photoColor, clearErrors);
        onTextChange(photoBw, clearErrors);
        onTextChange(scan, clearErrors);
        onTextChange(binding, clearErrors);
        onTextChange(threshold, clearErrors);
        onTextChange(tolerance, clearErrors);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        StyledButton cancelBtn = new StyledButton("Annuler", Variant.SECONDARY);
        cancelBtn.addActionListener(e -> dialog.dispose());
        StyledButton saveBtn = new StyledButton("Enregistrer", Variant.PRIMARY);
        saveBtn.addActionListener(e -> {
            clearErrors.run();
            Long colorVal = parseRequiredLong(color, "Le tarif d'impression couleur est requis.", errorLabel);
            if (colorVal == null) return;
            Long bwVal = parseRequiredLong(bw, "Le tarif d'impression noir & blanc est requis.", errorLabel);
            if (bwVal == null) return;
            Long photoColorVal = parseRequiredLong(photoColor, "Le tarif de photocopie couleur est requis.", errorLabel);
            if (photoColorVal == null) return;
            Long photoBwVal = parseRequiredLong(photoBw, "Le tarif de photocopie noir & blanc est requis.", errorLabel);
            if (photoBwVal == null) return;
            Long scanVal = parseRequiredLong(scan, "Le tarif Scan est requis.", errorLabel);
            if (scanVal == null) return;
            Long bindingVal = parseRequiredLong(binding, "Le tarif Reliure est requis.", errorLabel);
            if (bindingVal == null) return;

            Integer thresholdVal = parseBoundedInt(threshold, 0, 100, "Le seuil couleur doit être compris entre 0 et 100.", errorLabel);
            if (thresholdVal == null) return;
            Integer toleranceVal = parseBoundedInt(tolerance, 0, 255, "La tolérance doit être comprise entre 0 et 255.", errorLabel);
            if (toleranceVal == null) return;

            try {
                priceService.save(new PriceSettings(colorVal, bwVal, scanVal, bindingVal, photoColorVal, photoBwVal, thresholdVal, toleranceVal));
                refreshPricingSummary();
                applyDefaultExtraAmount(String.valueOf(extraTypeCombo.getSelectedItem()));
                status.setText("Tarifs et paramètres enregistrés");
                dialog.dispose();
            } catch (Exception storageError) {
                String message = StorageErrorHelper.isDiskFull(storageError) ? StorageErrorHelper.diskFullMessage()
                        : "Impossible d’enregistrer les paramètres : " + storageError.getMessage();
                JOptionPane.showMessageDialog(dialog, message, "Enregistrement impossible", JOptionPane.ERROR_MESSAGE);
            }
        });
        actions.add(cancelBtn);
        actions.add(saveBtn);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(errorLabel, BorderLayout.NORTH);
        bottom.add(actions, BorderLayout.SOUTH);

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        formScroll.getViewport().setBackground(CANVAS_BG);
        formScroll.setPreferredSize(new Dimension(540, 490));
        formScroll.getVerticalScrollBar().setUnitIncrement(16);

        root.add(formScroll, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        dialog.setContentPane(root);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private Long parseRequiredLong(PlaceholderTextField field, String errorMessage, JLabel errorLabel) {
        try {
            return Long.parseLong(field.getText().trim());
        } catch (NumberFormatException ex) {
            field.setError(true);
            errorLabel.setText(errorMessage);
            field.requestFocusInWindow();
            return null;
        }
    }

    private Integer parseBoundedInt(PlaceholderTextField field, int min, int max, String errorMessage, JLabel errorLabel) {
        try {
            int val = Integer.parseInt(field.getText().trim());
            if (val < min || val > max) {
                throw new NumberFormatException();
            }
            return val;
        } catch (NumberFormatException ex) {
            field.setError(true);
            errorLabel.setText(errorMessage);
            field.requestFocusInWindow();
            return null;
        }
    }

    private void addSettingsSection(JPanel form, GridBagConstraints gbc, int row, String sectionTitle) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(row == 0 ? 2 : 12, 4, 4, 4);
        JLabel section = new JLabel(sectionTitle);
        section.setFont(uiFont(Font.BOLD, 11));
        section.setForeground(ACCENT_BLUE);
        form.add(section, gbc);
        gbc.gridwidth = 1;
    }

    private void addSettingsRow(JPanel form, GridBagConstraints gbc, int row, String labelText, JTextField field, String helpText) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.55;
        gbc.insets = new Insets(6, 4, 2, 12);
        JLabel label = new JLabel(labelText);
        label.setFont(uiFont(Font.BOLD, 13));
        label.setForeground(TEXT_PRIMARY);
        form.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.45;
        gbc.insets = new Insets(6, 4, 2, 4);
        field.setPreferredSize(new Dimension(140, 32));
        form.add(field, gbc);

        gbc.gridy = row + 1;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 4, 6, 4);
        JLabel help = new JLabel(helpText);
        help.setFont(uiFont(Font.PLAIN, 11));
        help.setForeground(TEXT_MUTED);
        form.add(help, gbc);
        gbc.gridwidth = 1;
    }

    private static void onTextChange(JTextField field, final Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { action.run(); }
            @Override public void removeUpdate(DocumentEvent e) { action.run(); }
            @Override public void changedUpdate(DocumentEvent e) { action.run(); }
        });
    }

    private void showHistory() {
        try {
            String[] columns = {"Date", "Document", "Pages", "Couleur", "N&B", "Total (Ar)"};
            DefaultTableModel model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            };
            for (String[] row : database.getHistory()) {
                model.addRow(row);
            }
            JTable table = new JTable(model);
            table.setRowHeight(28);
            table.setFont(uiFont(Font.PLAIN, 13));
            table.setGridColor(CARD_BORDER);
            table.setShowVerticalLines(false);
            table.setAutoCreateRowSorter(true);

            JTableHeader header = table.getTableHeader();
            header.setFont(uiFont(Font.BOLD, 12));
            header.setBackground(CANVAS_BG);
            header.setForeground(TEXT_PRIMARY);

            JScrollPane scroll = new JScrollPane(table);
            scroll.setBorder(BorderFactory.createLineBorder(CARD_BORDER));
            scroll.setPreferredSize(new Dimension(780, 380));
            JOptionPane.showMessageDialog(this, scroll, "Historique des analyses", JOptionPane.PLAIN_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Historique indisponible", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static Font uiFont(int style, int size) {
        return new Font("Segoe UI", style, size);
    }
}
