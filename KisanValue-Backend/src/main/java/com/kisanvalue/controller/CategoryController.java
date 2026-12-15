package com.kisanvalue.controller;

import com.kisanvalue.Service.CategoryService;
import com.kisanvalue.model.ResidueCategory;
//import com.kisanvalue.service.CategoryService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @PostMapping
    public ResidueCategory create(
            @Valid @RequestBody ResidueCategory category) {

        return service.create(category);
    }

    @GetMapping
    public List<ResidueCategory> getAll() {

        return service.getAll();
    }
}
