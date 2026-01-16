package sentia.aryamba.clinic_mgmt.modules.patientreports.context;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentPatient;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

import java.util.Map;

@NoArgsConstructor
@Getter
@Setter
public class PatientUploadedReportUpsertContext {

    private boolean isUpdate;
    private CurrentActor actor;
    private CurrentPatient currentPatient;
    private PatientUploadedReport existingPatientUploadedReport;
private Map<Long, PatientUploadedReport> existingPatientUploadedReports;

}
