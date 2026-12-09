package com.multiservice.printmanager;

import com.multiservice.printmanager.database.DatabaseManager;
import com.multiservice.printmanager.services.DocumentService;
import com.multiservice.printmanager.services.PriceService;
import com.multiservice.printmanager.services.SettingsService;
import com.multiservice.printmanager.views.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Application entry point. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override public void run() {
                try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
                catch (Exception ignored) { }
                DatabaseManager database = new DatabaseManager();
                database.initialize();
                MainFrame frame = new MainFrame(new DocumentService(), new PriceService(new SettingsService()), database);
                frame.setVisible(true);
            }
        });
    }
}
