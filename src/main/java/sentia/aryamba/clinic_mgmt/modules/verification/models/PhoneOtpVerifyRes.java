package sentia.aryamba.clinic_mgmt.modules.verification.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response after verifying OTP for phone verification.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PhoneOtpVerifyRes {

    private String actionId;
    private boolean success;
}
