package sentia.aryamba.clinic_mgmt.modules.patientlabrecords.dto;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.patientlabrecords.entity.LabRecords;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.dto.ObstetricHistoryDTO;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.entity.ObstetricHistory;

@Getter
@Setter
public class LabRecordResponseDTO {

    // Entity → DTO
    public static LabRecordDTO toDTO(LabRecords labRecords) {
        if (labRecords == null) return null;

        LabRecordDTO dto = new LabRecordDTO();
        dto.setId(labRecords.getId());
        dto.setLabTestId(labRecords.getLabTestId());
        dto.setVisWomanId(labRecords.getVisWomanId());
        dto.setLabTestName(labRecords.getLabTestName());
        dto.setLabDate(labRecords.getLabDate());
        dto.setLabConductedByName(labRecords.getLabConductedByName());
        dto.setLabSuggestedBy(labRecords.getLabSuggestedBy());
        dto.setLabReportPath(labRecords.getLabReportPath());
        dto.setLabPaymentStatus(labRecords.getLabPaymentStatus());
        dto.setCreatedBy(labRecords.getCreatedBy());
        dto.setCreatedAt(labRecords.getCreatedAt());
        dto.setUpdatedBy(labRecords.getUpdatedBy());
        dto.setUpdatedAt(labRecords.getUpdatedAt());
        return dto;
    }

    // DTO → Entity
    public static LabRecords toEntity(LabRecordDTO dto, boolean isCreate) {
        if (dto == null) return null;

        LabRecords labRecords = new LabRecords();

        // Only set ID if it's NOT a create operation

        if (!isCreate) {
            dto.setId(labRecords.getId());
        }else
            dto.setId(null);

        labRecords.setLabTestId(dto.getLabTestId());
        labRecords.setVisWomanId(dto.getVisWomanId());
        labRecords.setLabTestName(dto.getLabTestName());
        labRecords.setLabDate(dto.getLabDate());
        labRecords.setLabConductedByName(dto.getLabConductedByName());
        labRecords.setLabSuggestedBy(dto.getLabSuggestedBy());
        labRecords.setLabReportPath(dto.getLabReportPath());
        labRecords.setLabPaymentStatus(dto.getLabPaymentStatus());
        labRecords.setCreatedBy(dto.getCreatedBy());
        labRecords.setCreatedAt(dto.getCreatedAt());
        labRecords.setUpdatedBy(dto.getUpdatedBy());
        labRecords.setUpdatedAt(dto.getUpdatedAt());

        return labRecords;
    }
}
