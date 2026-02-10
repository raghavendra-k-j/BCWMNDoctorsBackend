package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionReq;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MedicalHistoryDataCreateReq {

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

//    List<PrescriptionReq> prescriptionReqList;
}
