package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions;

import lombok.Getter;

/**
 * Exception thrown when attempting to complete an appointment
 * but no visit link exists for the appointment.
 */
public class VisitNotExistsException extends CompleteApptException {
    @Getter
    private final Long apptId;

    public VisitNotExistsException(String message, Long apptId) {
        super(message);
        this.apptId = apptId;
    }
}
