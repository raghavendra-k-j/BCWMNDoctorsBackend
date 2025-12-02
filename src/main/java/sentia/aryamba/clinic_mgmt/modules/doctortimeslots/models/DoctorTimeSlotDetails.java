package sentia.aryamba.clinic_mgmt.modules.doctortimeslots.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class DoctorTimeSlotDetails {

    private Long slotId;
    private DoctorAvailability doctorAvailability;
    private Long facilityId;
    private Long branchId;
    private Long doctorId;
    private LocalDate slotDate;
    private LocalTime slotStart;
    private LocalTime slotEnd;
    private Boolean isBooked = false;
    private String bookedBy;
    private LocalDate bookingDate;
    private String status;
}
