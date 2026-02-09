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

import javax.swing.text.html.Option;
import java.util.Map;
import java.util.Optional;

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
    private InvestigationHistoryEntity investigationHistoryEntity;
    private PrescriptionDetailsEntity prescriptionDetailsEntity;

    private Map<Integer, MedicalHistoryData> existingMedicalHistoryMap;
    private Map<Long, DiagnosisEntity> existingDiagnosisMap;
    private Map<Integer, PrescriptionDetailsEntity> existingPrescriptionList;
    private Map<Integer, InvestigationHistoryEntity> existingInvestigationList;
    private Map<Integer,DiagnosisFollowupEntity> existingDiagmosisFollwoUpList;

}
