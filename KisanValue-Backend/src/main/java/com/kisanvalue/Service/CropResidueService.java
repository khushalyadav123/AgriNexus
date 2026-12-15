package com.kisanvalue.Service;

//package com.kisanvalue.service;

import com.kisanvalue.dto.CropResidueRequest;
import com.kisanvalue.model.CropResidue;
import com.kisanvalue.model.ResidueStatus;
import com.kisanvalue.model.User;
import com.kisanvalue.repository.CropResidueRepository;
import com.kisanvalue.repository.ResidueCategoryRepository;
import com.kisanvalue.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class CropResidueService {

    private final CropResidueRepository residueRepository;
    private final UserRepository userRepository;
    private final ResidueCategoryRepository categoryRepository;

    public CropResidueService(
            CropResidueRepository residueRepository,
            UserRepository userRepository,
            ResidueCategoryRepository categoryRepository) {

        this.residueRepository = residueRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    // CREATE RESIDUE
    public CropResidue create(CropResidueRequest request) {

        User farmer = userRepository.findById(request.getFarmerId())
                .orElseThrow(() -> new RuntimeException("Farmer not found"));

        CropResidue residue = new CropResidue();

        residue.setMaterialName(request.getMaterialName());
        residue.setQuantity(request.getQuantity());
        residue.setUnit(request.getUnit());
        residue.setPricePerUnit(request.getPricePerUnit());
        residue.setLocation(request.getLocation());
        residue.setDescription(request.getDescription());

        residue.setFarmer(farmer);

        if (request.getCategoryId() != null) {

            categoryRepository.findById(request.getCategoryId())
                    .ifPresent(residue::setCategory);
        }

        residue.setStatus(ResidueStatus.AVAILABLE);

        return residueRepository.save(residue);
    }

    // MARKETPLACE
    public Page<CropResidue> getMarketplace(int page, int size) {

        return residueRepository.findByStatus(
                ResidueStatus.AVAILABLE,
                PageRequest.of(page, size));
    }

    // SEARCH RESIDUE
    public Page<CropResidue> search(
            String materialName,
            int page,
            int size) {

        return residueRepository
                .findByMaterialNameContainingIgnoreCaseAndStatus(
                        materialName,
                        ResidueStatus.AVAILABLE,
                        PageRequest.of(page, size));
    }

    // GET BY ID
    public CropResidue getById(Long id) {

        return residueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Residue not found"));
    }
}