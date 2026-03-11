package sentia.aryamba.clinic_mgmt.modules.verification.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Response after resending OTP for email verification.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class EmailOtpResendRes {
    private String actionId;
    private LocalDateTime nextResendAt;
    private Long otpExpiryMinutes;
}