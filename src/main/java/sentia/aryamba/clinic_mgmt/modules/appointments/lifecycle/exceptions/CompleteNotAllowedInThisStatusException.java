package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;

/**
 * Exception thrown when attempting to complete an appointment
 * that is not in a valid status for completion.
 */
public class CompleteNotAllowedInThisStatusException extends CompleteApptException {
    @Getter
    private final ApptStatus apptStatus;

    public CompleteNotAllowedInThisStatusException(String message, ApptStatus apptStatus) {
        super(message);
        this.apptStatus = apptStatus;
    }
}
