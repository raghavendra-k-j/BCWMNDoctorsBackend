package sentia.aryamba.clinic_mgmt.modules.passwordreset.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.verification.models.IdentifierType;
import sentia.aryamba.clinic_mgmt.modules.verification.models.PhoneOtpChannel;

/**
 * Request to initiate a password reset flow.
 * <p>
 * Provide either email or phone, not both. The OTP will be sent via
 * the appropriate channel based on which identifier is provided.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InitiateResetReq {

    @NotNull(message = "Facility ID is required")
    private Long facilityId;

    /** Email address (provide either email or phone, not both) */
    @Email(message = "Invalid email format")
    private String email;

    /** Phone number (provide either email or phone, not both) */
    private String phone;

    /**
     * Channel for sending OTP (applicable for phone numbers).
     * Defaults to SMS if not specified for phone identifiers.
     */
    private PhoneOtpChannel phoneOtpChannel;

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
