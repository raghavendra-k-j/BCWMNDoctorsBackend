package sentia.aryamba.clinic_mgmt.modules.facility_holiday.context;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

@NoArgsConstructor
@Getter
@Setter
public class FacilityHolidayUpsertContext {

    private boolean isUpdate;
    private CurrentStaff actor;
    private FacilityHoliday existingFacilityHoliday;
}
