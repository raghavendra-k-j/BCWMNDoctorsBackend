package sentia.aryamba.clinic_mgmt.modules.facility_holiday.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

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
    private LocalDate fromDate;
    private LocalDate toDate;
    private Long transId;

    private String reason;
    private LocalTime fromTime;
    private LocalTime toTime;
    private LocalDate existingHolidayDate;
}
