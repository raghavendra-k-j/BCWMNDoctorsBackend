package sentia.aryamba.clinic_mgmt.modules.doctortimeslots.models;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;

import java.time.LocalDate;
import java.time.LocalTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DoctorTimeSlotReq {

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
}
