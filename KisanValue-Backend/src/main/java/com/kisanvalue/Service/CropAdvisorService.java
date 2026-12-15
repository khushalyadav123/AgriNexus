package com.kisanvalue.Service;

import com.kisanvalue.dto.CropRecommendation;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class CropAdvisorService {

    private static final Map<String, Set<String>> SOIL_CROPS = Map.of(
            "loamy", Set.of("Wheat", "Potato", "Chickpea", "Maize", "Rice", "Soybean"),
            "clay", Set.of("Wheat", "Rice", "Chickpea", "Mustard"),
            "sandy", Set.of("Barley", "Mustard", "Pearl Millet", "Maize")
    );

    private static final Map<String, List<CropRecommendation>> SEASON_CROPS = Map.of(
            "rabi", List.of(
                    new CropRecommendation("Wheat", "18-25 quintal", "120-150", "October-December", "Use a locally recommended variety and soil-test-based fertilizer."),
                    new CropRecommendation("Mustard", "5-8 quintal", "110-145", "October-November", "Suitable for a cool, relatively dry growing season."),
                    new CropRecommendation("Chickpea", "4-8 quintal", "100-140", "October-November", "Avoid waterlogging; confirm the variety suits your district."),
                    new CropRecommendation("Potato", "80-120 quintal", "90-120", "October-November", "Needs well-drained soil and reliable irrigation."),
                    new CropRecommendation("Barley", "12-20 quintal", "120-140", "October-November", "Can be considered in lighter soils; check local market demand.")
            ),
            "kharif", List.of(
                    new CropRecommendation("Rice", "15-25 quintal", "120-150", "June-July", "Needs reliable water; avoid where irrigation or rainfall is insufficient."),
                    new CropRecommendation("Maize", "15-25 quintal", "90-120", "June-July", "Ensure drainage during heavy rain and select a locally suitable hybrid."),
                    new CropRecommendation("Soybean", "6-12 quintal", "90-120", "June-July", "Best considered where seasonal rainfall and drainage are adequate."),
                    new CropRecommendation("Pearl Millet", "8-15 quintal", "75-100", "June-July", "Often a practical option for hotter, lower-rainfall conditions.")
            )
    );

    public List<CropRecommendation> recommend(String soilType, String season) {
        String normalizedSoil = soilType.trim().toLowerCase(Locale.ROOT);
        String normalizedSeason = season.trim().toLowerCase(Locale.ROOT);

        Set<String> suitableCrops = SOIL_CROPS.get(normalizedSoil);
        if (suitableCrops == null) {
            throw new IllegalArgumentException("soilType must be Loamy, Clay, or Sandy");
        }

        List<CropRecommendation> seasonalCrops = SEASON_CROPS.get(normalizedSeason);
        if (seasonalCrops == null) {
            throw new IllegalArgumentException("season must be Rabi or Kharif");
        }

        List<CropRecommendation> matches = seasonalCrops.stream()
                .filter(crop -> suitableCrops.contains(crop.name()))
                .toList();

        if (matches.isEmpty()) {
            throw new IllegalArgumentException("No recommendations found for the selected soil and season");
        }
        return matches;
    }
}
