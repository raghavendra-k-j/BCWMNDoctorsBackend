package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions;

/**
 * Thrown when a visit is being linked to an online appointment
 * but the patient has not attended the online meeting.
 */
public class PatientNotJoinedForVisitLinkException extends CompleteApptException {

    public PatientNotJoinedForVisitLinkException(String message) {
        super(message);
    }
}
