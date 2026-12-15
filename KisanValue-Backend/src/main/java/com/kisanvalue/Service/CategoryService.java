package com.kisanvalue.Service;

//package com.kisanvalue.service;

import com.kisanvalue.model.ResidueCategory;
import com.kisanvalue.repository.ResidueCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final ResidueCategoryRepository categoryRepository;

    public CategoryService(ResidueCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public ResidueCategory create(ResidueCategory category) {
        return categoryRepository.save(category);
    }

    public List<ResidueCategory> getAll() {
        return categoryRepository.findAll();
    }
}
