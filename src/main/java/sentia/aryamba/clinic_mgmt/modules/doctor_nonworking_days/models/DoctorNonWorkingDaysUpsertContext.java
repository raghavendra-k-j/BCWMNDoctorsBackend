package sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

import javax.print.Doc;
import java.util.List;

@NoArgsConstructor
@Getter
@Setter
public class DoctorNonWorkingDaysUpsertContext {

    private boolean isUpdate;
    private CurrentStaff actor;
    private DoctorNonWorkingDay existingDoctorNonWorkingDays;
    private List<DoctorNonWorkingDay> existingDays;

}
