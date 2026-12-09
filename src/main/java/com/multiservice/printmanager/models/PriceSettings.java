package com.multiservice.printmanager.models;

/** Pricing and color detection tolerance. */
public final class PriceSettings {
    private final long colorPagePrice;
    private final long blackWhitePagePrice;
    private final int colorThresholdPercent;
    private final int channelTolerance;
    public PriceSettings(long colorPagePrice, long blackWhitePagePrice, int colorThresholdPercent, int channelTolerance) {
        if (colorPagePrice < 0 || blackWhitePagePrice < 0 || colorThresholdPercent < 0 || colorThresholdPercent > 100 || channelTolerance < 0 || channelTolerance > 255)
            throw new IllegalArgumentException("Paramètres invalides");
        this.colorPagePrice = colorPagePrice; this.blackWhitePagePrice = blackWhitePagePrice;
        this.colorThresholdPercent = colorThresholdPercent; this.channelTolerance = channelTolerance;
    }
    public long getColorPagePrice() { return colorPagePrice; }
    public long getBlackWhitePagePrice() { return blackWhitePagePrice; }
    public int getColorThresholdPercent() { return colorThresholdPercent; }
    public int getChannelTolerance() { return channelTolerance; }
}
