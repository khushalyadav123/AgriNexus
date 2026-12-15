package com.kisanvalue.Service;

import com.kisanvalue.dto.MandiRate;
import com.kisanvalue.dto.MandiRatesResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class MandiService {
    private static final Map<String, List<MandiRate>> RATES = Map.of(
            "wheat", List.of(
                    new MandiRate("Kanpur Mandi", 2400, 2600, 2500, "+6%"),
                    new MandiRate("Unnao Mandi", 2300, 2550, 2450, "+4%"),
                    new MandiRate("Lucknow Mandi", 2350, 2580, 2480, "+2%")
            ),
            "potato", List.of(
                    new MandiRate("Kanpur Mandi", 900, 1400, 1150, "+3%"),
                    new MandiRate("Unnao Mandi", 850, 1350, 1100, "+1%"),
                    new MandiRate("Lucknow Mandi", 950, 1450, 1200, "-1%")
            )
    );

    public MandiRatesResponse findRates(String crop, String state, String district) {
        if (crop == null || crop.isBlank()) {
            throw new IllegalArgumentException("crop is required");
        }
        if (state == null || !state.equalsIgnoreCase("Uttar Pradesh")) {
            throw new IllegalArgumentException("Rates are currently available for Uttar Pradesh only");
        }
        if (district == null || !Set.of("kanpur", "lucknow").contains(district.trim().toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Supported districts are Kanpur and Lucknow");
        }

        List<MandiRate> allRates = RATES.get(crop.trim().toLowerCase(Locale.ROOT));
        if (allRates == null) {
            throw new IllegalArgumentException("Sample rates are available for Wheat and Potato");
        }
        String normalizedDistrict = district.trim().toLowerCase(Locale.ROOT);
        List<MandiRate> rates = normalizedDistrict.equals("lucknow")
                ? allRates.stream().filter(rate -> rate.mandiName().equals("Lucknow Mandi")).toList()
                : allRates;
        return new MandiRatesResponse(
                "Indicative demo rates only (not live APMC data); verify prices with the local mandi before trading.",
                rates);
    }
}
