package com.multiservice.printmanager.services;

import com.multiservice.printmanager.config.AppPaths;
import com.multiservice.printmanager.models.PriceSettings;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

/** Reads and persists local application settings. */
public class SettingsService {
    public PriceSettings load() {
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream(AppPaths.settingsFile())) { p.load(in); }
        catch (Exception ignored) { }
        long color = number(p, "price.color", 500);
        long bw = number(p, "price.bw", 100);
        return new PriceSettings(
                color,
                bw,
                number(p, "price.scan", 300),
                number(p, "price.binding", 1500),
                number(p, "price.photocopyColor", color),
                number(p, "price.photocopyBw", bw),
                (int) number(p, "detection.thresholdPercent", 0),
                (int) number(p, "detection.channelTolerance", 24));
    }

    public void save(PriceSettings settings) throws Exception {
        Properties p = new Properties();
        p.setProperty("price.color", String.valueOf(settings.getColorPagePrice()));
        p.setProperty("price.bw", String.valueOf(settings.getBlackWhitePagePrice()));
        p.setProperty("price.scan", String.valueOf(settings.getScanPrice()));
        p.setProperty("price.binding", String.valueOf(settings.getBindingPrice()));
        p.setProperty("price.photocopyColor", String.valueOf(settings.getPhotocopyColorPrice()));
        p.setProperty("price.photocopyBw", String.valueOf(settings.getPhotocopyBwPrice()));
        p.setProperty("detection.thresholdPercent", String.valueOf(settings.getColorThresholdPercent()));
        p.setProperty("detection.channelTolerance", String.valueOf(settings.getChannelTolerance()));
        try (FileOutputStream out = new FileOutputStream(AppPaths.settingsFile())) { p.store(out, "MultiService"); }
    }

    private long number(Properties p, String key, long fallback) {
        try { return Long.parseLong(p.getProperty(key, String.valueOf(fallback))); }
        catch (NumberFormatException e) { return fallback; }
    }
}
