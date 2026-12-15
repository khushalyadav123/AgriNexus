package com.kisanvalue.dto;

public record CropRecommendation(
        String name,
        String expectedYieldPerAcre,
        String durationDays,
        String sowingWindow,
        String advisory) {
}
