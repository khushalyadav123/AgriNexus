package com.kisanvalue.repository;

import com.kisanvalue.model.CropResidue;
import com.kisanvalue.model.ResidueStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CropResidueRepository extends JpaRepository<CropResidue, Long> {
    Page<CropResidue> findByStatus(ResidueStatus status, Pageable pageable);
    Page<CropResidue> findByMaterialNameContainingIgnoreCaseAndStatus(
            String materialName, ResidueStatus status, Pageable pageable);
}
