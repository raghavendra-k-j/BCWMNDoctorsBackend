package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.Data;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataCreateReq;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.InvestigationReq;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionReq;

import java.util.List;

@Data
public class GynaecologyVisitUpsertReq {

    private Long apptId;

    VisitHeaderReq visitHeaderReq;
    List<DiagnosisReq> diagnosisReqList;
    List<DiagnosisFollowUpReq> diagnosisFollowUpReqList;
    ExaminationReq examinationReq;
    GynaecologyReq gynaecologyReq;
    List<MedicalHistoryDataCreateReq> medicalHistoryDataList;
    List<PrescriptionReq> prescriptionReqList;
    List<InvestigationReq> investigationReqList;

    public void applyPatientAndVisit(String patientId, Integer visitId) {

        if (visitHeaderReq != null) {
            visitHeaderReq.setPatientId(patientId);
            visitHeaderReq.setVisitId(visitId);
        }

        if (diagnosisReqList != null) {
            diagnosisReqList.forEach(d -> {
                d.setPatientId(patientId);
                d.setVisitId(visitId);
            });
        }

        if (diagnosisFollowUpReqList != null) {
            diagnosisFollowUpReqList.forEach(df -> {
                df.setPatientId(patientId);
                df.setVisitId(visitId);
            });
        }

        if (examinationReq != null) {
            examinationReq.setPatientId(patientId);
            examinationReq.setVisitId(visitId);
        }

        if (gynaecologyReq != null) {
            gynaecologyReq.setPatientId(patientId);
            gynaecologyReq.setVisitId(visitId);
        }

        if (medicalHistoryDataList != null) {
            medicalHistoryDataList.forEach(mh -> {
                mh.setPatientId(patientId);
                mh.setVisitId(visitId);
            });
        }
    }


}
