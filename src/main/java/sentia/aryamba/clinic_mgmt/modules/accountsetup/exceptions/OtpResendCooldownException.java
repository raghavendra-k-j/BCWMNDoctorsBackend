package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;
import java.time.LocalDateTime;

/**
 * Thrown when attempting to resend OTP before the cooldown period has elapsed.
 * Carries the nextResendAt timestamp to inform the client when retry is allowed.
 */
@Getter
public class OtpResendCooldownException extends AccountSetupException {

    private final LocalDateTime nextResendAt;

    public OtpResendCooldownException(LocalDateTime nextResendAt) {
        super(String.format("Please wait before resending. Next resend available at: %s", nextResendAt));
        this.nextResendAt = nextResendAt;
    }
}
