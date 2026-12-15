package com.kisanvalue.dto;

public record FarmProfileResponse(
        String profileId,
        Double areaAcres,
        String soilType,
        String village,
        String state) {
}
