package com.multiservice.printmanager;

import com.multiservice.printmanager.database.DatabaseManager;
import com.multiservice.printmanager.services.DocumentService;
import com.multiservice.printmanager.services.PriceService;
import com.multiservice.printmanager.services.SettingsService;
import com.multiservice.printmanager.services.StorageErrorHelper;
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
                try { database.initialize(); }
                catch (Exception error) {
                    String message = StorageErrorHelper.isDiskFull(error)
                            ? StorageErrorHelper.diskFullMessage() + " Impossible d’initialiser l’historique."
                            : error.getMessage();
                    javax.swing.JOptionPane.showMessageDialog(null, message, "Erreur de stockage", javax.swing.JOptionPane.ERROR_MESSAGE);
                    return;
                }
                MainFrame frame = new MainFrame(new DocumentService(), new PriceService(new SettingsService()), database);
                frame.setVisible(true);
            }
        });
    }
}
