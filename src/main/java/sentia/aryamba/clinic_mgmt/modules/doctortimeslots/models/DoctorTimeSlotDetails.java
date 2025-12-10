package sentia.aryamba.clinic_mgmt.modules.doctortimeslots.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.dto.DoctorAvailabilityDTO;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Setter
public class DoctorTimeSlotDetails {

    private Long slotId;
    private DoctorAvailabilityDTO doctorAvailability;
    private Long facilityId;
    private Long branchId;
    private Long doctorId;
    private LocalDate slotDate;
    private LocalDateTime slotStart;
    private LocalDateTime slotEnd;
    private Boolean isBooked = false;
    private String bookedBy;
    private LocalDate bookingDate;
    private String status;
}
