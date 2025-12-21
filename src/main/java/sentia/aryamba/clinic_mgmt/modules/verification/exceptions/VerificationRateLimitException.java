package sentia.aryamba.clinic_mgmt.modules.verification.exceptions;

import lombok.Getter;

@Getter
public class VerificationRateLimitException extends RuntimeException {

    private final String ipAddress;
    private final String identifier;
    private final int windowMinutes;
    private final int maxAttempts;
    private final RateLimitType type;

    public enum RateLimitType {
        IP_ADDRESS,
        IDENTIFIER
    }

    public VerificationRateLimitException(String message, RateLimitType type, String ipAddress, String identifier, int windowMinutes, int maxAttempts) {
        super(message);
        this.type = type;
        this.ipAddress = ipAddress;
        this.identifier = identifier;
        this.windowMinutes = windowMinutes;
        this.maxAttempts = maxAttempts;
    }
}
