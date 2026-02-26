package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.Data;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.InvestigationReq;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionReq;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistoryUpsertReq;

import java.util.List;

@Data
public class GynaecologyVisitUpsertReq {

    VisitHeaderReq visitHeaderReq;
    List<DiagnosisReq> diagnosisReqList;
    List<DiagnosisFollowUpReq> diagnosisFollowUpReqList;
    ExaminationReq examinationReq;
    GynaecologyReq gynaecologyReq;
    List<PatientMedHistoryUpsertReq> medicalHistoryReqs;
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

        if (medicalHistoryReqs != null) {
            medicalHistoryReqs.forEach(mh -> {
                mh.setPatientId(patientId);
                mh.setVisitCategory(VisitCategory.GYNAE);
                applyVisitIdByCategory(mh, visitId);
            });
        }
    }

    /**
     * Applies visitId based on medical history category.
     * PERSONAL_HISTORY: pass visitId (visit-specific)
     * Other categories: null visitId (patient-level for GYNAE)
     */
    private void applyVisitIdByCategory(PatientMedHistoryUpsertReq mh, Integer visitId) {
        if (MedHistoryCategory.PERSONAL_HISTORY.equals(mh.getCategory())) {
            mh.setVisitId(visitId != null ? visitId.longValue() : null);
        } else {
            mh.setVisitId(null);
        }
    }


}
