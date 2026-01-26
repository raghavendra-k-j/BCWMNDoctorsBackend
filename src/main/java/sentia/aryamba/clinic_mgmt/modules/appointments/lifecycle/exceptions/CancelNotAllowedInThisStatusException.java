package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;

public class CancelNotAllowedInThisStatusException extends CancelApptException {
    @Getter
    private final ApptStatus apptStatus;

    public CancelNotAllowedInThisStatusException(String message, ApptStatus apptStatus) {
        super(message);
        this.apptStatus = apptStatus;
    }
}
