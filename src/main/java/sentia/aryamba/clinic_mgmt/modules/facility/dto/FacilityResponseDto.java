package sentia.aryamba.clinic_mgmt.modules.facility.dto;


import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;

public class FacilityResponseDto {

    // Entity → DTO
    public static FacilityDTO toDTO(Facility facility) {
        if (facility == null) return null;

        FacilityDTO dto = new FacilityDTO();
        dto.setFacilityId(facility.getFacilityId());
        dto.setFacilityName(facility.getFacilityName());
        dto.setFacilityType(facility.getFacilityType());
        dto.setFacilityLogo(facility.getFacilityLogo());
        dto.setAddressLine1(facility.getAddressLine1());
        dto.setAddressLandmark(facility.getAddressLandmark());
        dto.setCity(facility.getCity());
        dto.setState(facility.getState());
        dto.setPincode(facility.getPincode());
        dto.setCountry(facility.getCountry());
        dto.setContactNumber(facility.getContactNumber());
        dto.setWebsite(facility.getWebsite());
        dto.setEmail(facility.getEmail());
        dto.setIsActive(facility.getIsActive());
        dto.setActivatedAt(facility.getActivatedAt());
        dto.setInactivatedAt(facility.getInactivatedAt());
        dto.setInactiveReason(facility.getInactiveReason());
        dto.setCreatedBy(facility.getCreatedBy());
        dto.setCreatedDate(facility.getCreatedDate());
        dto.setUpdatedBy(facility.getUpdatedBy());
        dto.setUpdatedDate(facility.getUpdatedDate());

        return dto;
    }

    // DTO → Entity
    public static Facility toEntity(FacilityDTO dto, boolean isCreate) {
        if (dto == null) return null;

        Facility facility = new Facility();

        // Only set ID if it's NOT a create operation
        if (!isCreate) {
            facility.setFacilityId(dto.getFacilityId());
        }else
            facility.setFacilityId(null);

        facility.setFacilityName(dto.getFacilityName());
        facility.setFacilityType(dto.getFacilityType());
        facility.setFacilityLogo(dto.getFacilityLogo());
        facility.setAddressLine1(dto.getAddressLine1());
        facility.setAddressLandmark(dto.getAddressLandmark());
        facility.setCity(dto.getCity());
        facility.setState(dto.getState());
        facility.setPincode(dto.getPincode());
        facility.setCountry(dto.getCountry());
        facility.setContactNumber(dto.getContactNumber());
        facility.setWebsite(dto.getWebsite());
        facility.setEmail(dto.getEmail());
        facility.setIsActive(dto.getIsActive());
        facility.setActivatedAt(dto.getActivatedAt());
        facility.setInactivatedAt(dto.getInactivatedAt());
        facility.setInactiveReason(dto.getInactiveReason());
        facility.setCreatedBy(dto.getCreatedBy());
        facility.setCreatedDate(dto.getCreatedDate());
        facility.setUpdatedBy(dto.getUpdatedBy());
        facility.setUpdatedDate(dto.getUpdatedDate());

        return facility;
    }
}

