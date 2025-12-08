package sentia.aryamba.clinic_mgmt.modules.patientreports.context;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

@NoArgsConstructor
@Getter
@Setter
public class PatientUploadedReportUpsertContext {

    private boolean isUpdate;
    private CurrentStaff actor;
    private PatientUploadedReport existingPatientUploadedReport;
}
