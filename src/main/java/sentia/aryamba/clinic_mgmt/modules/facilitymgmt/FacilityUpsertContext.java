package sentia.aryamba.clinic_mgmt.modules.facilitymgmt;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

@NoArgsConstructor
@Getter
@Setter
public class FacilityUpsertContext {

    private boolean isUpdate;
    private CurrentStaff actor;
    private FacilityEntity existingFacility;
}
