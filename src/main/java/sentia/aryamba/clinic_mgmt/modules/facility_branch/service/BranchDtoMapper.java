package sentia.aryamba.clinic_mgmt.modules.facility_branch.service;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.models.BranchDetails;

/**
 * Shared Dto Mapper for Branch related entities and DTOs.
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class BranchDtoMapper {

    /**
     * Maps BranchEntity to BranchDetails DTO.
     * Code Review: COMPLETED
     */
    public BranchDetails mapToDetails(@NotNull BranchEntity entity) {
        BranchDetails details = new BranchDetails();
        details.setBranchId(entity.getBranchId());
        details.setFacilityId(entity.getFacilityId());
        details.setType(entity.getType());

        details.setName(entity.getName());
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

        details.setIsActive(entity.getIsActive());
        details.setActivatedAt(entity.getActivatedAt());
        details.setInactivatedAt(entity.getInactivatedAt());
        details.setInactivatedReason(entity.getInactivatedReason());

        details.setCreatedAt(entity.getCreatedAt());
        details.setUpdatedAt(entity.getUpdatedAt());

        return details;
    }

}
