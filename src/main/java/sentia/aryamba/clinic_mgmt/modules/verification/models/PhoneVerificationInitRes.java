package sentia.aryamba.clinic_mgmt.modules.verification.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;

import java.time.LocalDateTime;

/**
 * Response after initiating phone verification.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PhoneVerificationInitRes {

    private String actionId;
    private String phone;
    private PhoneOtpChannel channel;
    private LocalDateTime expiresAt;
    private LocalDateTime nextResendAt;
}
