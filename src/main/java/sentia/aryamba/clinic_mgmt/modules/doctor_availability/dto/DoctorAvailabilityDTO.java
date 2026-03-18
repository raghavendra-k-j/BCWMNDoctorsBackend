package sentia.aryamba.clinic_mgmt.modules.doctor_availability.dto;

import lombok.Data;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.BreakSlotDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Data
public class DoctorAvailabilityDTO {
    private Long availabilityId;
    private Integer facilityId;
    private Integer branchId;
    private String doctorId;
    private String consultationType;
    private List<DoctorAvailability.DayOfWeek> dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer slotDuration;
    private List<BreakSlotDTO> breakSlots;
    private Boolean includeFacilityHoliday;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private Boolean isActive;
    private String createdBy;
    private LocalDateTime createdDate;
    private String updatedBy;
    private LocalDateTime updatedDate;


    public static DoctorAvailabilityDTO from(DoctorAvailability entity) {
        DoctorAvailabilityDTO dto = new DoctorAvailabilityDTO();
        dto.setAvailabilityId(entity.getAvailabilityId());
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setSlotDuration(entity.getSlotDuration());
        return dto;
    }
}

