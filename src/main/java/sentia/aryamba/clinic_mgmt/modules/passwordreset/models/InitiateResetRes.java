package sentia.aryamba.clinic_mgmt.modules.passwordreset.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.verification.models.PhoneOtpChannel;

/**
 * Response after initiating a password reset.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InitiateResetRes {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long passwordResetId;

    /** Masked email (e.g., jo***e@example.com) - set if email reset */
    private String maskedEmail;

    /** Masked phone (e.g., +91***3210) - set if phone reset */
    private String maskedPhone;

    /** Channel used for phone OTP (SMS/WHATSAPP) - null for email reset */
    private PhoneOtpChannel phoneOtpChannel;
}
