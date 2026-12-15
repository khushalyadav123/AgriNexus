package com.kisanvalue.dto;

import java.util.List;

public record DiseaseScreeningResponse(
        String symptom,
        String observations,
        List<String> recommendations,
        String disclaimer) {
}
