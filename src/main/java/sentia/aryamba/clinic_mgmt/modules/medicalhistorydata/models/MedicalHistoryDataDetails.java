package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionDetailsDTO;

@Getter
@Setter
public class MedicalHistoryDataDetails {

    private Integer medicalHistoryDataId;
    private Long facilityId;
    private Long branchId;
    private String patientId;
    private Integer visitId;
    private String visitType;
    private Integer pregnancyNumber;
    private Integer medicalHistoryMasterId;
    private String category;
    private String name;
    private String meddSelectedOption;
    private String meddSince;
    private Boolean meddIsRisk;
    private String meddNotes;
    private String meddPlanOfManagement;
    private String meddComments;

    public static MedicalHistoryDataDetails toDTO(MedicalHistoryData entity) {
        if (entity == null)
            return null;

        MedicalHistoryDataDetails dto = new MedicalHistoryDataDetails();
        dto.setMedicalHistoryDataId(entity.getMedicalHistoryDataId());
        dto.setPatientId(entity.getPatientId());
        dto.setVisitType(entity.getVisitType());
        dto.setVisitId(entity.getVisitId());
        dto.setCategory(entity.getCategory());
        dto.setName(entity.getName());
        dto.setMeddSelectedOption(entity.getMeddSelectedOption());
        dto.setFacilityId(entity.getFacilityId());
        dto.setBranchId(entity.getBranchId());
        dto.setPregnancyNumber(entity.getPregnancyNo());
//        dto.setDoctorId(entity.getdo());
        dto.setMedicalHistoryMasterId(entity.getMedicalHistoryMasterId());
        dto.setMeddSince(entity.getMeddSince());
        dto.setMeddIsRisk(entity.getMeddIsRisk());
        dto.setMeddNotes(entity.getMeddNotes());
        dto.setMeddPlanOfManagement(entity.getMeddPlanOfManagement());


        return  dto;
    }

}
