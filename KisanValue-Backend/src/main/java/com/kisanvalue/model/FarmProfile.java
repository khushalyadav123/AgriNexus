package com.kisanvalue.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "farm_profiles")
public class FarmProfile {
    @Id
    private String profileId;

    private double areaAcres;
    private String soilType;
    private String village;
    private String state;

    public FarmProfile() {
    }

    public String getProfileId() {
        return profileId;
    }

    public void setProfileId(String profileId) {
        this.profileId = profileId;
    }

    public double getAreaAcres() {
        return areaAcres;
    }

    public void setAreaAcres(double areaAcres) {
        this.areaAcres = areaAcres;
    }

    public String getSoilType() {
        return soilType;
    }

    public void setSoilType(String soilType) {
        this.soilType = soilType;
    }

    public String getVillage() {
        return village;
    }

    public void setVillage(String village) {
        this.village = village;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }
}
