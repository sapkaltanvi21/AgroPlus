package com.controller;

import java.util.ArrayList;
import java.util.List;

import com.dao.CropGuideDao;
import com.model.CropGuideModel;

public class CropGuideController {

    private final CropGuideDao dao = new CropGuideDao();

    public void save(CropGuideModel guide) {
        dao.save(guide);
    }

    public List<CropGuideModel> getAll() {
        return dao.getAll();
    }

    public List<CropGuideModel> getVerified() {
        List<CropGuideModel> guides = builtInGuides();
        try {
            for (CropGuideModel saved : dao.getVerified()) {
                guides.removeIf(guide -> guide.getCropName().equalsIgnoreCase(saved.getCropName())
                        && guide.getDistrict().equalsIgnoreCase(saved.getDistrict()));
                guides.add(saved);
            }
        } catch (RuntimeException ex) {
            // Keep the built-in source-backed guides available if Firestore is offline.
        }
        return guides;
    }

    private List<CropGuideModel> builtInGuides() {
        List<CropGuideModel> guides = new ArrayList<>();
        String maharashtraSource = "Maharashtra AgriX crop season: https://mahaagx.maharashtra.gov.in/stories/crop/";
        String localTemp = "Use the current IMD district crop-weather calendar; no single statewide range.";
        String localConditions = "Confirm variety, district, rainfall and soil moisture with the local KVK before sowing.";

        addSeasonGuide(guides, "Soybean", "Kharif (June-October)", maharashtraSource, localTemp, localConditions);
        addSeasonGuide(guides, "Rice", "Kharif (June-October)", maharashtraSource, localTemp, localConditions);
        addSeasonGuide(guides, "Cotton", "Kharif (June-October)", maharashtraSource, localTemp, localConditions);
        addSeasonGuide(guides, "Tur / Pigeonpea", "Kharif (June-October)", maharashtraSource, localTemp, localConditions);
        addSeasonGuide(guides, "Maize", "Kharif (June-October)", maharashtraSource, localTemp, localConditions);
        addSeasonGuide(guides, "Groundnut", "Kharif (June-October)", maharashtraSource, localTemp, localConditions);
        addSeasonGuide(guides, "Wheat", "Rabi (October-April)", maharashtraSource, localTemp, localConditions);
        addSeasonGuide(guides, "Chickpea", "Rabi (October-April)", maharashtraSource, localTemp, localConditions);
        addSeasonGuide(guides, "Mustard", "Rabi (October-April)", maharashtraSource, localTemp, localConditions);
        addSeasonGuide(guides, "Rabi Jowar", "Rabi (October-April)", maharashtraSource, localTemp, localConditions);
        addSeasonGuide(guides, "Safflower", "Rabi (October-April)", maharashtraSource, localTemp, localConditions);
        addSeasonGuide(guides, "Watermelon", "Summer (February-June)", maharashtraSource, localTemp, localConditions);
        addSeasonGuide(guides, "Green gram", "Summer (February-June)", maharashtraSource, localTemp, localConditions);
        addSeasonGuide(guides, "Summer Maize", "Summer (February-June)", maharashtraSource, localTemp, localConditions);

        CropGuideModel dragonFruit = guide(
                "Dragon Fruit", "Maharashtra and other suitable regions",
                "Summer monsoon (June-August)", "June-August planting window",
                "Average 20-29°C; tolerates short periods outside this range",
                "Plant in full sun and well-drained soil; avoid waterlogging.",
                "Vikaspedia package of practices: https://egovernance.vikaspedia.in/viewcontent/agriculture/crop-production/package-of-practices/fruits-1/dragon-fruit?lgn=en"
        );
        guides.add(dragonFruit);

        CropGuideModel oyster = guide(
                "Oyster Mushroom", "Controlled growing room; check local setup",
                "November-February (source-specific seasonal guidance)",
                "November-February; room conditions matter more than outdoor season",
                "20-30°C; relative humidity 80-85%",
                "Maintain high humidity, clean substrate and suitable light; control room temperature.",
                "ICAR-CIWA mushroom production: https://www.ciwa.icar.gov.in/gks/mushroom-production"
        );
        guides.add(oyster);
        return guides;
    }

    private void addSeasonGuide(
            List<CropGuideModel> guides,
            String crop,
            String season,
            String source,
            String temperature,
            String conditions
    ) {
        guides.add(guide(
                crop,
                "Maharashtra (state-level season; confirm district advice)",
                season,
                season + "; exact sowing date varies by district and variety",
                temperature,
                conditions,
                source + " | IMD: https://agromet.imd.gov.in/weather-crop-calendar/"
        ));
    }

    private CropGuideModel guide(
            String crop,
            String district,
            String season,
            String sowingWindow,
            String temperature,
            String conditions,
            String source
    ) {
        CropGuideModel guide = new CropGuideModel();
        guide.setId("builtin_" + crop.toLowerCase().replaceAll("[^a-z0-9]+", "_"));
        guide.setCropName(crop);
        guide.setVariety("");
        guide.setDistrict(district);
        guide.setSeason(season);
        guide.setSowingWindow(sowingWindow);
        guide.setTemperatureRange(temperature);
        guide.setGrowingConditions(conditions);
        guide.setSource(source);
        guide.setVerified(true);
        return guide;
    }
}
