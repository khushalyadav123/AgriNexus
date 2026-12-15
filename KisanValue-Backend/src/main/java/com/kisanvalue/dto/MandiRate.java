package com.kisanvalue.dto;

public record MandiRate(
        String mandiName,
        double minimumPrice,
        double maximumPrice,
        double modalPrice,
        String trend) {
}
