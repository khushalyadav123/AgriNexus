package com.kisanvalue.controller;

import com.kisanvalue.Service.DiseaseScreeningService;
import com.kisanvalue.dto.DiseaseScreeningResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/disease-detection")
public class DiseaseDetectionController {
    private final DiseaseScreeningService screeningService;

    public DiseaseDetectionController(DiseaseScreeningService screeningService) {
        this.screeningService = screeningService;
    }

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DiseaseScreeningResponse analyze(@RequestParam("image") MultipartFile image) {
        return screeningService.screen(image);
    }
}
