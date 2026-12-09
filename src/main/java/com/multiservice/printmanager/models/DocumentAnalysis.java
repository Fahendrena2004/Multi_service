package com.multiservice.printmanager.models;

import java.io.File;

/** Page counts produced by document analysis, before applying prices. */
public final class DocumentAnalysis {
    private final File sourceFile;
    private final int totalPages;
    private final int colorPages;
    private final int blackWhitePages;
    public DocumentAnalysis(File sourceFile, int totalPages, int colorPages, int blackWhitePages) {
        if (sourceFile == null || totalPages < 0 || colorPages < 0 || blackWhitePages < 0 || colorPages + blackWhitePages != totalPages)
            throw new IllegalArgumentException("Résultat d'analyse incohérent");
        this.sourceFile = sourceFile; this.totalPages = totalPages; this.colorPages = colorPages; this.blackWhitePages = blackWhitePages;
    }
    public File getSourceFile() { return sourceFile; }
    public int getTotalPages() { return totalPages; }
    public int getColorPages() { return colorPages; }
    public int getBlackWhitePages() { return blackWhitePages; }
}
