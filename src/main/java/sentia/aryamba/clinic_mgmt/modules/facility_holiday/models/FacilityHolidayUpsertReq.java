package sentia.aryamba.clinic_mgmt.modules.facility_holiday.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class FacilityHolidayUpsertReq {

    private Long holidayId;
    private Long facilityId;
    private Long branchId;
    private LocalDate holidayDate;
    private String description;
    private String recurrenceType;
}
