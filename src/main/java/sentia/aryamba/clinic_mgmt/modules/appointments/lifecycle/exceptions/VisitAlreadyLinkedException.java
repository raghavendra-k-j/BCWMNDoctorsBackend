package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions;

import lombok.Getter;

/**
 * Exception thrown when attempting to link a visit to an appointment
 * but the visit is already linked to a different appointment,
 * or the appointment already has a different visit linked.
 */
public class VisitAlreadyLinkedException extends CompleteApptException {
    @Getter
    private final Long visitId;
    @Getter
    private final Long currentApptId;  // null if not linked to any appointment, or the existing linked appointment
    @Getter
    private final Long targetApptId;   // the appointment we're trying to complete/link to

    public VisitAlreadyLinkedException(String message, Long visitId, Long currentApptId, Long targetApptId) {
        super(message);
        this.visitId = visitId;
        this.currentApptId = currentApptId;
        this.targetApptId = targetApptId;
    }
}
