package sentia.aryamba.clinic_mgmt.modules.facility_holiday.models;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class FacilityHolidaySearchRequest {

    private int page = 0;
    private int size = 10;

    // search (LIKE)
    private String reason;

    // sorting
    private String sortBy = "holidayId";
    private String sortDirection = "DESC";
}
