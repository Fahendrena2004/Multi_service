package com.multiservice.printmanager.services;

import com.multiservice.printmanager.models.PriceSettings;

public class PriceService {
    private final SettingsService settingsService;
    public PriceService(SettingsService settingsService) { this.settingsService = settingsService; }
    public PriceSettings getSettings() { return settingsService.load(); }
    public long calculate(int colorPages, int blackWhitePages) {
        PriceSettings p = getSettings();
        return Math.addExact(Math.multiplyExact((long) colorPages, p.getColorPagePrice()),
                Math.multiplyExact((long) blackWhitePages, p.getBlackWhitePagePrice()));
    }
    public void save(PriceSettings settings) throws Exception { settingsService.save(settings); }
}
