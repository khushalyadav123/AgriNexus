package com.kisanvalue.Service;

import com.kisanvalue.dto.FarmProfileRequest;
import com.kisanvalue.dto.FarmProfileResponse;
import com.kisanvalue.model.FarmProfile;
import com.kisanvalue.repository.FarmProfileRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class FarmProfileService {
    private final FarmProfileRepository repository;

    public FarmProfileService(FarmProfileRepository repository) {
        this.repository = repository;
    }

    public FarmProfileResponse get(UUID profileId) {
        return repository.findById(profileId.toString())
                .map(this::toResponse)
                .orElseGet(() -> new FarmProfileResponse(profileId.toString(), null, null, null, null));
    }

    public FarmProfileResponse save(UUID profileId, FarmProfileRequest request) {
        FarmProfile profile = repository.findById(profileId.toString()).orElseGet(FarmProfile::new);
        profile.setProfileId(profileId.toString());
        profile.setAreaAcres(request.areaAcres());
        profile.setSoilType(request.soilType().trim());
        profile.setVillage(request.village().trim());
        profile.setState(request.state().trim());
        return toResponse(repository.save(profile));
    }

    private FarmProfileResponse toResponse(FarmProfile profile) {
        return new FarmProfileResponse(
                profile.getProfileId(),
                profile.getAreaAcres(),
                profile.getSoilType(),
                profile.getVillage(),
                profile.getState());
    }
}
