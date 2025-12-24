package sentia.aryamba.clinic_mgmt.modules.verification.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.IdentifierType;

/**
 * Request object for initiating a verification (OTP) flow.
 * <p>
 * Exactly one of email or phone must be provided.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InitiateVerificationReq {

    @NotNull
    private Long facilityId;

    /** Email address to verify (provide either email or phone, not both) */
    @Email(message = "Invalid email format")
    private String email;

    /** Phone number to verify (provide either email or phone, not both) */
    private String phone;

    @NotNull
    private PhoneOtpChannel phoneOtpChannel;

    @NotNull
    private VerificationIntent verificationIntent;

    @NotNull
    private String ipAddress;

    @NotNull
    private String userAgent;

    @NotNull
    @Min(1)
    @Max(60)
    private Integer rateLimitWindowMinutes;

    @NotNull
    @Min(1)
    @Max(10)
    private Integer maxAttempts;

    @NotNull
    @Min(1)
    @Max(60)
    private Integer expiryMinutes;

    @NotNull
    @Min(4)
    @Max(6)
    private Integer otpLength;

    /**
     * Gets the identifier type based on which field is populated.
     */
    public IdentifierType getIdentifierType() {
        if (email != null && !email.isEmpty()) {
            return IdentifierType.EMAIL;
        }
        return IdentifierType.PHONE;
    }

    /**
     * Gets the identifier value (email or phone).
     */
    public String getIdentifier() {
        if (email != null && !email.isEmpty()) {
            return email;
        }
        return phone;
    }
}