package com.multiservice.printmanager.models;

import java.io.File;

/** Immutable result for one imported document. */
public final class AnalysisResult {
    private final File sourceFile;
    private final int totalPages;
    private final int colorPages;
    private final int blackWhitePages;
    private final long totalPrice;
    public AnalysisResult(File sourceFile, int totalPages, int colorPages, int blackWhitePages, long totalPrice) {
        if (sourceFile == null || totalPages < 0 || colorPages < 0 || blackWhitePages < 0 || colorPages + blackWhitePages != totalPages)
            throw new IllegalArgumentException("Résultat d'analyse incohérent");
        this.sourceFile = sourceFile; this.totalPages = totalPages; this.colorPages = colorPages;
        this.blackWhitePages = blackWhitePages; this.totalPrice = totalPrice;
    }
    public File getSourceFile() { return sourceFile; }
    public int getTotalPages() { return totalPages; }
    public int getColorPages() { return colorPages; }
    public int getBlackWhitePages() { return blackWhitePages; }
    public long getTotalPrice() { return totalPrice; }
}
