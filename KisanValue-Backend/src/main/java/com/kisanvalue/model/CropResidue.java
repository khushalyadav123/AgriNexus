package com.kisanvalue.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "crop_residues")
public class CropResidue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String materialName;

    @Positive
    private Double quantity;

    @NotBlank
    private String unit;

    @PositiveOrZero
    private Double pricePerUnit;

    @NotBlank
    private String location;

    private String description;

    @Enumerated(EnumType.STRING)
    private ResidueStatus status = ResidueStatus.AVAILABLE;

    @ManyToOne
    @JoinColumn(name = "farmer_id", nullable = false)
    private User farmer;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private ResidueCategory category;

    public CropResidue() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMaterialName() { return materialName; }
    public void setMaterialName(String materialName) { this.materialName = materialName; }
    public Double getQuantity() { return quantity; }
    public void setQuantity(Double quantity) { this.quantity = quantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public Double getPricePerUnit() { return pricePerUnit; }
    public void setPricePerUnit(Double pricePerUnit) { this.pricePerUnit = pricePerUnit; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public ResidueStatus getStatus() { return status; }
    public void setStatus(ResidueStatus status) { this.status = status; }
    public User getFarmer() { return farmer; }
    public void setFarmer(User farmer) { this.farmer = farmer; }
    public ResidueCategory getCategory() { return category; }
    public void setCategory(ResidueCategory category) { this.category = category; }
}
