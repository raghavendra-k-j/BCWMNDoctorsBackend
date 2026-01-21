package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models;

import lombok.Getter;
import lombok.Setter;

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

}
