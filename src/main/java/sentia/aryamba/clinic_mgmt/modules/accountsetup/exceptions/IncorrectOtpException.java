package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;

/**
 * Thrown when the submitted OTP code doesn't match the expected value.
 * Carries the remaining attempts count to inform the client.
 */
@Getter
public class IncorrectOtpException extends AccountSetupException {

    private final int remainingAttempts;

    public IncorrectOtpException(int remainingAttempts) {
        super(String.format("Incorrect OTP code. %d attempts remaining", remainingAttempts));
        this.remainingAttempts = remainingAttempts;
    }
}
