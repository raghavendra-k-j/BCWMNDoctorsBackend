package sentia.aryamba.clinic_mgmt.modules.facility_holiday.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitListItemDTO;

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
    private Long transId;

    private String reason;
    private Boolean fullDay;
    private LocalTime fromTime;
    private LocalTime toTime;

    // Entity → DTO
    public static FacilityHolidayDetails toDTO(FacilityHoliday entity) {
        if (entity == null) return null;

        FacilityHolidayDetails dto = new FacilityHolidayDetails();
        dto.setHolidayId(entity.getHolidayId());
        dto.setHolidayDate(entity.getHolidayDate());
        dto.setReason(entity.getReason());
        dto.setDescription(entity.getDescription());
        dto.setRecurrenceType(entity.getRecurrenceType());
        dto.setFromDate(entity.getFromDate());
        dto.setToDate(entity.getToDate());
        dto.setFromTime(entity.getFromTime());
        dto.setToTime(entity.getToTime());
//        dto.setFullDay(entity.getF);
        dto.setFacilityId(entity.getFacilityId());
        dto.setBranchId(entity.getBranchId());
        dto.setTransId(entity.getTransId());
        return dto;
    }
}
