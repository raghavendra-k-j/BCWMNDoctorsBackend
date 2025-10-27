package sentia.aryamba.clinic_mgmt.modules.doctor_availability.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class DoctorAvailabilityDTO {
    private Integer availabilityId;
    private Integer facilityId;
    private Integer branchId;
    private String doctorId;
    private String consultationType;
    private String dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer slotDuration;
    private String breakSlots;
    private Boolean isRecurring;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private Boolean isActive;
    private String createdBy;
    private LocalDateTime createdDate;
    private String updatedBy;
    private LocalDateTime updatedDate;
}
