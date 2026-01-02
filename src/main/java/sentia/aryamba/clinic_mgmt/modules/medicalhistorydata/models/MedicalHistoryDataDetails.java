package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MedicalHistoryDataDetails {

    private Long medicalHistoryDataId;
    private Long facilityId;
    private Long branchId;
    private Long patientId;
    private Integer medicalHistoryMasterId;
    private String meddSelectedOption;
    private String meddSince;
    private String meddIsRisk;
    private String meddNotes;
    private String meddPlanOfManagement;
    private String meddComments;
}
