package sentia.aryamba.clinic_mgmt.modules.patientvisit.context;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

@NoArgsConstructor
@Getter
@Setter
public class VisitUpsertContext {

    private boolean isUpdate;
    private CurrentStaff actor;
    private VisitHistoryEntity existingVisitHistory;
    private PrescriptionDetailsEntity prescriptionDetailsEntity;
    private InvestigationHistoryEntity investigationHistoryEntity;

}
