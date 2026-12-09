package com.multiservice.printmanager.services;

import com.multiservice.printmanager.models.PriceSettings;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class PriceServiceTest {
    @Test public void computesAmountFromPerPageRates() {
        SettingsService settings = new SettingsService() {
            @Override public PriceSettings load() { return new PriceSettings(500, 100, 0, 24); }
        };
        assertEquals(11000, new PriceService(settings).calculate(15, 35));
    }
}
