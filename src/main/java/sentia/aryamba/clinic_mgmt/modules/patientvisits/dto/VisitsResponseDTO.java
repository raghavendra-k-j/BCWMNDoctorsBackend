package sentia.aryamba.clinic_mgmt.modules.patientvisits.dto;

import sentia.aryamba.clinic_mgmt.modules.patientvisits.entity.Visits;

public class VisitsResponseDTO {

    // Entity → DTO
    public static VisitsDTO toDTO(Visits obstetricHistory) {
        if (obstetricHistory == null) return null;

        VisitsDTO dto = new VisitsDTO();
        dto.setId(obstetricHistory.getId());
        dto.setVisVisitid(obstetricHistory.getVisVisitId());
        dto.setVisWomanId(obstetricHistory.getVisWomanId());
        dto.setVisDocId(obstetricHistory.getVisDocId());
        dto.setVisDate(obstetricHistory.getVisDate());
        dto.setVisTime(obstetricHistory.getVisTime());
        dto.setVisStatus(obstetricHistory.getVisStatus());
        dto.setVisPayment(obstetricHistory.getVisPayment());
        dto.setCreatedBy(obstetricHistory.getCreatedBy());
        dto.setCreatedDate(obstetricHistory.getCreatedDate());
        dto.setUpdatedBy(obstetricHistory.getUpdatedBy());
        dto.setUpdatedDate(obstetricHistory.getUpdatedDate());
        return dto;
    }

    // DTO → Entity
    public static Visits toEntity(VisitsDTO dto, boolean isCreate) {
        if (dto == null) return null;

        Visits visits = new Visits();

        // Only set ID if it's NOT a create operation

        if (!isCreate) {
            dto.setId(visits.getId());
        }else
            dto.setId(null);

        visits.setId(dto.getId());
        visits.setVisVisitId(dto.getVisVisitid());
        visits.setVisWomanId(dto.getVisWomanId());
        visits.setVisDocId(dto.getVisDocId());
        visits.setVisDate(dto.getVisDate());
        visits.setVisTime(dto.getVisTime());
        visits.setVisStatus(dto.getVisStatus());
        visits.setVisPayment(dto.getVisPayment());
        visits.setCreatedBy(dto.getCreatedBy());
        visits.setCreatedDate(dto.getCreatedDate());
        visits.setUpdatedBy(dto.getUpdatedBy());
        visits.setUpdatedDate(dto.getUpdatedDate());

        return visits;
    }
}
