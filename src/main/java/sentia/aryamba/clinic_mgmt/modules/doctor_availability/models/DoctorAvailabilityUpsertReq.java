package sentia.aryamba.clinic_mgmt.modules.doctor_availability.models;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DoctorAvailabilityUpsertReq {

    private Long doctorAvailabilityId;
    private Long doctorId;


    @Enumerated(EnumType.STRING)
    private DoctorAvailability.ConsultationType consultationType;

    @Enumerated(EnumType.STRING)
    private List<DoctorAvailability.DayOfWeek> dayOfWeek;

    private LocalTime startTime;
    private LocalTime endTime;
    private Integer slotDuration;
    private List<BreakSlotDTO> breakSlots;
    private Long bufferTime;
    private Boolean generateSlotsOnFacHoliday;
    @NotNull
    private LocalDate effectiveFrom;
    @NotNull
    private LocalDate effectiveTo;

}
