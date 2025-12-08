package sentia.aryamba.clinic_mgmt.modules.facility_holiday.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class FacilityHolidayDetails {

    private Long holidayId;
    private Long facilityId;
    private Long branchId;
    private LocalDate holidayDate;
    private String description;
    private String recurrenceType;
    private LocalDate fromDate;
    private LocalDate toDate;

    private String reason;
    private Boolean fullDay;
    private LocalTime fromTime;
    private LocalTime toTime;
}
