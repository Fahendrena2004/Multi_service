package com.multiservice.printmanager.services;

import java.sql.SQLException;
import java.util.Locale;

/** Detects common SQLite and filesystem disk-full errors. */
public final class StorageErrorHelper {
    private StorageErrorHelper() { }

    public static boolean isDiskFull(Throwable error) {
        for (Throwable current = error; current != null; current = current.getCause()) {
            if (current instanceof SQLException && ((((SQLException) current).getErrorCode() & 0xff) == 13)) return true;
            String message = current.getMessage();
            if (message == null) continue;
            String normalized = message.toLowerCase(Locale.ROOT);
            if (normalized.contains("sqlite_full") || normalized.contains("database or disk is full")
                    || normalized.contains("disk is full") || normalized.contains("no space left")
                    || normalized.contains("not enough space")) return true;
        }
        return false;
    }

    public static String diskFullMessage() {
        return "L’espace disque semble insuffisant. Libérez de l’espace, puis réessayez.";
    }
}
