package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.ApptCancellationWindow;

public class CancelWindowExpiredException extends CancelApptException {

    @Getter
    private final ApptCancellationWindow window;

    public CancelWindowExpiredException(String message, ApptCancellationWindow window) {
        super(message);
        this.window = window;
    }
}
