package sentia.aryamba.clinic_mgmt.modules.facility_holiday.context;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@NoArgsConstructor
@Getter
@Setter
public class FacilityHolidayUpsertContext {

    private boolean isUpdate;
    private CurrentStaff actor;
    private FacilityHoliday existingFacilityHoliday;
    private List<FacilityHoliday> existingFacilityHolidayList;
    private Map<LocalDate,FacilityHoliday> existingHolidayMap;

   /* private Map<LocalDate, FacilityHoliday> existingHolidayByDate;

    public FacilityHoliday getExistingForDate(LocalDate date) {
        return existingHolidayByDate.get(date);
    }*/

   /* public void setExistingFacilityHoliday(List<FacilityHoliday> list) {
        this.existingHolidayByDate = list.stream()
                .collect(Collectors.toMap(
                        FacilityHoliday::getHolidayDate,
                        h -> h
                ));
    }*/

    public void setExistingFacilityHoliday(FacilityHoliday list) {
        this.existingFacilityHoliday = (list == null)
                ? null
                : list;
    }

}
