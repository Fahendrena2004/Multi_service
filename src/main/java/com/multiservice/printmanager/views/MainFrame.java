package com.multiservice.printmanager.views;

import com.multiservice.printmanager.database.DatabaseManager;
import com.multiservice.printmanager.models.AnalysisResult;
import com.multiservice.printmanager.models.DocumentAnalysis;
import com.multiservice.printmanager.models.PriceSettings;
import com.multiservice.printmanager.services.DocumentService;
import com.multiservice.printmanager.services.PriceService;
import com.multiservice.printmanager.services.StorageErrorHelper;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.io.File;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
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
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/** Main dashboard and navigation. */
public class MainFrame extends JFrame {
    private static final Color NAVY = new Color(24, 41, 67);
    private static final Color BLUE = new Color(45, 105, 190);
    private final DocumentService documentService;
    private final PriceService priceService;
    private final DatabaseManager database;
    private final JLabel fileName = new JLabel("Aucun document sélectionné");
    private final JLabel filePath = new JLabel("Importez un fichier PDF ou DOCX pour commencer.");
    private final JLabel totalValue = valueLabel("—");
    private final JLabel colorValue = valueLabel("—");
    private final JLabel bwValue = valueLabel("—");
    private final JLabel priceValue = valueLabel("—");
    private final JLabel pricingSummary = new JLabel();
    private final JLabel status = new JLabel("Prêt");
    private final JProgressBar progress = new JProgressBar();
    private File selectedFile;
    private AnalysisResult currentResult;

    public MainFrame(DocumentService documentService, PriceService priceService, DatabaseManager database) {
        this.documentService = documentService; this.priceService = priceService; this.database = database;
        setTitle("MultiService"); setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(880, 620)); setSize(1040, 700); setLocationRelativeTo(null);
        setLayout(new BorderLayout()); add(buildHeader(), BorderLayout.NORTH); add(buildContent(), BorderLayout.CENTER); add(buildFooter(), BorderLayout.SOUTH);
    }
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout()); header.setBackground(NAVY); header.setBorder(BorderFactory.createEmptyBorder(18, 28, 18, 28));
        JLabel brand = new JLabel("MultiService"); brand.setForeground(Color.WHITE); brand.setFont(new Font("SansSerif", Font.BOLD, 20));
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); nav.setOpaque(false);
        JButton history = navButton("Historique"); styleHeaderButton(history, false); history.addActionListener(e -> showHistory());
        JButton settings = navButton("⚙  Tarifs & paramètres"); styleHeaderButton(settings, true); settings.addActionListener(e -> showSettings());
        nav.add(history); nav.add(settings); header.add(brand, BorderLayout.WEST); header.add(nav, BorderLayout.EAST); return header;
    }
    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(0, 22)); content.setBackground(new Color(244, 247, 251)); content.setBorder(BorderFactory.createEmptyBorder(26, 30, 24, 30));
        JPanel top = new JPanel(new BorderLayout(14, 14)); top.setOpaque(false);
        JPanel intro = new JPanel(new BorderLayout(0, 5)); intro.setOpaque(false);
        JLabel title = new JLabel("Tableau de bord"); title.setFont(new Font("SansSerif", Font.BOLD, 25)); title.setForeground(NAVY);
        JLabel subtitle = new JLabel("Importez un document pour analyser ses pages et calculer le montant."); subtitle.setForeground(new Color(97, 110, 128));
        intro.add(title, BorderLayout.NORTH); intro.add(subtitle, BorderLayout.CENTER);
        JButton importButton = primaryButton("＋  Importer un document"); importButton.addActionListener(this::chooseFile);
        top.add(intro, BorderLayout.WEST); top.add(importButton, BorderLayout.EAST);
        JPanel fileCard = card(); fileCard.setLayout(new BorderLayout(0, 7));
        JLabel fileTitle = new JLabel("DOCUMENT SÉLECTIONNÉ"); fileTitle.setFont(new Font("SansSerif", Font.BOLD, 11)); fileTitle.setForeground(new Color(110, 125, 145));
        fileName.setFont(new Font("SansSerif", Font.BOLD, 17)); fileName.setForeground(NAVY); filePath.setForeground(new Color(110, 125, 145));
        fileCard.add(fileTitle, BorderLayout.NORTH); JPanel fileInfo = new JPanel(new GridLayout(2, 1, 0, 4)); fileInfo.setOpaque(false); fileInfo.add(fileName); fileInfo.add(filePath); fileCard.add(fileInfo, BorderLayout.CENTER);
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0)); stats.setOpaque(false);
        stats.add(statCard("PAGES TOTALES", totalValue, new Color(45, 105, 190)));
        stats.add(statCard("PAGES COULEUR", colorValue, new Color(131, 82, 194)));
        stats.add(statCard("NOIR & BLANC", bwValue, new Color(65, 82, 105)));
        stats.add(statCard("MONTANT À PAYER", priceValue, new Color(28, 145, 105)));
        JPanel center = new JPanel(new BorderLayout(0, 18)); center.setOpaque(false); center.add(fileCard, BorderLayout.NORTH); center.add(stats, BorderLayout.CENTER);
        JPanel actionCard = card(); actionCard.setLayout(new BorderLayout(14, 10));
        JLabel actionText = new JLabel("L’analyse examine le contenu de chaque page. Le document original reste inchangé."); actionText.setForeground(new Color(97, 110, 128));
        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)); actionButtons.setOpaque(false);
        JButton analyze = primaryButton("Analyser le document"); analyze.addActionListener(e -> analyzeDocument());
        actionButtons.add(analyze);
        progress.setStringPainted(true); progress.setString("En attente"); progress.setForeground(BLUE); progress.setVisible(false);
        JPanel actionFooter = new JPanel(new BorderLayout(0, 9)); actionFooter.setOpaque(false);
        actionFooter.add(buildPricingStrip(), BorderLayout.NORTH); actionFooter.add(progress, BorderLayout.SOUTH);
        actionCard.add(actionText, BorderLayout.NORTH); actionCard.add(actionButtons, BorderLayout.CENTER); actionCard.add(actionFooter, BorderLayout.SOUTH);
        content.add(top, BorderLayout.NORTH); JPanel body = new JPanel(new BorderLayout(0, 18)); body.setOpaque(false); body.add(center, BorderLayout.NORTH); body.add(actionCard, BorderLayout.CENTER); content.add(body, BorderLayout.CENTER);
        return content;
    }
    private JPanel buildFooter() { JPanel footer = new JPanel(new BorderLayout()); footer.setBorder(BorderFactory.createEmptyBorder(7, 30, 12, 30)); footer.setBackground(new Color(244,247,251)); status.setForeground(new Color(110,125,145)); footer.add(status, BorderLayout.WEST); footer.add(new JLabel("Fonctionne hors ligne  •  Données enregistrées sur cet ordinateur"), BorderLayout.EAST); return footer; }
    private JPanel card() { JPanel p = new JPanel(); p.setBackground(Color.WHITE); p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(225,231,238)), BorderFactory.createEmptyBorder(17, 19, 17, 19))); return p; }
    private JPanel statCard(String title, JLabel value, Color accent) { JPanel p = card(); p.setLayout(new BorderLayout(0, 15)); JLabel label = new JLabel(title); label.setFont(new Font("SansSerif", Font.BOLD, 10)); label.setForeground(new Color(110,125,145)); value.setForeground(accent); p.add(label, BorderLayout.NORTH); p.add(value, BorderLayout.CENTER); return p; }
    private JLabel valueLabel(String text) { JLabel l = new JLabel(text); l.setFont(new Font("SansSerif", Font.BOLD, 27)); return l; }
    private JButton primaryButton(String text) { JButton b = new JButton(text); b.setBackground(BLUE); b.setForeground(Color.WHITE); b.setFocusPainted(false); b.setFont(new Font("SansSerif", Font.BOLD, 13)); b.setBorder(BorderFactory.createEmptyBorder(11, 17, 11, 17)); return b; }
    private JButton navButton(String text) { JButton b = new JButton(text); b.setFocusPainted(false); b.setFont(new Font("SansSerif", Font.PLAIN, 12)); return b; }
    private void styleHeaderButton(JButton button, boolean highlighted) {
        button.setOpaque(true); button.setForeground(Color.WHITE);
        button.setBackground(highlighted ? new Color(45, 105, 190) : new Color(42, 61, 92));
        button.setFont(new Font("SansSerif", highlighted ? Font.BOLD : Font.PLAIN, 13));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(highlighted ? new Color(91, 146, 220) : new Color(74, 91, 117)),
                BorderFactory.createEmptyBorder(9, 14, 9, 14)));
        button.setToolTipText(highlighted ? "Modifier les tarifs et le seuil de détection" : "Consulter les analyses précédentes");
    }
    private JPanel buildPricingStrip() {
        JPanel strip = new JPanel(new BorderLayout(12, 0));
        strip.setBackground(new Color(237, 244, 253));
        strip.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210, 225, 244)),
                BorderFactory.createEmptyBorder(9, 12, 9, 10)));
        JPanel labels = new JPanel(new GridLayout(2, 1, 0, 3)); labels.setOpaque(false);
        JLabel heading = new JLabel("TARIFS PAR PAGE"); heading.setFont(new Font("SansSerif", Font.BOLD, 10)); heading.setForeground(new Color(85, 105, 130));
        pricingSummary.setFont(new Font("SansSerif", Font.BOLD, 13)); pricingSummary.setForeground(NAVY);
        labels.add(heading); labels.add(pricingSummary);
        JButton edit = primaryButton("Modifier les tarifs  ›"); edit.setFont(new Font("SansSerif", Font.BOLD, 12));
        edit.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12)); edit.addActionListener(e -> showSettings());
        strip.add(labels, BorderLayout.CENTER); strip.add(edit, BorderLayout.EAST);
        refreshPricingSummary();
        return strip;
    }
    private void refreshPricingSummary() {
        PriceSettings settings = priceService.getSettings();
        pricingSummary.setText("Couleur  " + formatMoney(settings.getColorPagePrice()) + "     •     Noir & blanc  " + formatMoney(settings.getBlackWhitePagePrice()));
    }
    private void chooseFile(ActionEvent event) {
        JFileChooser chooser = new JFileChooser(); chooser.setFileFilter(new FileNameExtensionFilter("Documents PDF et Word (.pdf, .docx)", "pdf", "docx"));
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int dialogWidth = Math.min(1200, Math.max(900, screen.width - 100));
        int dialogHeight = Math.min(800, Math.max(600, screen.height - 100));
        chooser.setPreferredSize(new Dimension(dialogWidth, dialogHeight));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile(); currentResult = null; fileName.setText(selectedFile.getName()); filePath.setText(selectedFile.getAbsolutePath());
            totalValue.setText("—"); colorValue.setText("—"); bwValue.setText("—"); priceValue.setText("—"); status.setText("Document prêt à analyser");
        }
    }
    private void analyzeDocument() {
        if (selectedFile == null) { JOptionPane.showMessageDialog(this, "Importez d’abord un document.", "Aucun document", JOptionPane.INFORMATION_MESSAGE); return; }
        final PriceSettings settings = priceService.getSettings(); progress.setVisible(true); progress.setIndeterminate(true); progress.setString("Analyse en cours…"); status.setText("Analyse des pages…");
        setActionsEnabled(false);
        new SwingWorker<DocumentAnalysis, Integer>() {
            @Override protected DocumentAnalysis doInBackground() throws Exception {
                return documentService.analyze(selectedFile, settings.getChannelTolerance(), settings.getColorThresholdPercent(),
                        (done, total) -> publish(done * 100 / Math.max(total, 1)));
            }
            @Override protected void process(java.util.List<Integer> values) { int v = values.get(values.size() - 1); progress.setIndeterminate(false); progress.setValue(v); progress.setString("Analyse : " + v + "%"); }
            @Override protected void done() {
                try {
                    DocumentAnalysis analysis = get();
                    currentResult = new AnalysisResult(analysis.getSourceFile(), analysis.getTotalPages(), analysis.getColorPages(),
                            analysis.getBlackWhitePages(), priceService.calculate(analysis.getColorPages(), analysis.getBlackWhitePages()));
                    showResult(currentResult);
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
                }
                catch (Exception ex) {
                    Throwable cause = ex.getCause() == null ? ex : ex.getCause(); status.setText("L’analyse a échoué");
                    String message = StorageErrorHelper.isDiskFull(cause)
                            ? StorageErrorHelper.diskFullMessage() + " L’analyse n’a pas pu se terminer."
                            : cause.getMessage();
                    JOptionPane.showMessageDialog(MainFrame.this, message, "Erreur d’analyse", JOptionPane.ERROR_MESSAGE);
                }
                finally { progress.setVisible(false); setActionsEnabled(true); }
            }
        }.execute();
    }
    private void showResult(AnalysisResult r) { totalValue.setText(String.valueOf(r.getTotalPages())); colorValue.setText(String.valueOf(r.getColorPages())); bwValue.setText(String.valueOf(r.getBlackWhitePages())); priceValue.setText(formatMoney(r.getTotalPrice())); }
    private String formatMoney(long amount) { return NumberFormat.getIntegerInstance(Locale.FRANCE).format(amount) + " Ar"; }
    private void setActionsEnabled(boolean enabled) { for (Component c : getContentPane().getComponents()) c.setEnabled(enabled); }
    private void showSettings() {
        PriceSettings current = priceService.getSettings();
        JTextField color = new JTextField(String.valueOf(current.getColorPagePrice()), 10); JTextField bw = new JTextField(String.valueOf(current.getBlackWhitePagePrice()), 10);
        JTextField threshold = new JTextField(String.valueOf(current.getColorThresholdPercent()), 10); JTextField tolerance = new JTextField(String.valueOf(current.getChannelTolerance()), 10);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 9)); form.add(new JLabel("Prix page couleur (Ar)")); form.add(color); form.add(new JLabel("Prix page noir & blanc (Ar)")); form.add(bw);
        form.add(new JLabel("Seuil couleur (0 à 100 %)")); form.add(threshold); form.add(new JLabel("Tolérance des nuances (0 à 255)")); form.add(tolerance);
        form.add(new JLabel("Plus le seuil est bas, plus la détection est sensible.")); form.add(new JLabel("Valeur conseillée : 24"));
        if (JOptionPane.showConfirmDialog(this, form, "Tarifs et détection", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        final PriceSettings updated;
        try {
            updated = new PriceSettings(Long.parseLong(color.getText().trim()), Long.parseLong(bw.getText().trim()),
                    Integer.parseInt(threshold.getText().trim()), Integer.parseInt(tolerance.getText().trim()));
        } catch (Exception invalidInput) {
            JOptionPane.showMessageDialog(this, "Valeurs invalides. Les tarifs doivent être positifs, le seuil entre 0 et 100 et la tolérance entre 0 et 255.", "Paramètres invalides", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try { priceService.save(updated); refreshPricingSummary(); status.setText("Paramètres enregistrés"); }
        catch (Exception storageError) {
            String message = StorageErrorHelper.isDiskFull(storageError) ? StorageErrorHelper.diskFullMessage()
                    : "Impossible d’enregistrer les paramètres : " + storageError.getMessage();
            JOptionPane.showMessageDialog(this, message, "Enregistrement impossible", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void showHistory() {
        try {
            String[] columns = {"Date", "Document", "Pages", "Couleur", "N&B", "Total (Ar)"}; DefaultTableModel model = new DefaultTableModel(columns, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
            for (String[] row : database.getHistory()) model.addRow(row);
            JTable table = new JTable(model); table.setRowHeight(25); table.setAutoCreateRowSorter(true);
            JScrollPane scroll = new JScrollPane(table); scroll.setPreferredSize(new Dimension(760, 360)); JOptionPane.showMessageDialog(this, scroll, "Historique des analyses", JOptionPane.PLAIN_MESSAGE);
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Historique indisponible", JOptionPane.ERROR_MESSAGE); }
    }
}
