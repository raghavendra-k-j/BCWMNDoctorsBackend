package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import lombok.Data;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportDTO;

@Data
public class FacilityListDTO {

    private Long facilityId;
    private String name;
    private String type;
    private String phone;
    private String city;
    private Boolean isActive;

    // Entity → DTO
    public static FacilityListDTO toDTO(FacilityEntity entity) {
        if (entity == null) return null;

        FacilityListDTO dto = new FacilityListDTO();
        dto.setFacilityId(entity.getFacilityId());
        dto.setName(entity.getName());
        dto.setType(entity.getType());
        dto.setPhone(entity.getPhone());
        dto.setCity(entity.getPhone());
        dto.setIsActive(entity.getIsActive());
        return dto;
    }

}
