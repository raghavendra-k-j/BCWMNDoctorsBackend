package sentia.aryamba.clinic_mgmt.modules.otpsession.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpDeliveryChannel;

import java.time.LocalDateTime;

/**
 * Lightweight OTP session data model for API/service transfer.
 * Carries resend timing and expiry configuration for a session.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OtpSessionData {
    private String otpSessionId;
    private OtpDeliveryChannel otpDeliveryChannel;
    private LocalDateTime nextResendAt;
    private Integer expiryMinutes;
}