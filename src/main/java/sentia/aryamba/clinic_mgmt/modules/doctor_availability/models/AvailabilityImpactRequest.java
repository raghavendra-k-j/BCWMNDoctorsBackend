package sentia.aryamba.clinic_mgmt.modules.doctor_availability.models;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
public class AvailabilityImpactRequest {


    private Long doctorId;
    private LocalDate newStartDate;
    private LocalDate newEndDate;
    private LocalTime newStartTime;
    private LocalTime newEndTime;
    private Integer newSlotDuration;
    private Integer oldSlotDuration;
    private List<BreakSlotDTO> newBreakSlot;
    private Long availabilityId;
    private LocalDate oldStartDate;
    private LocalDate oldEndDate;
    private LocalTime oldStartTime;
    private LocalTime oldEndTime;
}
