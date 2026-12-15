package com.kisanvalue.controller;

import com.kisanvalue.Service.FarmProfileService;
import com.kisanvalue.dto.FarmProfileRequest;
import com.kisanvalue.dto.FarmProfileResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/farms")
public class FarmProfileController {
    private final FarmProfileService farmProfileService;

    public FarmProfileController(FarmProfileService farmProfileService) {
        this.farmProfileService = farmProfileService;
    }

    @GetMapping("/{profileId}")
    public FarmProfileResponse get(@PathVariable UUID profileId) {
        return farmProfileService.get(profileId);
    }

    @PutMapping("/{profileId}")
    public FarmProfileResponse save(
            @PathVariable UUID profileId,
            @Valid @RequestBody FarmProfileRequest request) {
        return farmProfileService.save(profileId, request);
    }
}
