package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupRateLimitAction;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupRateLimitKeyType;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupRateLimitReason;

import java.time.LocalDateTime;

/**
 * Raised when account-setup initiation or OTP delivery is blocked by the global limiter.
 * Carries the selected scope and retry metadata for the frontend countdown UX.
 */
@Getter
public class AccountSetupRateLimitExceededException extends AccountSetupException {

    private final AccountSetupRateLimitAction action;
    private final AccountSetupRateLimitKeyType scope;
    private final AccountSetupRateLimitReason reason;
    private final LocalDateTime blockedUntil;
    private final long retryAfterSeconds;

    public AccountSetupRateLimitExceededException(
            AccountSetupRateLimitAction action,
            AccountSetupRateLimitKeyType scope,
            AccountSetupRateLimitReason reason,
            LocalDateTime blockedUntil,
            long retryAfterSeconds
    ) {
        super(String.format(
                "Account setup rate limit exceeded for action=%s scope=%s reason=%s blockedUntil=%s",
                action,
                scope,
                reason,
                blockedUntil
        ));
        this.action = action;
        this.scope = scope;
        this.reason = reason;
        this.blockedUntil = blockedUntil;
        this.retryAfterSeconds = retryAfterSeconds;
    }
}
