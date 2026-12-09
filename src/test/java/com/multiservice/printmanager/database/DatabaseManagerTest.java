package com.multiservice.printmanager.database;

import com.multiservice.printmanager.models.AnalysisResult;
import java.io.File;
import java.nio.file.Files;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class DatabaseManagerTest {
    @Test public void storesAndReadsAnAnalysisLocally() throws Exception {
        String previousHome = System.getProperty("user.home");
        File temporaryHome = Files.createTempDirectory("print-manager-db-test").toFile();
        try {
            System.setProperty("user.home", temporaryHome.getAbsolutePath());
            DatabaseManager database = new DatabaseManager(); database.initialize();
            database.save(new AnalysisResult(new File("facture.pdf"), 3, 1, 2, 700));
            List<String[]> history = database.getHistory();
            assertEquals(1, history.size()); assertEquals("facture.pdf", history.get(0)[1]); assertEquals("700", history.get(0)[5]);
        } finally {
            if (previousHome == null) System.clearProperty("user.home"); else System.setProperty("user.home", previousHome);
            delete(temporaryHome);
        }
    }
    private void delete(File file) {
        if (file.isDirectory()) { File[] children = file.listFiles(); if (children != null) for (File child : children) delete(child); }
        file.delete();
    }
}
