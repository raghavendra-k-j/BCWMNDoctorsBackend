package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class EmailVerificationPolicy {

    /**
     * Weather email verification is enabled or not
     * If not enabled, users won't be prompted for email verification during account setup
     */
    private Boolean enabled;

    /**
     * Weather email verification is required or not
     * If required, users must verify their email to complete account setup
     * If not required, users can skip email verification during account setup
     */
    private Boolean required;

    /**
     * Interval in seconds before a new OTP can be requested for email verification
     * */
    private Integer otpResentIntervalSeconds;
}
