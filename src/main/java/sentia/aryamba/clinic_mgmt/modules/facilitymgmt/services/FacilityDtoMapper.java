package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;

import java.util.Optional;

/**
 * Mapper for converting FacilityEntity to FacilityDetails DTO.
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class FacilityDtoMapper {

    private final FacilityRepo facilityRepo;

    /**
     * Maps a FacilityEntity to a FacilityDetails DTO.
     * Code Review: COMPLETED
     */
    public FacilityDetails mapToDetails(@NotNull FacilityEntity entity) {
        FacilityDetails details = new FacilityDetails();

        details.setFacilityId(entity.getFacilityId());
        
        details.setName(entity.getName());
        details.setBrandName(entity.getBrandName());
        details.setType(entity.getType());
        details.setLogo(entity.getLogo());

        details.setAddressLine1(entity.getAddressLine1());
        details.setAddressLandmark(entity.getAddressLandmark());
        details.setCity(entity.getCity());
        details.setState(entity.getState());
        details.setPincode(entity.getPincode());
        details.setCountry(entity.getCountry());

        details.setContactNumber(entity.getContactNumber());
        details.setWebsite(entity.getWebsite());
        details.setEmail(entity.getEmail());

        details.setAbbrevation(entity.getAbbrevation());
        details.setPrintableName(entity.getPrintableName());
        details.setTeleconsultationPhone(entity.getTeleconsultationPhone());

        details.setIsActive(entity.getIsActive());
        details.setActivatedAt(entity.getActivatedAt());
        details.setInactivatedAt(entity.getInactivatedAt());
        details.setInactivatedReason(entity.getInactivatedReason());

        details.setCreatedAt(entity.getCreatedAt());
        details.setUpdatedAt(entity.getUpdatedAt());

        return details;
    }

    /**
     * Maps a FacilityEntity to a FacilityDetails DTO by ID.
     * Code Review: COMPLETED
     */
    public FacilityDetails mapToDetails(@NotNull Long facilityId) {
        Optional<FacilityEntity> entity = facilityRepo.findById(facilityId);
        return entity.map(this::mapToDetails).orElse(null);
    }
}
