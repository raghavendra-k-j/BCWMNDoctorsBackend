package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request model for verifying slot availability.
 * Used to check if a slot is still available for booking before the user proceeds with appointment creation.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class VerifySlotAvailabilityReq {

    /**
     * ID of the slot to verify availability for.
     */
    @NotNull
    private Long slotId;

    /**
     * Patient ID for overlap check.
     * Optional - for patient actors, this will be auto-filled from session.
     * For staff actors, this can be provided to check for patient conflicts.
     */
    private String patientId;
}