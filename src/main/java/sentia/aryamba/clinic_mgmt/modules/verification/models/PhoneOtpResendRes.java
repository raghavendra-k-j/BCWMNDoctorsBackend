package sentia.aryamba.clinic_mgmt.modules.verification.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;

import java.time.LocalDateTime;

/**
 * Response after resending OTP for phone verification.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PhoneOtpResendRes {

    private String actionId;
    private PhoneOtpChannel channel;
    private LocalDateTime nextResendAt;
}
