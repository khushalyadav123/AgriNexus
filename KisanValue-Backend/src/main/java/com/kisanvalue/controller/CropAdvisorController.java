package com.kisanvalue.controller;

import com.kisanvalue.Service.CropAdvisorService;
import com.kisanvalue.dto.CropRecommendation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/crop-advisor")
public class CropAdvisorController {

    private final CropAdvisorService cropAdvisorService;

    public CropAdvisorController(CropAdvisorService cropAdvisorService) {
        this.cropAdvisorService = cropAdvisorService;
    }

    @GetMapping("/recommendations")
    public List<CropRecommendation> getRecommendations(
            @RequestParam String soilType,
            @RequestParam String season) {
        return cropAdvisorService.recommend(soilType, season);
    }
}
