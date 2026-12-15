package com.kisanvalue.Service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MandiServiceTest {
    private final MandiService service = new MandiService();

    @Test
    void returnsIndicativeWheatRatesForKanpur() {
        var response = service.findRates("Wheat", "Uttar Pradesh", "Kanpur");

        assertEquals(3, response.rates().size());
        assertEquals("Kanpur Mandi", response.rates().getFirst().mandiName());
        assertTrue(response.dataNote().contains("not live APMC data"));
    }

    @Test
    void rejectsUnsupportedCrop() {
        assertThrows(IllegalArgumentException.class,
                () -> service.findRates("Rice", "Uttar Pradesh", "Kanpur"));
    }
}
