package com.kisanvalue.controller;

import com.kisanvalue.Service.CropResidueService;

//package com.kisanvalue.controller;

import com.kisanvalue.dto.CropResidueRequest;
import com.kisanvalue.model.CropResidue;
//import com.kisanvalue.service.CropResidueService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/residues")
public class CropResidueController {

    private final CropResidueService service;

    public CropResidueController(CropResidueService service) {
        this.service = service;
    }

    @PostMapping
    public CropResidue create(
            @Valid @RequestBody CropResidueRequest request) {

        return service.create(request);
    }

    @GetMapping
    public Page<CropResidue> marketplace(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return service.getMarketplace(page, size);
    }

    @GetMapping("/search")
    public Page<CropResidue> search(
            @RequestParam String materialName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return service.search(materialName, page, size);
    }

    @GetMapping("/{id}")
    public CropResidue getById(
            @PathVariable Long id) {

        return service.getById(id);
    }
}
