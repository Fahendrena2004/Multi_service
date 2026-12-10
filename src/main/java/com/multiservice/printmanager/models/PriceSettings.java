package com.multiservice.printmanager.models;

/** Pricing and color detection tolerance. */
public final class PriceSettings {
    private final long colorPagePrice;
    private final long blackWhitePagePrice;
    private final long scanPrice;
    private final long bindingPrice;
    private final long photocopyColorPrice;
    private final long photocopyBwPrice;
    private final int colorThresholdPercent;
    private final int channelTolerance;

    public PriceSettings(long colorPagePrice, long blackWhitePagePrice, int colorThresholdPercent, int channelTolerance) {
        this(colorPagePrice, blackWhitePagePrice, 300, 1500, colorPagePrice, blackWhitePagePrice, colorThresholdPercent, channelTolerance);
    }

    public PriceSettings(long colorPagePrice, long blackWhitePagePrice, long scanPrice, long bindingPrice,
                         long photocopyColorPrice, long photocopyBwPrice, int colorThresholdPercent, int channelTolerance) {
        if (colorPagePrice < 0 || blackWhitePagePrice < 0 || scanPrice < 0 || bindingPrice < 0
                || photocopyColorPrice < 0 || photocopyBwPrice < 0
                || colorThresholdPercent < 0 || colorThresholdPercent > 100
                || channelTolerance < 0 || channelTolerance > 255) {
            throw new IllegalArgumentException("Paramètres invalides");
        }
        this.colorPagePrice = colorPagePrice;
        this.blackWhitePagePrice = blackWhitePagePrice;
        this.scanPrice = scanPrice;
        this.bindingPrice = bindingPrice;
        this.photocopyColorPrice = photocopyColorPrice;
        this.photocopyBwPrice = photocopyBwPrice;
        this.colorThresholdPercent = colorThresholdPercent;
        this.channelTolerance = channelTolerance;
    }

    public long getColorPagePrice() { return colorPagePrice; }
    public long getBlackWhitePagePrice() { return blackWhitePagePrice; }
    public long getScanPrice() { return scanPrice; }
    public long getBindingPrice() { return bindingPrice; }
    public long getPhotocopyColorPrice() { return photocopyColorPrice; }
    public long getPhotocopyBwPrice() { return photocopyBwPrice; }
    public int getColorThresholdPercent() { return colorThresholdPercent; }
    public int getChannelTolerance() { return channelTolerance; }
}
