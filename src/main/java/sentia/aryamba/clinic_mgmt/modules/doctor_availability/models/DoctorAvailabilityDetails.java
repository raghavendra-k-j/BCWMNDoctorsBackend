package sentia.aryamba.clinic_mgmt.modules.doctor_availability.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
public class DoctorAvailabilityDetails {

    private Long id; // for update
    private Long facilityId;
    private Long branchId;
    private Long doctorId;
    private DoctorAvailability.ConsultationType consultationType;
    private List<DoctorAvailability.DayOfWeek> dayOfWeek; // java.time.DayOfWeek
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer slotDuration; // minutes
    private Long bufferTime; // minutes
    private List<BreakSlotDTO>  breakSlots; // "11:30-12:00,15:00-15:15"
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private Boolean generateSlotsOnFacHoliday;

    // Status
    private Boolean isActive;
    private LocalDateTime inactivatedAt;
    private String inactivatedReason;

    // Audit Info
    private LocalDateTime createdAt;
    private StaffActor creator;
    private LocalDateTime updatedAt;
    private StaffActor updater;

}
