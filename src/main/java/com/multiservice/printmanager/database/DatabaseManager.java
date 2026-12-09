package com.multiservice.printmanager.database;

import com.multiservice.printmanager.config.AppPaths;
import com.multiservice.printmanager.models.AnalysisResult;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** SQLite persistence for completed analyses. */
public class DatabaseManager {
    private String url() { return "jdbc:sqlite:" + AppPaths.databaseFile().getAbsolutePath(); }
    public void initialize() {
        try (Connection c = DriverManager.getConnection(url()); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS print_history (id INTEGER PRIMARY KEY AUTOINCREMENT, document_name TEXT NOT NULL, document_path TEXT NOT NULL, created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, total_pages INTEGER NOT NULL, color_pages INTEGER NOT NULL, bw_pages INTEGER NOT NULL, total_price INTEGER NOT NULL)");
        } catch (Exception e) { throw new IllegalStateException("Impossible d'initialiser l'historique local.", e); }
    }
    public void save(AnalysisResult result) throws Exception {
        String sql = "INSERT INTO print_history(document_name,document_path,total_pages,color_pages,bw_pages,total_price) VALUES(?,?,?,?,?,?)";
        try (Connection c = DriverManager.getConnection(url()); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, result.getSourceFile().getName()); p.setString(2, result.getSourceFile().getAbsolutePath());
            p.setInt(3, result.getTotalPages()); p.setInt(4, result.getColorPages()); p.setInt(5, result.getBlackWhitePages()); p.setLong(6, result.getTotalPrice()); p.executeUpdate();
        }
    }
    public List<String[]> getHistory() throws Exception {
        List<String[]> rows = new ArrayList<String[]>();
        try (Connection c = DriverManager.getConnection(url()); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT created_at,document_name,total_pages,color_pages,bw_pages,total_price FROM print_history ORDER BY id DESC LIMIT 500")) {
            while (r.next()) rows.add(new String[] { r.getString(1), r.getString(2), String.valueOf(r.getInt(3)), String.valueOf(r.getInt(4)), String.valueOf(r.getInt(5)), String.valueOf(r.getLong(6)) });
        }
        return rows;
    }
}
