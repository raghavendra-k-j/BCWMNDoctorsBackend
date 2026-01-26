package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptRescheduleConst;

/**
 * Dto for rescheduling an appointment.
 * Code Review: COMPLETED
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RescheduleApptReq {

    @NotNull
    private Long newSlotId;

    @NotBlank
    @TrimmedSize(max = ApptRescheduleConst.RESCHEDULE_REASON_MAX_LENGTH)
    private String rescheduleReason;
}
