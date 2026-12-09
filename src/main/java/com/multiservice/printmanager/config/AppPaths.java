package com.multiservice.printmanager.config;

import java.io.File;

/** Local, per-user storage locations. */
public final class AppPaths {
    private AppPaths() { }
    public static File dataDirectory() {
        String home = System.getProperty("user.home");
        File directory = new File(home, ".multiservice-print-manager");
        if (!directory.exists()) directory.mkdirs();
        return directory;
    }
    public static File databaseFile() { return new File(dataDirectory(), "history.db"); }
    public static File settingsFile() { return new File(dataDirectory(), "settings.properties"); }
}
