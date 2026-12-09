package com.multiservice.printmanager.services;

import com.multiservice.printmanager.models.DocumentAnalysis;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.util.Locale;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

/** Document preparation, conversion and page-by-page color analysis. */
public class DocumentService {
    private static final float ANALYSIS_DPI = 72.0f;
    public interface ProgressListener { void onProgress(int completed, int total); }

    public DocumentAnalysis analyze(File source, int channelTolerance, int colorThresholdPercent, ProgressListener listener) throws Exception {
        validate(source);
        File pdf = toPdf(source);
        try (PDDocument document = PDDocument.load(pdf)) {
            PDFRenderer renderer = new PDFRenderer(document);
            // Downsample embedded scans to their displayed size and avoid rendering unnecessary detail.
            renderer.setSubsamplingAllowed(true);
            int total = document.getNumberOfPages(), color = 0;
            for (int page = 0; page < total; page++) {
                BufferedImage image = renderer.renderImageWithDPI(page, ANALYSIS_DPI);
                if (containsColor(image, channelTolerance, colorThresholdPercent)) color++;
                if (listener != null) listener.onProgress(page + 1, total);
                image.flush();
            }
            int blackWhite = total - color;
            return new DocumentAnalysis(source, total, color, blackWhite);
        } finally { if (!pdf.equals(source)) { File directory = pdf.getParentFile(); pdf.delete(); if (directory != null) directory.delete(); } }
    }

    /** Returns the source PDF or a temporary PDF conversion for a DOCX. Caller deletes a temporary result. */
    public File toPdf(File source) throws Exception {
        validate(source);
        if (extension(source).equals("pdf")) return source;
        try (XWPFDocument ignored = new XWPFDocument(Files.newInputStream(source.toPath()))) { /* Validate DOCX structure with POI. */ }
        File directory = Files.createTempDirectory("multiservice-").toFile();
        File log = new File(directory, "conversion.log");
        ProcessBuilder builder = new ProcessBuilder(libreOfficeCommand(), "--headless", "--convert-to", "pdf", "--outdir",
                directory.getAbsolutePath(), source.getAbsolutePath());
        builder.redirectErrorStream(true).redirectOutput(log);
        Process process = builder.start();
        if (!process.waitFor(120, java.util.concurrent.TimeUnit.SECONDS)) { process.destroyForcibly(); log.delete(); directory.delete(); throw new Exception("La conversion LibreOffice a dépassé 120 secondes."); }
        String output = new String(Files.readAllBytes(log.toPath()), "UTF-8"); log.delete();
        File converted = new File(directory, stripExtension(source.getName()) + ".pdf");
        if (process.exitValue() != 0 || !converted.isFile()) {
            converted.delete(); directory.delete();
            throw new Exception("Conversion Word impossible. Vérifiez que LibreOffice est installé. " + output);
        }
        return converted;
    }

    private boolean containsColor(BufferedImage image, int tolerance, int thresholdPercent) {
        long colored = 0, pixels = (long) image.getWidth() * image.getHeight();
        long minimum = Math.max(8L, pixels * thresholdPercent / 100L);
        int width = image.getWidth();
        int[] row = new int[width];
        for (int y = 0; y < image.getHeight(); y++) {
            // Read a whole row at once instead of invoking BufferedImage.getRGB for every pixel.
            image.getRGB(0, y, width, 1, row, 0, width);
            for (int x = 0; x < width; x++) {
                int rgb = row[x], r = (rgb >>> 16) & 255, g = (rgb >>> 8) & 255, b = rgb & 255;
                int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
                if (max - min > tolerance && ++colored >= minimum) return true;
            }
        }
        return false;
    }
    private void validate(File source) throws Exception {
        if (source == null || !source.isFile() || !source.canRead()) throw new Exception("Le fichier est inaccessible.");
        String ext = extension(source);
        if (!ext.equals("pdf") && !ext.equals("docx")) throw new Exception("Formats pris en charge : PDF et DOCX.");
    }
    private String extension(File f) { String n = f.getName(); int dot = n.lastIndexOf('.'); return dot < 0 ? "" : n.substring(dot + 1).toLowerCase(Locale.ROOT); }
    private String stripExtension(String name) { int dot = name.lastIndexOf('.'); return dot < 0 ? name : name.substring(0, dot); }
    private String libreOfficeCommand() {
        String configured = System.getProperty("multiservice.libreoffice");
        if (configured != null && !configured.trim().isEmpty()) return configured;
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win") ? "soffice.exe" : "libreoffice";
    }
}
