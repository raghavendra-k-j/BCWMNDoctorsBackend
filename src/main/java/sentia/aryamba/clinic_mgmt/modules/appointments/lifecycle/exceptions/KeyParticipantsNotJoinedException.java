package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions;

import lombok.Getter;

/**
 * Thrown when attempting to complete an online appointment
 * without required participants having joined the meeting.
 * Code Review: COMPLETED
 */
@Getter
public class KeyParticipantsNotJoinedException extends CompleteApptException {

    private final boolean isDoctorAttended;
    private final boolean isPatientAttended;

    public KeyParticipantsNotJoinedException(
            String message,
            boolean isDoctorAttended,
            boolean isPatientAttended) {
        super(message);
        this.isDoctorAttended = isDoctorAttended;
        this.isPatientAttended = isPatientAttended;
    }
}
