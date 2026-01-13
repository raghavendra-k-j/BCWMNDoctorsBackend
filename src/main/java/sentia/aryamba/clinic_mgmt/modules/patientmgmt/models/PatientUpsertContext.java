package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

@NoArgsConstructor
@Getter
@Setter
public class PatientUpsertContext {
    private boolean isUpdate;
    private CurrentActor actor;
    private PatientEntity existingPatient;
}
