package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.Data;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataCreateReq;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.InvestigationReq;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionReq;

import java.util.List;

@Data
public class GynaecologyVisitUpsertReq {


    VisitHeaderReq visitHeaderReq;
    List<DiagnosisReq> diagnosisReqList;
    List<DiagnosisFollowUpReq> diagnosisFollowUpReqList;
    ExaminationReq examinationReq;
    GynaecologyReq gynaecologyReq;
    List<MedicalHistoryDataCreateReq> medicalHistoryDataList;
    List<PrescriptionReq> prescriptionReqList;
    List<InvestigationReq> investigationReqList;

}
