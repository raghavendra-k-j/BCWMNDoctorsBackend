package sentia.aryamba.clinic_mgmt.modules.verification.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Response after initiating email verification request.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmailVerificationInitRes {
    private String actionId;
    private String email;
    private LocalDateTime expiresAt;
    private LocalDateTime nextResendAt;
    private Long otpExpiryMinutes;
}
