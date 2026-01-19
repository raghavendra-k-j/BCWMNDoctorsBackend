package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.context;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.*;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

@NoArgsConstructor
@Getter
@Setter
public class GynaecologyVisitUpsertContext {


    private boolean isUpdate;
    private CurrentStaff actor;
    private VisitHeaderEntity existingVisitHeader;
    private ExaminationEntity examinationEntity;
    private DiagnosisEntity diagnosisEntity;
    private DiagnosisFollowupEntity diagnosisFollowupEntity;
    private GynaecologyEntity gynaecologyEntity;
    private MedicalHistoryData medicalHistoryData;
}
