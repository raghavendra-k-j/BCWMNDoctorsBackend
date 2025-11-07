package sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.dto;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.entity.ObstetricHistory;

@Getter
@Setter
public class ObstetricHistoryResponseDTO {

    // Entity → DTO
    public static ObstetricHistoryDTO toDTO(ObstetricHistory obstetricHistory) {
        if (obstetricHistory == null) return null;

        ObstetricHistoryDTO dto = new ObstetricHistoryDTO();
        dto.setId(obstetricHistory.getId());
        dto.setObsWomanid(obstetricHistory.getObsWomanid());
        dto.setObsYear(obstetricHistory.getObsYear());
        dto.setObsAntenatal(obstetricHistory.getObsAntenatal());
        dto.setObsModeofDelivery(obstetricHistory.getObsModeofdelivery());
        dto.setObsSex(obstetricHistory.getObsSex());
        dto.setObsWeight(obstetricHistory.getObsWeight());
        dto.setObsRemarks(obstetricHistory.getObsRemarks());
        dto.setCreatedBy(obstetricHistory.getCreatedBy());
        dto.setCreatedAt(obstetricHistory.getCreatedAt());
        dto.setUpdatedBy(obstetricHistory.getUpdatedBy());
        dto.setUpdatedAt(obstetricHistory.getUpdatedAt());
        return dto;
    }

    // DTO → Entity
    public static ObstetricHistory toEntity(ObstetricHistoryDTO dto, boolean isCreate) {
        if (dto == null) return null;

        ObstetricHistory obstetricHistory = new ObstetricHistory();

        // Only set ID if it's NOT a create operation

        if (!isCreate) {
            obstetricHistory.setId(dto.getId());
        }else
            obstetricHistory.setId(null);

        obstetricHistory.setObsWomanid(dto.getObsWomanid());
        obstetricHistory.setObsYear(dto.getObsYear());
        obstetricHistory.setObsAntenatal(dto.getObsAntenatal());
        obstetricHistory.setObsModeofdelivery(dto.getObsModeofDelivery());
        obstetricHistory.setObsSex(dto.getObsSex());
        obstetricHistory.setObsWeight(dto.getObsWeight());
        obstetricHistory.setObsRemarks(dto.getObsRemarks());
        obstetricHistory.setCreatedBy(dto.getCreatedBy());
        obstetricHistory.setCreatedAt(dto.getCreatedAt());
        obstetricHistory.setUpdatedBy(dto.getUpdatedBy());
        obstetricHistory.setUpdatedAt(dto.getUpdatedAt());

        return obstetricHistory;
    }
}
