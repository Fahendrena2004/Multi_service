package com.multiservice.printmanager.services;

import com.multiservice.printmanager.models.DocumentAnalysis;
import java.io.File;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class DocumentServiceTest {
    @Test public void analyzesColorAndMonochromePages() throws Exception {
        File pdf = File.createTempFile("print-manager-test", ".pdf");
        try {
            try (PDDocument doc = new PDDocument()) {
                PDPage bw = new PDPage(PDRectangle.LETTER); doc.addPage(bw);
                try (PDPageContentStream stream = new PDPageContentStream(doc, bw)) {
                    stream.setNonStrokingColor(0, 0, 0); stream.addRect(50, 50, 150, 30); stream.fill();
                }
                PDPage color = new PDPage(PDRectangle.LETTER); doc.addPage(color);
                try (PDPageContentStream stream = new PDPageContentStream(doc, color)) {
                    stream.setNonStrokingColor(255, 0, 0); stream.addRect(50, 50, 150, 30); stream.fill();
                }
                doc.save(pdf);
            }
            DocumentAnalysis result = new DocumentService().analyze(pdf, 24, 0, null);
            assertEquals(2, result.getTotalPages()); assertEquals(1, result.getColorPages()); assertEquals(1, result.getBlackWhitePages());
        } finally { pdf.delete(); }
    }
}
