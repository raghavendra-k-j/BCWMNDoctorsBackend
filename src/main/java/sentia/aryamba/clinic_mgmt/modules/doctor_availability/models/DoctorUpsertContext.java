package sentia.aryamba.clinic_mgmt.modules.doctor_availability.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;

@NoArgsConstructor
@Getter
@Setter
public class DoctorUpsertContext {

    private boolean isUpdate;
    private CurrentStaff actor;
    private DoctorAvailability existingDoctorAvailability;
}
